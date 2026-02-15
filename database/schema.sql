-- =====================================================
-- AI-Assisted Insurance Sales Platform - Database Schema
-- Version: 0.1.0
-- Database: PostgreSQL 15+ with PGVector extension
-- =====================================================

-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Enable PGVector extension for embeddings
CREATE EXTENSION IF NOT EXISTS vector;

-- =====================================================
-- 1. USER MANAGEMENT
-- =====================================================

-- User roles enum
CREATE TYPE user_role AS ENUM ('admin', 'manager', 'agent');

-- User status enum
CREATE TYPE user_status AS ENUM ('active', 'inactive', 'suspended');

-- Users table
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    role user_role NOT NULL DEFAULT 'agent',
    status user_status NOT NULL DEFAULT 'active',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_status ON users(status);

-- =====================================================
-- 2. LEAD MANAGEMENT
-- =====================================================

-- Lead status enum
CREATE TYPE lead_status AS ENUM ('new', 'contacted', 'interested', 'qualified', 'proposal_sent', 'converted', 'rejected', 'not_interested');

-- Lead source enum
CREATE TYPE lead_source AS ENUM ('website', 'referral', 'cold_call', 'email_campaign', 'social_media', 'partner', 'other');

-- Leads table
CREATE TABLE leads (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    age INTEGER,
    occupation VARCHAR(100),
    annual_income DECIMAL(12, 2),
    dependents INTEGER DEFAULT 0,
    status lead_status NOT NULL DEFAULT 'new',
    source lead_source NOT NULL DEFAULT 'other',
    preferred_call_time TIME,
    preferred_language VARCHAR(10) DEFAULT 'en',
    address TEXT,
    city VARCHAR(100),
    state VARCHAR(100),
    pincode VARCHAR(10),
    notes TEXT,
    metadata JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_leads_email ON leads(email);
CREATE INDEX idx_leads_phone ON leads(phone);
CREATE INDEX idx_leads_status ON leads(status);
CREATE INDEX idx_leads_source ON leads(source);
CREATE INDEX idx_leads_created_at ON leads(created_at);

-- Lead assignments (many-to-many relationship with users)
CREATE TABLE lead_assignments (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    lead_id UUID NOT NULL REFERENCES leads(id) ON DELETE CASCADE,
    agent_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    assigned_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    assigned_by UUID REFERENCES users(id),
    is_active BOOLEAN DEFAULT TRUE,
    UNIQUE(lead_id, agent_id)
);

CREATE INDEX idx_lead_assignments_lead ON lead_assignments(lead_id);
CREATE INDEX idx_lead_assignments_agent ON lead_assignments(agent_id);
CREATE INDEX idx_lead_assignments_active ON lead_assignments(is_active);

-- Lead activity log
CREATE TYPE activity_type AS ENUM ('call', 'email', 'meeting', 'note', 'status_change', 'document_sent', 'follow_up');

CREATE TABLE lead_activity_log (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    lead_id UUID NOT NULL REFERENCES leads(id) ON DELETE CASCADE,
    agent_id UUID REFERENCES users(id),
    activity_type activity_type NOT NULL,
    description TEXT NOT NULL,
    metadata JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_activity_log_lead ON lead_activity_log(lead_id);
CREATE INDEX idx_activity_log_agent ON lead_activity_log(agent_id);
CREATE INDEX idx_activity_log_type ON lead_activity_log(activity_type);
CREATE INDEX idx_activity_log_created ON lead_activity_log(created_at);

-- =====================================================
-- 3. PRODUCT & CATEGORY MANAGEMENT
-- =====================================================

-- Product categories
CREATE TABLE product_categories (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    parent_category_id UUID REFERENCES product_categories(id),
    icon_url VARCHAR(500),
    display_order INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_categories_parent ON product_categories(parent_category_id);
CREATE INDEX idx_categories_active ON product_categories(is_active);

-- Products table
CREATE TABLE products (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    category_id UUID NOT NULL REFERENCES product_categories(id),
    name VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    short_description VARCHAR(500),
    
    -- Premium and coverage
    min_premium DECIMAL(10, 2),
    max_premium DECIMAL(10, 2),
    min_coverage DECIMAL(15, 2),
    max_coverage DECIMAL(15, 2),
    premium_calculation_formula TEXT,
    
    -- Eligibility
    min_age INTEGER,
    max_age INTEGER,
    min_income DECIMAL(12, 2),
    eligibility_criteria JSONB,
    
    -- Features
    key_benefits TEXT[],
    exclusions TEXT[],
    features JSONB,
    
    -- Policy details
    policy_term_min INTEGER, -- in years
    policy_term_max INTEGER,
    waiting_period_days INTEGER DEFAULT 0,
    
    -- Admin
    is_active BOOLEAN DEFAULT TRUE,
    is_featured BOOLEAN DEFAULT FALSE,
    tags TEXT[],
    
    -- Vector embedding for RAG
    embedding vector(1536), -- OpenAI text-embedding-3-small dimension
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_products_active ON products(is_active);
CREATE INDEX idx_products_featured ON products(is_featured);
CREATE INDEX idx_products_tags ON products USING GIN(tags);
CREATE INDEX idx_products_embedding ON products USING ivfflat (embedding vector_cosine_ops) WITH (lists = 100);

-- Product documents (brochures, policy documents, etc.)
CREATE TYPE document_type AS ENUM ('brochure', 'policy_document', 'terms_conditions', 'faq', 'claim_form', 'other');

CREATE TABLE product_documents (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    document_type document_type NOT NULL,
    title VARCHAR(200) NOT NULL,
    file_url VARCHAR(500) NOT NULL,
    file_size_kb INTEGER,
    mime_type VARCHAR(100),
    description TEXT,
    uploaded_by UUID REFERENCES users(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_documents_product ON product_documents(product_id);
CREATE INDEX idx_documents_type ON product_documents(document_type);

-- =====================================================
-- 4. CALL SCHEDULING & MANAGEMENT
-- =====================================================

-- Call status enum
CREATE TYPE call_status AS ENUM ('scheduled', 'in_progress', 'completed', 'failed', 'cancelled', 'no_answer');

-- Call schedule
CREATE TABLE call_schedule (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    lead_id UUID NOT NULL REFERENCES leads(id) ON DELETE CASCADE,
    agent_id UUID REFERENCES users(id),
    scheduled_time TIMESTAMP WITH TIME ZONE NOT NULL,
    status call_status NOT NULL DEFAULT 'scheduled',
    call_duration_seconds INTEGER,
    call_sid VARCHAR(100), -- Twilio/Exotel call identifier
    retry_count INTEGER DEFAULT 0,
    max_retries INTEGER DEFAULT 3,
    notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_call_schedule_lead ON call_schedule(lead_id);
CREATE INDEX idx_call_schedule_agent ON call_schedule(agent_id);
CREATE INDEX idx_call_schedule_status ON call_schedule(status);
CREATE INDEX idx_call_schedule_time ON call_schedule(scheduled_time);

-- Call attempts (for retry logic)
CREATE TABLE call_attempts (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    call_schedule_id UUID NOT NULL REFERENCES call_schedule(id) ON DELETE CASCADE,
    attempt_number INTEGER NOT NULL,
    status call_status NOT NULL,
    call_sid VARCHAR(100),
    duration_seconds INTEGER,
    error_message TEXT,
    attempted_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_call_attempts_schedule ON call_attempts(call_schedule_id);

-- Call transcripts
CREATE TABLE call_transcripts (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    call_schedule_id UUID NOT NULL REFERENCES call_schedule(id) ON DELETE CASCADE,
    transcript TEXT NOT NULL,
    audio_url VARCHAR(500),
    sentiment_score DECIMAL(3, 2), -- -1 to 1
    key_phrases TEXT[],
    language VARCHAR(10),
    confidence_score DECIMAL(3, 2),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_transcripts_call ON call_transcripts(call_schedule_id);

-- =====================================================
-- 5. AI CONVERSATION & NEED EXTRACTION
-- =====================================================

-- Conversation transcripts with turn-by-turn data
CREATE TABLE conversation_transcripts (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    call_schedule_id UUID NOT NULL REFERENCES call_schedule(id) ON DELETE CASCADE,
    turn_number INTEGER NOT NULL,
    speaker VARCHAR(20) NOT NULL, -- 'agent' or 'prospect'
    message TEXT NOT NULL,
    timestamp_offset INTEGER, -- milliseconds from call start
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_conv_transcripts_call ON conversation_transcripts(call_schedule_id);
CREATE INDEX idx_conv_transcripts_turn ON conversation_transcripts(call_schedule_id, turn_number);

-- Extracted needs from conversations
CREATE TABLE extracted_needs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    call_schedule_id UUID NOT NULL REFERENCES call_schedule(id) ON DELETE CASCADE,
    lead_id UUID NOT NULL REFERENCES leads(id) ON DELETE CASCADE,
    
    -- Extracted information
    insurance_type VARCHAR(100), -- health, term, ULIP, etc.
    coverage_amount DECIMAL(15, 2),
    budget_min DECIMAL(10, 2),
    budget_max DECIMAL(10, 2),
    policy_term_years INTEGER,
    
    -- Customer needs
    primary_goal TEXT,
    concerns TEXT[],
    preferences JSONB,
    
    -- Additional context
    family_size INTEGER,
    existing_policies TEXT[],
    health_conditions TEXT[],
    
    -- Confidence and metadata
    extraction_confidence DECIMAL(3, 2),
    raw_extraction JSONB,
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_extracted_needs_call ON extracted_needs(call_schedule_id);
CREATE INDEX idx_extracted_needs_lead ON extracted_needs(lead_id);

-- =====================================================
-- 6. RECOMMENDATIONS
-- =====================================================

-- Recommendations generated by AI
CREATE TABLE recommendations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    lead_id UUID NOT NULL REFERENCES leads(id) ON DELETE CASCADE,
    call_schedule_id UUID REFERENCES call_schedule(id),
    product_id UUID NOT NULL REFERENCES products(id),
    
    -- Recommendation details
    relevance_score DECIMAL(3, 2) NOT NULL, -- 0 to 1
    reasoning TEXT,
    estimated_premium DECIMAL(10, 2),
    recommended_coverage DECIMAL(15, 2),
    recommended_term_years INTEGER,
    
    -- Status
    is_accepted BOOLEAN,
    customer_feedback TEXT,
    sent_at TIMESTAMP WITH TIME ZONE,
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_recommendations_lead ON recommendations(lead_id);
CREATE INDEX idx_recommendations_call ON recommendations(call_schedule_id);
CREATE INDEX idx_recommendations_product ON recommendations(product_id);
CREATE INDEX idx_recommendations_score ON recommendations(relevance_score);

-- =====================================================
-- 7. ADMIN & CONFIGURATION
-- =====================================================

-- System configuration
CREATE TABLE admin_configs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    config_key VARCHAR(100) UNIQUE NOT NULL,
    config_value TEXT NOT NULL,
    description TEXT,
    is_encrypted BOOLEAN DEFAULT FALSE,
    updated_by UUID REFERENCES users(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_admin_configs_key ON admin_configs(config_key);

-- API keys management
CREATE TYPE api_provider AS ENUM ('openai', 'twilio', 'exotel', 'sendgrid', 'ses', 'other');

CREATE TABLE api_keys (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    provider api_provider NOT NULL,
    key_name VARCHAR(100) NOT NULL,
    encrypted_key TEXT NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    usage_limit INTEGER,
    usage_count INTEGER DEFAULT 0,
    expires_at TIMESTAMP WITH TIME ZONE,
    created_by UUID REFERENCES users(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_api_keys_provider ON api_keys(provider);
CREATE INDEX idx_api_keys_active ON api_keys(is_active);

-- =====================================================
-- 8. AUDIT & ANALYTICS
-- =====================================================

-- Audit log for compliance
CREATE TABLE audit_log (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID REFERENCES users(id),
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100),
    entity_id UUID,
    old_value JSONB,
    new_value JSONB,
    ip_address INET,
    user_agent TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_audit_log_user ON audit_log(user_id);
CREATE INDEX idx_audit_log_entity ON audit_log(entity_type, entity_id);
CREATE INDEX idx_audit_log_created ON audit_log(created_at);

-- =====================================================
-- 9. TRIGGERS FOR UPDATED_AT
-- =====================================================

-- Generic function to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Apply trigger to all tables with updated_at
CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_leads_updated_at BEFORE UPDATE ON leads
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_product_categories_updated_at BEFORE UPDATE ON product_categories
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_products_updated_at BEFORE UPDATE ON products
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_call_schedule_updated_at BEFORE UPDATE ON call_schedule
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_admin_configs_updated_at BEFORE UPDATE ON admin_configs
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_api_keys_updated_at BEFORE UPDATE ON api_keys
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- =====================================================
-- 10. INITIAL DATA
-- =====================================================

-- Insert default product categories
INSERT INTO product_categories (name, description, display_order) VALUES
    ('Health Insurance', 'Medical and health coverage plans', 1),
    ('Term Life Insurance', 'Pure life coverage without savings', 2),
    ('ULIP', 'Unit Linked Insurance Plans - Investment + Insurance', 3),
    ('Endowment Plans', 'Savings and protection combined', 4),
    ('Child Plans', 'Education and future planning for children', 5),
    ('Retirement Plans', 'Pension and retirement income plans', 6),
    ('Motor Insurance', 'Vehicle insurance coverage', 7),
    ('Travel Insurance', 'Coverage for domestic and international travel', 8);

-- Insert default admin configurations
INSERT INTO admin_configs (config_key, config_value, description) VALUES
    ('openai_model', 'gpt-4-turbo-preview', 'OpenAI model for text generation'),
    ('openai_embedding_model', 'text-embedding-3-small', 'OpenAI model for embeddings'),
    ('max_call_duration', '600', 'Maximum call duration in seconds'),
    ('retry_interval', '3600', 'Retry interval for failed calls in seconds'),
    ('default_language', 'en', 'Default language for conversations'),
    ('system_timezone', 'Asia/Kolkata', 'System timezone');

-- =====================================================
-- END OF SCHEMA
-- =====================================================

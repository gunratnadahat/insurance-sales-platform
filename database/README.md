# Database Schema Documentation

## Overview

This database schema supports an AI-assisted insurance sales platform with the following core capabilities:
- User and role management
- Lead tracking and assignment
- Product catalog with vector search
- AI voice call scheduling and transcription
- Need extraction and recommendations
- Admin configuration and audit logging

## Database: PostgreSQL 15+ with Extensions

### Required Extensions
- `uuid-ossp` - UUID generation
- `vector` (PGVector) - Vector similarity search for RAG

## Schema Modules

### 1. User Management
- **users** - Agent and admin accounts
- **Roles**: admin, manager, agent
- **Status**: active, inactive, suspended

### 2. Lead Management
- **leads** - Prospect information and contact details
- **lead_assignments** - Many-to-many relationship between leads and agents
- **lead_activity_log** - Complete audit trail of all lead interactions

**Lead Statuses**:
- new → contacted → interested → qualified → proposal_sent → converted
- rejected, not_interested (terminal states)

**Lead Sources**: website, referral, cold_call, email_campaign, social_media, partner, other

### 3. Product & Category Management
- **product_categories** - Hierarchical category structure
- **products** - Insurance product catalog with:
  - Premium ranges and coverage amounts
  - Eligibility criteria (age, income)
  - Key benefits and exclusions
  - Vector embeddings for semantic search
- **product_documents** - Brochures, policy docs, forms

**Product Categories** (Default):
- Health Insurance
- Term Life Insurance
- ULIP (Unit Linked Insurance Plans)
- Endowment Plans
- Child Plans
- Retirement Plans
- Motor Insurance
- Travel Insurance

### 4. Call Scheduling & Management
- **call_schedule** - Scheduled AI voice calls
- **call_attempts** - Retry tracking for failed calls
- **call_transcripts** - Full conversation transcripts with sentiment analysis

**Call Statuses**: scheduled, in_progress, completed, failed, cancelled, no_answer

### 5. AI Conversation & Need Extraction
- **conversation_transcripts** - Turn-by-turn conversation data
- **extracted_needs** - Structured needs extracted from conversations:
  - Insurance type preference
  - Coverage amount and budget
  - Primary goals and concerns
  - Family context and existing policies

### 6. Recommendations
- **recommendations** - AI-generated product suggestions
  - Relevance scoring (0-1)
  - Reasoning and estimated premiums
  - Customer feedback tracking

### 7. Admin & Configuration
- **admin_configs** - System-wide settings
- **api_keys** - Encrypted API credentials for:
  - OpenAI
  - Twilio/Exotel
  - SendGrid/SES

### 8. Audit & Analytics
- **audit_log** - Complete audit trail for compliance
  - Tracks all user actions
  - Stores before/after values
  - IP address and user agent logging

## Indexes

### Performance Indexes
- Email and phone lookups on leads
- Status-based queries
- Date range queries on activities
- Vector similarity search on products (IVFFlat)

### Foreign Key Indexes
All foreign key columns are indexed for join performance.

## Triggers

### Auto-Update Timestamps
All tables with `updated_at` columns have triggers that automatically update the timestamp on row modification.

## Vector Search (PGVector)

### Product Embeddings
- **Dimension**: 1536 (OpenAI text-embedding-3-small)
- **Index Type**: IVFFlat with cosine similarity
- **Lists**: 100 (suitable for 1K-100K rows)

### Usage Example
```sql
-- Find similar products
SELECT 
    id, 
    name, 
    1 - (embedding <=> query_embedding) AS similarity
FROM products
ORDER BY embedding <=> query_embedding
LIMIT 5;
```

## Security Considerations

### Sensitive Data
- Passwords: Hashed (bcrypt recommended)
- API Keys: Encrypted at rest
- PII: Consider encryption for phone, email, address

### Access Control
- Role-based permissions via `user_role` enum
- Audit logging for compliance
- Row-level security (RLS) can be added if needed

### Compliance
- GDPR: Personal data tracking via audit log
- DPDP (India): Consent tracking can be added
- Call recording consent: Store in lead metadata

## Sample Queries

### Get Agent's Active Leads
```sql
SELECT l.*, la.assigned_at
FROM leads l
JOIN lead_assignments la ON l.id = la.lead_id
WHERE la.agent_id = 'agent-uuid'
  AND la.is_active = true
  AND l.status NOT IN ('converted', 'rejected')
ORDER BY la.assigned_at DESC;
```

### Upcoming Scheduled Calls
```sql
SELECT cs.*, l.first_name, l.last_name, l.phone
FROM call_schedule cs
JOIN leads l ON cs.lead_id = l.id
WHERE cs.status = 'scheduled'
  AND cs.scheduled_time > NOW()
  AND cs.scheduled_time < NOW() + INTERVAL '24 hours'
ORDER BY cs.scheduled_time;
```

### Product Recommendation by Needs
```sql
SELECT p.*, r.relevance_score, r.reasoning
FROM recommendations r
JOIN products p ON r.product_id = p.id
WHERE r.lead_id = 'lead-uuid'
ORDER BY r.relevance_score DESC;
```

## Migration Strategy

### Initial Setup
1. Run `schema.sql` to create all tables and initial data
2. Verify extensions are enabled
3. Check indexes are created

### Future Migrations
Use a migration tool like:
- Flyway
- Liquibase
- Custom versioned SQL files

Store migration files in `database/migrations/` directory.

## Performance Tuning

### Recommended Settings (postgresql.conf)
```
shared_buffers = 256MB          # 25% of RAM (for small instances)
effective_cache_size = 1GB      # 50-75% of RAM
maintenance_work_mem = 64MB     # For index creation
checkpoint_completion_target = 0.9
wal_buffers = 16MB
default_statistics_target = 100
random_page_cost = 1.1          # For SSD
effective_io_concurrency = 200  # For SSD
```

### Monitoring Queries
- Use `pg_stat_statements` for query analysis
- Monitor `pg_stat_user_tables` for table usage
- Track index usage with `pg_stat_user_indexes`

## Backup Strategy

### Daily Backups
```bash
pg_dump -U postgres -h localhost insurance_platform > backup_$(date +%Y%m%d).sql
```

### Point-in-Time Recovery
Enable WAL archiving for production systems.

## Connection Pooling

Recommended: Use PgBouncer or HikariCP (in Spring Boot) for connection pooling.

## Notes

- All timestamps use `TIMESTAMP WITH TIME ZONE` for global compatibility
- UUIDs are used for primary keys to avoid sequence collisions in distributed systems
- JSONB is used for flexible metadata storage
- Arrays are used for simple list storage (tags, benefits, etc.)

## Support

For schema changes or questions, please refer to the main README or create an issue.

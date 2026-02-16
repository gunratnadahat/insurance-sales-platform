package com.insurance.platform.service;

import com.pgvector.PGvector;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for generating embeddings using OpenAI
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmbeddingService {
    
    private final EmbeddingModel embeddingModel;
    
    /**
     * Generate embedding for a single text
     */
    public PGvector generateEmbedding(String text) {
        if (text == null || text.trim().isEmpty()) {
            log.warn("Cannot generate embedding for empty text");
            return null;
        }
        
        try {
            log.debug("Generating embedding for text: {}", text.substring(0, Math.min(50, text.length())));
            
            EmbeddingResponse response = embeddingModel.call(
                new EmbeddingRequest(List.of(text), null)
            );
            
            if (response.getResults().isEmpty()) {
                log.error("No embedding returned from OpenAI");
                return null;
            }
            
            List<Double> embedding = response.getResult().getOutput();
            float[] floatArray = embedding.stream()
                    .map(Double::floatValue)
                    .collect(
                            () -> new float[embedding.size()],
                            (arr, val) -> arr[embedding.indexOf(val)] = val,
                            (arr1, arr2) -> {}
                    );
            
            // Convert to float array properly
            float[] embeddingArray = new float[embedding.size()];
            for (int i = 0; i < embedding.size(); i++) {
                embeddingArray[i] = embedding.get(i).floatValue();
            }
            
            log.debug("Successfully generated embedding with dimension: {}", embeddingArray.length);
            return new PGvector(embeddingArray);
            
        } catch (Exception e) {
            log.error("Error generating embedding: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate embedding", e);
        }
    }
    
    /**
     * Generate embedding for product (combines name and description)
     */
    public PGvector generateProductEmbedding(String name, String description) {
        String combinedText = String.format("%s. %s", name, description);
        return generateEmbedding(combinedText);
    }
    
    /**
     * Generate embedding for a query or needs description
     */
    public PGvector generateQueryEmbedding(String query) {
        return generateEmbedding(query);
    }
    
    /**
     * Convert PGvector to string representation for SQL queries
     */
    public String vectorToString(PGvector vector) {
        if (vector == null) {
            return null;
        }
        
        float[] values = vector.toArray();
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < values.length; i++) {
            sb.append(values[i]);
            if (i < values.length - 1) {
                sb.append(",");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}

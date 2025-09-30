package com.github.kurkov.ollamachatairag.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class VectorStoreRepository {
    private final JdbcTemplate jdbcTemplate;

    public VectorStoreRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean containsDocument(String filename) {
        String sql = "SELECT COUNT(*) FROM vector_store WHERE metadata ->> 'source' = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, filename);
        return count != null && count > 0;
    }
}

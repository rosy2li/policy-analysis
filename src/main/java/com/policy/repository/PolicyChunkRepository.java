package com.policy.repository;

import com.policy.model.Policy;
import com.policy.model.PolicyChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PolicyChunkRepository extends JpaRepository<PolicyChunk, Long> {
    
    // 根据政策对象查找所有分块
    List<PolicyChunk> findByPolicy(Policy policy);
    
    // 根据政策对象统计分块数量
    long countByPolicy(Policy policy);
    
    // 🆕 查找未向量化的分块
    List<PolicyChunk> findByIsEmbeddedFalse();
    
    // 🆕 查找已向量化的分块
    List<PolicyChunk> findByIsEmbeddedTrue();
    
    // 🆕 根据向量模型查找
    List<PolicyChunk> findByEmbeddingModel(String embeddingModel);
}
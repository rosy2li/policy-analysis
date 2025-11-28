package com.policy.repository;

import com.policy.model.Policy;
import com.policy.model.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PolicyTagsRepository extends JpaRepository<Tag, Long> {
    
    // 自定义方法需要特殊处理，因为policy_tags是关联表
    // 我们使用原生SQL查询
    
    // 为政策添加标签
    @Modifying
    @Query(value = "INSERT INTO policy_tags (policy_id, tag_id, confidence_score, created_at) VALUES (?1, ?2, ?3, NOW())", nativeQuery = true)
    void addTagToPolicy(Long policyId, Integer tagId, Double confidenceScore);
    
    // 移除政策的某个标签
    @Modifying
    @Query(value = "DELETE FROM policy_tags WHERE policy_id = ?1 AND tag_id = ?2", nativeQuery = true)
    void removeTagFromPolicy(Long policyId, Integer tagId);
    
    // 查找政策的所有标签
    @Query(value = "SELECT t.* FROM tags t JOIN policy_tags pt ON t.tag_id = pt.tag_id WHERE pt.policy_id = ?1", nativeQuery = true)
    List<Object[]> findTagsByPolicyId(Long policyId);
    
    // 查找具有某个标签的所有政策
    @Query(value = "SELECT p.* FROM policies p JOIN policy_tags pt ON p.policy_id = pt.policy_id WHERE pt.tag_id = ?1", nativeQuery = true)
    List<Object[]> findPoliciesByTagId(Integer tagId);
}

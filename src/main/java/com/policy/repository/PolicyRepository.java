package com.policy.repository;

import com.policy.model.Policy;
import com.policy.model.ProcessingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;  // 添加这行导入语句

@Repository
public interface PolicyRepository extends JpaRepository<Policy, Long> {
    
    // 根据来源国家查找政策
    List<Policy> findBySourceCountry(String sourceCountry);
    
    // 根据处理状态查找政策
    List<Policy> findByProcessingStatus(ProcessingStatus processingStatus);
    
    // 根据标题或内容包含关键词搜索
    List<Policy> findByTitleContainingOrContentContaining(String title, String content);
    
    // 根据标题包含关键词搜索
    List<Policy> findByTitleContaining(String keyword);
    
    // 根据内容包含关键词搜索
    List<Policy> findByContentContaining(String keyword);
    
    // 使用自定义查询进行搜索
    @Query("SELECT p FROM Policy p WHERE p.title LIKE %:keyword% OR p.content LIKE %:keyword%")
    List<Policy> searchByKeyword(@Param("keyword") String keyword);
    
    // 根据发布单位搜索
    List<Policy> findByPublishUnitContaining(String publishUnit);
    
    // 根据政策类型搜索
    List<Policy> findByPolicyType(String policyType);

    /**
     * 新增：查找所有已存在的文件路径（用于增量导入）
     */
    @Query("SELECT p.filePath FROM Policy p WHERE p.filePath IS NOT NULL")
    Set<String> findAllFilePaths();
    
    /**
     * 新增：根据文件路径查找政策（可选，用于检查文件是否存在）
     */
    List<Policy> findByFilePath(String filePath);
}
package com.policy.repository;

import com.policy.model.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TagRepository extends JpaRepository<Tag, Integer> {
    
    // 根据标签名查找（精确匹配）
    Optional<Tag> findByTagName(String tagName);
    
    // 根据标签名模糊搜索
    List<Tag> findByTagNameContaining(String tagName);
    
    // 检查标签是否存在
    boolean existsByTagName(String tagName);
}

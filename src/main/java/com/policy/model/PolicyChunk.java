package com.policy.model;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "policy_chunks")
public class PolicyChunk {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long chunkId;
    
    @ManyToOne
    @JoinColumn(name = "policy_id", nullable = false)
    private Policy policy;
    
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String chunkContent;
    
    // 🆕 增强向量存储字段
    @Column(columnDefinition = "JSON")
    private String embedding;  // 存储向量数组 [0.1, 0.2, 0.3, ...]
    
    @Column(name = "embedding_model")
    private String embeddingModel;  // 使用的模型名称
    
    @Column(name = "embedding_dimension")
    private Integer embeddingDimension;  // 向量维度
    
    @Column(name = "is_embedded")
    private Boolean isEmbedded = false;  // 是否已完成向量化
    
    @Column(name = "vector_norm")
    private Double vectorNorm;  // 向量模长，用于相似度计算优化
    
    private Integer chunkOrder;
    
    @Column(length = 50)
    private String chunkType;
    
    @Column(length = 200)
    private String sectionTitle;
    
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt = new Date();

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "embedded_at")
    private Date embeddedAt;  // 向量化时间

    // 空构造函数
    public PolicyChunk() {}

    // Getter和Setter方法
    public Long getChunkId() { return chunkId; }
    public void setChunkId(Long chunkId) { this.chunkId = chunkId; }

    public Policy getPolicy() { return policy; }
    public void setPolicy(Policy policy) { this.policy = policy; }

    public String getChunkContent() { return chunkContent; }
    public void setChunkContent(String chunkContent) { this.chunkContent = chunkContent; }

    public String getEmbedding() { return embedding; }
    public void setEmbedding(String embedding) { this.embedding = embedding; }

    public String getEmbeddingModel() { return embeddingModel; }
    public void setEmbeddingModel(String embeddingModel) { this.embeddingModel = embeddingModel; }

    public Integer getEmbeddingDimension() { return embeddingDimension; }
    public void setEmbeddingDimension(Integer embeddingDimension) { this.embeddingDimension = embeddingDimension; }

    public Boolean getIsEmbedded() { return isEmbedded; }
    public void setIsEmbedded(Boolean isEmbedded) { this.isEmbedded = isEmbedded; }

    public Double getVectorNorm() { return vectorNorm; }
    public void setVectorNorm(Double vectorNorm) { this.vectorNorm = vectorNorm; }

    public Integer getChunkOrder() { return chunkOrder; }
    public void setChunkOrder(Integer chunkOrder) { this.chunkOrder = chunkOrder; }

    public String getChunkType() { return chunkType; }
    public void setChunkType(String chunkType) { this.chunkType = chunkType; }

    public String getSectionTitle() { return sectionTitle; }
    public void setSectionTitle(String sectionTitle) { this.sectionTitle = sectionTitle; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getEmbeddedAt() { return embeddedAt; }
    public void setEmbeddedAt(Date embeddedAt) { this.embeddedAt = embeddedAt; }
}

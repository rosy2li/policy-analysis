package com.policy.model;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "policies")
public class Policy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long policyId;
    
    @Column(nullable = false, length = 500)
    private String title;
    
    @Column(length = 300)
    private String publishUnit;
    
    @Temporal(TemporalType.DATE)
    private Date publishTime;
    
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String content;
    
    @Column(length = 100)
    private String sourceCountry = "中国";
    
    @Column(length = 50)
    private String policyType;
    
    @Column(length = 50)
    private String fileType;
    
    @Column(name = "is_attachment")
    private Boolean isAttachment = false;
    
    @Column(length = 500)
    private String filePath;
    
    private Long fileSize;
    
    @Enumerated(EnumType.STRING)
    private ProcessingStatus processingStatus = ProcessingStatus.PENDING;  // 这里使用public枚举
    
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt = new Date();
    
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt = new Date();

    // 空构造函数
    public Policy() {}

    // Getter和Setter方法
    public Long getPolicyId() { return policyId; }
    public void setPolicyId(Long policyId) { this.policyId = policyId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getPublishUnit() { return publishUnit; }
    public void setPublishUnit(String publishUnit) { this.publishUnit = publishUnit; }

    public Date getPublishTime() { return publishTime; }
    public void setPublishTime(Date publishTime) { this.publishTime = publishTime; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getSourceCountry() { return sourceCountry; }
    public void setSourceCountry(String sourceCountry) { this.sourceCountry = sourceCountry; }

    public String getPolicyType() { return policyType; }
    public void setPolicyType(String policyType) { this.policyType = policyType; }

    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }

    public Boolean getIsAttachment() { return isAttachment; }
    public void setIsAttachment(Boolean isAttachment) { this.isAttachment = isAttachment; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }

    public ProcessingStatus getProcessingStatus() { return processingStatus; }
    public void setProcessingStatus(ProcessingStatus processingStatus) { this.processingStatus = processingStatus; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "Policy{" +
                "policyId=" + policyId +
                ", title='" + title + '\'' +
                ", publishUnit='" + publishUnit + '\'' +
                ", publishTime=" + publishTime +
                ", sourceCountry='" + sourceCountry + '\'' +
                ", processingStatus=" + processingStatus +
                '}';
    }
}
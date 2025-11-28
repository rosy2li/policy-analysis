package com.policy.service;

import com.policy.model.PolicyChunk;
import com.policy.repository.PolicyChunkRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class VectorService {
    
    @Autowired
    private PolicyChunkRepository policyChunkRepository;
    
    /**
     * 模拟向量化处理（实际项目中接入真实的向量化API）
     */
    public void processEmbeddingsForAllChunks() {
        List<PolicyChunk> chunks = policyChunkRepository.findByIsEmbeddedFalse();
        
        System.out.println("=== 开始向量化处理 ===");
        System.out.println("待处理分块数量: " + chunks.size());
        
        for (PolicyChunk chunk : chunks) {
            try {
                processSingleChunk(chunk);
                System.out.println("✅ 向量化完成: " + chunk.getChunkId());
            } catch (Exception e) {
                System.out.println("❌ 向量化失败: " + chunk.getChunkId() + " - " + e.getMessage());
            }
        }
        
        System.out.println("=== 向量化处理完成 ===");
    }
    
    /**
     * 处理单个分块的向量化
     */
    private void processSingleChunk(PolicyChunk chunk) {
        if (chunk.getIsEmbedded()) {
            return; // 已经向量化过了
        }
        
        // 🆕 模拟向量生成（实际项目中替换为真实的向量化API调用）
        double[] embedding = generateMockEmbedding(chunk.getChunkContent());
        
        // 转换为JSON字符串存储
        String embeddingJson = convertArrayToJson(embedding);
        
        // 计算向量模长（用于相似度计算优化）
        double norm = calculateVectorNorm(embedding);
        
        // 更新分块信息
        chunk.setEmbedding(embeddingJson);
        chunk.setEmbeddingModel("mock-embedding-v1");
        chunk.setEmbeddingDimension(embedding.length);
        chunk.setIsEmbedded(true);
        chunk.setVectorNorm(norm);
        chunk.setEmbeddedAt(new Date());
        
        policyChunkRepository.save(chunk);
    }
    
    /**
     * 🆕 模拟生成向量（实际项目中使用OpenAI、Sentence-BERT等）
     */
    private double[] generateMockEmbedding(String text) {
        int dimension = 384; // 常用向量维度
        double[] embedding = new double[dimension];
        
        // 简单的模拟：基于文本长度和字符分布的伪随机向量
        long seed = text.hashCode();
        java.util.Random random = new java.util.Random(seed);
        
        for (int i = 0; i < dimension; i++) {
            embedding[i] = random.nextGaussian(); // 正态分布随机数
        }
        
        // 归一化
        return normalizeVector(embedding);
    }
    
    /**
     * 向量归一化
     */
    private double[] normalizeVector(double[] vector) {
        double sum = 0.0;
        for (double v : vector) {
            sum += v * v;
        }
        double norm = Math.sqrt(sum);
        
        if (norm > 0) {
            for (int i = 0; i < vector.length; i++) {
                vector[i] /= norm;
            }
        }
        
        return vector;
    }
    
    /**
     * 计算向量模长
     */
    private double calculateVectorNorm(double[] vector) {
        double sum = 0.0;
        for (double v : vector) {
            sum += v * v;
        }
        return Math.sqrt(sum);
    }
    
    /**
     * 数组转JSON字符串
     */
    private String convertArrayToJson(double[] array) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < array.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(String.format("%.6f", array[i]));
        }
        sb.append("]");
        return sb.toString();
    }
    
    /**
     * 语义搜索：基于向量相似度找到最相关的政策分块
     */
    public List<SearchResult> semanticSearch(String query, int topK) {
        System.out.println("🔍 开始语义搜索: " + query);
        
        // 1. 将查询文本向量化
        double[] queryEmbedding = generateMockEmbedding(query);
        double queryNorm = calculateVectorNorm(queryEmbedding);
        
        // 2. 获取所有已向量化的分块
        List<PolicyChunk> allChunks = policyChunkRepository.findByIsEmbeddedTrue();
        System.out.println("搜索范围: " + allChunks.size() + " 个已向量化分块");
        
        // 3. 计算相似度并排序
        List<SearchResult> results = new ArrayList<>();
        
        for (PolicyChunk chunk : allChunks) {
            try {
                double similarity = calculateCosineSimilarity(queryEmbedding, chunk);
                results.add(new SearchResult(chunk, similarity));
            } catch (Exception e) {
                System.out.println("计算相似度失败: " + chunk.getChunkId());
            }
        }
        
        // 4. 按相似度排序并取前topK个
        results.sort((a, b) -> Double.compare(b.similarity, a.similarity));
        return results.subList(0, Math.min(topK, results.size()));
    }
    
    /**
     * 计算余弦相似度
     */
    private double calculateCosineSimilarity(double[] queryEmbedding, PolicyChunk chunk) {
        // 从JSON字符串解析分块的向量
        double[] chunkEmbedding = parseJsonToArray(chunk.getEmbedding());
        
        // 计算点积
        double dotProduct = 0.0;
        for (int i = 0; i < queryEmbedding.length; i++) {
            dotProduct += queryEmbedding[i] * chunkEmbedding[i];
        }
        
        // 使用预计算的模长优化计算
        double queryNorm = calculateVectorNorm(queryEmbedding);
        double chunkNorm = chunk.getVectorNorm();
        
        // 余弦相似度 = 点积 / (模长乘积)
        return dotProduct / (queryNorm * chunkNorm);
    }
    
    /**
     * 从JSON字符串解析向量数组
     */
    private double[] parseJsonToArray(String json) {
        try {
            // 简单的JSON解析：[0.1, 0.2, 0.3] -> double[]
            String cleanJson = json.replace("[", "").replace("]", "");
            String[] parts = cleanJson.split(",");
            double[] array = new double[parts.length];
            
            for (int i = 0; i < parts.length; i++) {
                array[i] = Double.parseDouble(parts[i].trim());
            }
            
            return array;
        } catch (Exception e) {
            throw new RuntimeException("解析向量JSON失败: " + json, e);
        }
    }
    
    /**
     * 搜索结果内部类
     */
    public static class SearchResult {
        public PolicyChunk chunk;
        public double similarity;
        
        public SearchResult(PolicyChunk chunk, double similarity) {
            this.chunk = chunk;
            this.similarity = similarity;
        }
    }
}
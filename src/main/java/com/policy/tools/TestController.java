package com.policy.tools;

import com.policy.model.Policy;
import com.policy.model.PolicyChunk;
import com.policy.repository.PolicyRepository;
import com.policy.repository.PolicyChunkRepository;
import com.policy.service.VectorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/test")
public class TestController {
    
    @Autowired
    private PolicyRepository policyRepository;
    
    @Autowired
    private PolicyChunkRepository policyChunkRepository;
    
    @Autowired
    private VectorService vectorService;
    
    @Autowired
    private PolicyDataImporter policyDataImporter;  // 添加这个注入
    
    /**
     * 测试接口：检查应用是否正常运行
     */
    @GetMapping("/hello")
    public String hello() {
        return "政策分析系统正常运行中！";
    }
    
    /**
     * 增量导入政策文件
     */
    @GetMapping("/incremental-import")
    public String incrementalImport() {
        try {
            // 由于PolicyDataImporter实现了CommandLineRunner，直接调用run方法
            policyDataImporter.run(new String[]{});
            return "增量导入完成！";
        } catch (Exception e) {
            return "增量导入失败: " + e.getMessage();
        }
    }
    
    /**
     * 手动触发增量导入指定国家
     */
    @GetMapping("/import-country")
    public String importCountry(@RequestParam String country) {
        try {
            String folderPath;
            String countryName;
            
            switch (country.toLowerCase()) {
                case "china":
                case "中国":
                    folderPath = "./policy_files/AIpolicytext-china";
                    countryName = "中国";
                    break;
                case "australia":
                case "澳大利亚":
                    folderPath = "./policy_files/AIpolicytext-Australia";
                    countryName = "澳大利亚";
                    break;
                default:
                    return "不支持的国家: " + country + "，支持的国家：中国、澳大利亚";
            }
            
            // 调用PolicyDataImporter的增量导入方法
            policyDataImporter.importPoliciesIncrementally(folderPath, countryName);
            return countryName + "政策导入完成！";
        } catch (Exception e) {
            return "导入失败: " + e.getMessage();
        }
    }
    
    /**
     * 查看文件路径统计
     */
    @GetMapping("/file-stats")
    public String getFileStats() {
        try {
            Set<String> existingPaths = policyRepository.findAllFilePaths();
            long totalPolicies = policyRepository.count();
            long policiesWithPath = existingPaths.size();
            
            String stats = "文件路径统计:<br>";
            stats += "总政策数: " + totalPolicies + "<br>";
            stats += "有文件路径的政策: " + policiesWithPath + "<br>";
            stats += "缺失文件路径的政策: " + (totalPolicies - policiesWithPath) + "<br><br>";
            
            // 显示前10个文件路径作为示例
            stats += "示例文件路径:<br>";
            int count = 0;
            for (String path : existingPaths) {
                if (count < 10) {
                    stats += "• " + path + "<br>";
                    count++;
                } else {
                    break;
                }
            }
            if (existingPaths.size() > 10) {
                stats += "... 还有 " + (existingPaths.size() - 10) + " 个文件<br>";
            }
            
            return stats;
        } catch (Exception e) {
            return "获取文件统计失败: " + e.getMessage();
        }
    }
    
    /**
     * 强制重新处理所有政策（删除后重新导入）
     */
    @GetMapping("/force-reimport")
    public String forceReimport() {
        try {
            // 先删除所有相关数据
            policyChunkRepository.deleteAll();
            policyRepository.deleteAll();
            
            // 然后重新导入
            policyDataImporter.run(new String[]{});
            
            return "强制重新导入完成！所有数据已清空并重新导入";
        } catch (Exception e) {
            return "强制重新导入失败: " + e.getMessage();
        }
    }
    
    /**
     * 为所有政策生成分块（只处理还没有分块的政策）
     */
    @GetMapping("/process-chunks")
    public String processAllChunks() {
        // 1. 获取所有政策
        List<Policy> allPolicies = policyRepository.findAll();
        
        int processedCount = 0;  // 处理了多少条政策
        int skippedCount = 0;    // 跳过了多少条政策（已有分块）
        int totalChunks = 0;     // 总共生成了多少个分块
        
        // 2. 遍历每条政策
        for (Policy policy : allPolicies) {
            // 检查这条政策是否已经有分块了
            List<PolicyChunk> existingChunks = policyChunkRepository.findByPolicy(policy);
            
            if (existingChunks.isEmpty()) {
                // 如果没有分块，就生成分块
                List<PolicyChunk> newChunks = splitPolicyIntoChunks(policy);
                policyChunkRepository.saveAll(newChunks);
                processedCount++;
                totalChunks += newChunks.size();
                System.out.println("✅ 政策 '" + policy.getTitle() + "' 生成 " + newChunks.size() + " 个分块");
            } else {
                // 如果已经有分块，就跳过
                skippedCount++;
                System.out.println("⏭️  政策 '" + policy.getTitle() + "' 已有分块，跳过");
            }
        }
        
        // 3. 返回处理结果
        String result = "分块处理完成！<br>";
        result += "总共处理政策: " + allPolicies.size() + " 条<br>";
        result += "新增分块政策: " + processedCount + " 条<br>";
        result += "跳过已有政策: " + skippedCount + " 条<br>";
        result += "生成分块总数: " + totalChunks + " 个<br>";
        
        return result;
    }
    
    /**
     * 强制重新生成所有分块（即使已有分块也会重新生成）
     */
    @GetMapping("/force-process-chunks")
    public String forceProcessAllChunks() {
        System.out.println("=== 强制重新生成分块 ===");
        
        // 1. 先删除所有现有分块
        policyChunkRepository.deleteAll();
        System.out.println("已清空所有现有分块");
        
        // 2. 获取所有政策
        List<Policy> allPolicies = policyRepository.findAll();
        System.out.println("总政策数量: " + allPolicies.size());
        
        int processedCount = 0;
        int totalChunks = 0;
        
        // 3. 为每条政策生成分块
        for (Policy policy : allPolicies) {
            System.out.println("处理政策: ID=" + policy.getPolicyId() + ", 标题=" + policy.getTitle());
            
            List<PolicyChunk> newChunks = splitPolicyIntoChunks(policy);
            System.out.println("  生成分块数量: " + newChunks.size());
            
            if (!newChunks.isEmpty()) {
                policyChunkRepository.saveAll(newChunks);
                processedCount++;
                totalChunks += newChunks.size();
                System.out.println("  ✅ 保存分块成功");
            } else {
                System.out.println("  ⚠️  没有生成任何分块");
            }
            System.out.println("---");
        }
        
        String result = "强制分块处理完成！<br>";
        result += "处理政策: " + processedCount + " 条<br>";
        result += "生成分块总数: " + totalChunks + " 个<br>";
        
        return result;
    }
    
    /**
     * 查看分块统计信息
     */
    @GetMapping("/chunk-stats")
    public String getChunkStats() {
        long totalPolicies = policyRepository.count();
        long totalChunks = policyChunkRepository.count();
        
        String stats = "数据统计:<br>";
        stats += "总政策数: " + totalPolicies + " 条<br>";
        stats += "总分块数: " + totalChunks + " 个<br>";
        
        return stats;
    }
    
    /**
     * 向量化处理接口
     */
    @GetMapping("/process-embeddings")
    public String processEmbeddings() {
        vectorService.processEmbeddingsForAllChunks();
        return "向量化处理已完成！";
    }
    
    /**
     * 向量化统计
     */
    @GetMapping("/embedding-stats")
    public String getEmbeddingStats() {
        long totalChunks = policyChunkRepository.count();
        long embeddedChunks = policyChunkRepository.findByIsEmbeddedTrue().size();
        long notEmbeddedChunks = policyChunkRepository.findByIsEmbeddedFalse().size();
        
        String stats = "向量化统计:<br>";
        stats += "总分块数: " + totalChunks + " 个<br>";
        stats += "已向量化: " + embeddedChunks + " 个<br>";
        stats += "未向量化: " + notEmbeddedChunks + " 个<br>";
        stats += "完成度: " + String.format("%.1f", (double)embeddedChunks/totalChunks*100) + "%<br>";
        
        return stats;
    }
    
    /**
     * 关键词搜索接口
     */
    @GetMapping("/search")
    public String keywordSearch(@RequestParam String query) {
        // 简单的关键词搜索
        List<Policy> policies = policyRepository.findByTitleContainingOrContentContaining(query, query);
        
        String result = "🔤 关键词搜索结果<br>";
        result += "搜索查询: " + query + "<br>";
        result += "找到 " + policies.size() + " 条相关政策<br><br>";
        
        for (int i = 0; i < Math.min(policies.size(), 5); i++) {
            Policy policy = policies.get(i);
            result += (i + 1) + ". " + policy.getTitle() + "<br>";
            result += "   发布单位: " + policy.getPublishUnit() + "<br>";
            result += "   类型: " + policy.getPolicyType() + "<br><br>";
        }
        
        return result;
    }
    
    /**
     * 向量语义搜索接口
     */
    @GetMapping("/vector-search")
    public String vectorSearch(@RequestParam String query, 
                              @RequestParam(defaultValue = "5") int topK) {
        try {
            List<VectorService.SearchResult> results = vectorService.semanticSearch(query, topK);
            
            String result = "🔍 向量语义搜索结果<br>";
            result += "搜索查询: <strong>" + query + "</strong><br>";
            result += "找到 " + results.size() + " 个相关分块<br><br>";
            
            for (int i = 0; i < results.size(); i++) {
                VectorService.SearchResult searchResult = results.get(i);
                PolicyChunk chunk = searchResult.chunk;
                Policy policy = chunk.getPolicy();
                
                result += "<div style='border: 1px solid #ccc; padding: 10px; margin: 10px 0;'>";
                result += "<strong>" + (i + 1) + ". 相似度: " + String.format("%.4f", searchResult.similarity) + "</strong><br>";
                result += "政策标题: " + policy.getTitle() + "<br>";
                result += "发布单位: " + policy.getPublishUnit() + "<br>";
                result += "段落标题: " + chunk.getSectionTitle() + "<br>";
                result += "相关内容: " + (chunk.getChunkContent().length() > 200 ? 
                    chunk.getChunkContent().substring(0, 200) + "..." : chunk.getChunkContent()) + "<br>";
                result += "</div>";
            }
            
            return result;
        } catch (Exception e) {
            return "搜索失败: " + e.getMessage();
        }
    }
    
    /**
     * 查看单个政策的所有分块
     */
    @GetMapping("/policy-chunks")
    public String getPolicyChunks(@RequestParam Long policyId) {
        Policy policy = policyRepository.findById(policyId).orElse(null);
        if (policy == null) {
            return "政策不存在";
        }
        
        List<PolicyChunk> chunks = policyChunkRepository.findByPolicy(policy);
        
        String result = "政策: " + policy.getTitle() + "<br>";
        result += "分块数量: " + chunks.size() + "<br><br>";
        
        for (int i = 0; i < chunks.size(); i++) {
            PolicyChunk chunk = chunks.get(i);
            result += "分块 " + (i + 1) + ":<br>";
            result += "类型: " + chunk.getChunkType() + "<br>";
            result += "标题: " + chunk.getSectionTitle() + "<br>";
            result += "已向量化: " + (chunk.getIsEmbedded() ? "是" : "否") + "<br>";
            result += "内容: " + (chunk.getChunkContent().length() > 100 ? 
                chunk.getChunkContent().substring(0, 100) + "..." : chunk.getChunkContent()) + "<br><br>";
        }
        
        return result;
    }
    
    /**
     * 系统状态总览
     */
    @GetMapping("/status")
    public String getSystemStatus() {
        long totalPolicies = policyRepository.count();
        long totalChunks = policyChunkRepository.count();
        long embeddedChunks = policyChunkRepository.findByIsEmbeddedTrue().size();
        
        String status = "🏢 政策分析系统状态总览<br><br>";
        status += "📊 数据统计:<br>";
        status += "• 政策数量: " + totalPolicies + " 条<br>";
        status += "• 分块数量: " + totalChunks + " 个<br>";
        status += "• 向量化进度: " + embeddedChunks + "/" + totalChunks + " (" + 
                 String.format("%.1f", (double)embeddedChunks/totalChunks*100) + "%)<br><br>";
        
        status += "🔧 可用功能:<br>";
        status += "• <a href=\"/api/test/incremental-import\">增量导入</a><br>";
        status += "• <a href=\"/api/test/import-country?country=中国\">导入中国政策</a><br>";
        status += "• <a href=\"/api/test/file-stats\">文件统计</a><br>";
        status += "• <a href=\"/api/test/process-chunks\">分块处理</a><br>";
        status += "• <a href=\"/api/test/process-embeddings\">向量化处理</a><br>";
        status += "• <a href=\"/api/test/chunk-stats\">分块统计</a><br>";
        status += "• <a href=\"/api/test/embedding-stats\">向量化统计</a><br>";
        status += "• <a href=\"/api/test/search?query=人工智能\">关键词搜索</a><br>";
        status += "• <a href=\"/api/test/vector-search?query=人工智能\">向量语义搜索</a><br>";
        
        return status;
    }
    
    /**
     * 改进的分块方法 - 处理格式丢失的情况
     */
    private List<PolicyChunk> splitPolicyIntoChunks(Policy policy) {
        List<PolicyChunk> chunks = new ArrayList<>();
        
        if (policy.getContent() == null || policy.getContent().trim().isEmpty()) {
            return chunks;
        }
        
        String content = policy.getContent();
        System.out.println("处理政策: " + policy.getTitle() + ", 内容长度: " + content.length());
        
        // 方法1：尝试按换行符分割
        String[] lines = content.split("\n");
        System.out.println("按\\n分割得到 " + lines.length + " 行");
        
        // 如果换行符很少或没有，使用方法2：按句子分割
        if (lines.length <= 1 || (lines.length == 2 && lines[1].isEmpty())) {
            System.out.println("检测到格式丢失，使用句子分割法");
            return splitBySentences(policy, content);
        }
        
        // 正常处理：按段落合并
        List<String> paragraphs = new ArrayList<>();
        StringBuilder currentParagraph = new StringBuilder();
        
        for (String line : lines) {
            line = line.trim();
            
            if (line.isEmpty()) {
                // 空行，保存当前段落
                if (currentParagraph.length() > 0) {
                    paragraphs.add(currentParagraph.toString());
                    currentParagraph = new StringBuilder();
                }
                continue;
            }
            
            // 添加到当前段落
            if (currentParagraph.length() > 0) {
                currentParagraph.append(" ");
            }
            currentParagraph.append(line);
            
            // 如果段落过长，保存并重新开始
            if (currentParagraph.length() > 600) {
                paragraphs.add(currentParagraph.toString());
                currentParagraph = new StringBuilder();
            }
        }
        
        // 添加最后一个段落
        if (currentParagraph.length() > 0) {
            paragraphs.add(currentParagraph.toString());
        }
        
        // 转换为分块
        for (int i = 0; i < paragraphs.size(); i++) {
            String paragraph = paragraphs.get(i);
            if (paragraph.length() >= 50) {
                PolicyChunk chunk = createChunk(policy, i, paragraph, "段落 " + (i + 1));
                chunks.add(chunk);
            }
        }
        
        System.out.println("生成分块数量: " + chunks.size());
        return chunks;
    }

    /**
     * 备用方案：按句子分割（当格式丢失时）
     */
    private List<PolicyChunk> splitBySentences(Policy policy, String content) {
        List<PolicyChunk> chunks = new ArrayList<>();
        
        // 按中文句子结束符分割
        String[] sentences = content.split("[。！？；.!?;]");
        
        List<String> paragraphs = new ArrayList<>();
        StringBuilder currentBlock = new StringBuilder();
        
        for (String sentence : sentences) {
            sentence = sentence.trim();
            if (sentence.isEmpty()) continue;
            
            if (currentBlock.length() > 0) {
                currentBlock.append("。");
            }
            currentBlock.append(sentence);
            
            // 每2-3个句子组成一个段落，或者达到一定长度
            if (currentBlock.length() >= 200) {
                paragraphs.add(currentBlock.toString());
                currentBlock = new StringBuilder();
            }
        }
        
        // 添加最后一个块
        if (currentBlock.length() > 0) {
            paragraphs.add(currentBlock.toString());
        }
        
        // 转换为分块
        for (int i = 0; i < paragraphs.size(); i++) {
            String paragraph = paragraphs.get(i);
            if (paragraph.length() >= 50) {
                PolicyChunk chunk = createChunk(policy, i, paragraph, "文本块 " + (i + 1));
                chunks.add(chunk);
            }
        }
        
        System.out.println("句子分割生成分块: " + chunks.size());
        return chunks;
    }

    /**
     * 创建分块对象的辅助方法
     */
    private PolicyChunk createChunk(Policy policy, int order, String content, String title) {
        PolicyChunk chunk = new PolicyChunk();
        chunk.setPolicy(policy);
        chunk.setChunkOrder(order);
        chunk.setChunkContent(content);
        chunk.setChunkType("PARAGRAPH");
        chunk.setSectionTitle(title);
        return chunk;
    }
}
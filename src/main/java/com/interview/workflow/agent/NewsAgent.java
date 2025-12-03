package com.interview.workflow.agent;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;

import com.interview.workflow.engine.WorkflowContext;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.Map;
import java.util.Objects;

/**
 * Agent2: 新闻摘要Agent
 * 使用LLM基于当前科技事件生成新闻摘要
 */
@Slf4j
public class NewsAgent extends Agent {
    
    private static final String DEFAULT_PROMPT = 
        "请提供今日3条顶级科技新闻的简要摘要。" +
        "保持简洁，总共约100字。";
    
    private static final String FALLBACK_SUMMARY = 
        "科技新闻摘要：" +
        "1. AI语言模型的进步持续加速。" +
        "2. 云计算平台扩展全球基础设施。" +
        "3. 网络安全仍是企业首要任务。";
    
    private final ChatLanguageModel chatModel;
    
    /**
     * 使用完整的OpenAI配置构造NewsAgent
     * 
     * @param apiKey OpenAI API密钥（必需）
     * @param baseUrl OpenAI API基础URL（必需）
     * @param modelName 要使用的模型名称（必需）
     * @param temperature 采样温度（必需）
     * @param timeout 请求超时时间（秒）（必需）
     * @throws NullPointerException 如果任何参数为null
     * @throws IllegalArgumentException 如果温度不在[0.0, 2.0]范围内
     */
    public NewsAgent(String apiKey, String baseUrl, String modelName, 
                     Double temperature, Integer timeout) {
        Objects.requireNonNull(apiKey, "API密钥不能为null");
        Objects.requireNonNull(baseUrl, "Base URL不能为null");
        Objects.requireNonNull(modelName, "模型名称不能为null");
        Objects.requireNonNull(temperature, "温度不能为null");
        Objects.requireNonNull(timeout, "超时时间不能为null");
        
        if (temperature < 0.0 || temperature > 2.0) {
            throw new IllegalArgumentException(
                "温度必须在0.0和2.0之间，实际值: " + temperature);
        }
        
        this.chatModel = OpenAiChatModel.builder()
            .apiKey(apiKey)
            .baseUrl(baseUrl)
            .modelName(modelName)
            .temperature(temperature)
            .timeout(Duration.ofSeconds(timeout))
            .logRequests(true)
            .logResponses(true)
            .build();
        
        log.debug("NewsAgent已初始化，模型: {}，baseUrl: {}", modelName, baseUrl);
    }
    
    /**
     * 执行新闻摘要Agent
     * 
     * @param inputs 输入数据映射（未使用）
     * @return 生成的新闻摘要字符串
     */
    @Override
    public Object execute(Map<String, Object> inputs) {
        log.info("[{}] 开始生成新闻摘要...", nodeId);
        
        // PROCESS: 调用LLM
        String summary;
        try {
            summary = chatModel.generate(DEFAULT_PROMPT);
            
            if (summary == null || summary.trim().isEmpty()) {
                log.warn("[{}] LLM返回空响应，使用fallback", nodeId);
                summary = FALLBACK_SUMMARY;
            }
            
        } catch (Exception e) {
            log.error("[{}] 调用LLM时出错，使用fallback摘要", nodeId, e);
            summary = FALLBACK_SUMMARY;
        }
        
        // OUTPUT: 返回新闻摘要
        log.info("[{}] 新闻摘要生成成功", nodeId);
        log.debug("[{}] 摘要内容: {}", nodeId, summary);
        
        return summary;
    }
}

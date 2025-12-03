package com.interview.workflow.agent;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Agent3: 综合建议Agent
 * 动态组合所有依赖Agent的输出，提供可执行的建议
 */
@Slf4j
public class AdvisorAgent extends Agent {
    
    private static final String PROMPT_TEMPLATE = 
        "基于以下信息，提供全面的每日建议：\n\n%s\n" +
        "请提供可执行的建议（约150字）。";
    
    private static final String FALLBACK_ADVICE = 
        "每日建议：基于可用信息，" +
        "保持平衡的生活节奏。" +
        "及时了解时事和天气状况。" +
        "在工作效率和身心健康之间找到平衡。";
    
    private final ChatLanguageModel chatModel;
    
    /**
     * 使用完整的OpenAI配置构造AdvisorAgent
     * 
     * @param apiKey OpenAI API密钥（必需）
     * @param baseUrl OpenAI API基础URL（必需）
     * @param modelName 要使用的模型名称（必需）
     * @param temperature 采样温度（必需）
     * @param timeout 请求超时时间（秒）（必需）
     * @throws NullPointerException 如果任何参数为null
     * @throws IllegalArgumentException 如果温度不在[0.0, 2.0]范围内
     */
    public AdvisorAgent(String apiKey, String baseUrl, String modelName, 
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
        
        log.debug("AdvisorAgent已初始化，模型: {}，baseUrl: {}", modelName, baseUrl);
    }
    
    /**
     * 执行建议Agent
     * 接收输入数据，并使用LLM生成综合建议
     * 
     * @param inputs 输入数据映射
     * @return 生成的综合建议字符串
     */
    @Override
    public Object execute(Map<String, Object> inputs) {
        log.info("[{}] 开始生成综合建议...", nodeId);
        
        if (inputs == null || inputs.isEmpty()) {
            log.warn("[{}] 未收到输入数据，使用fallback", nodeId);
            return FALLBACK_ADVICE;
        }
        
        log.info("[{}] 收到 {} 个输入", nodeId, inputs.size());
        
        // 处理：动态构建包含所有输入的提示词
        StringBuilder contextBuilder = new StringBuilder();
        inputs.forEach((sourceId, output) -> {
            contextBuilder.append(String.format("[%s]:\n%s\n\n", sourceId, output));
        });
        
        String prompt = String.format(PROMPT_TEMPLATE, contextBuilder.toString());
        
        // 调用LLM生成综合建议
        String advice;
        try {
            advice = chatModel.generate(prompt);
            
            if (advice == null || advice.trim().isEmpty()) {
                log.warn("[{}] LLM返回空响应，使用fallback", nodeId);
                advice = FALLBACK_ADVICE;
            }
            
        } catch (Exception e) {
            log.error("[{}] 调用LLM时出错，使用fallback建议", nodeId, e);
            advice = FALLBACK_ADVICE;
        }
        
        // 输出：返回综合建议
        log.info("[{}] 综合建议生成成功", nodeId);
        log.debug("[{}] 建议内容: {}", nodeId, advice);
        
        return advice;
    }
}

package com.interview.workflow.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAI配置属性
 * 从application.yml映射前缀为"openai"的属性
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "openai")
public class OpenAiConfig {
    
    /**
     * 用于认证的OpenAI API密钥
     */
    private String apiKey;
    
    /**
     * OpenAI API端点的基础URL
     * 默认: https://api.openai.com/v1
     */
    private String baseUrl = "https://api.openai.com/v1";
    
    /**
     * 用于聊天补全的模型名称
     * 默认: gpt-3.5-turbo
     */
    private String modelName = "gpt-3.5-turbo";
    
    /**
     * 采样温度（0.0 - 2.0）
     * 更高的值使输出更随机，更低的值更确定
     * 默认: 0.7
     */
    private Double temperature = 0.7;
    
    /**
     * 请求超时时间（秒）
     * 默认: 60秒
     */
    private Integer timeout = 60;
}

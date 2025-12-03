package com.interview.workflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.interview.workflow.agent.*;
import com.interview.workflow.config.OpenAiConfig;
import com.interview.workflow.engine.WorkflowContext;
import com.interview.workflow.engine.WorkflowEngine;
import com.interview.workflow.model.WorkflowDefinition;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;

/**
 * Agent工作流系统的主Spring Boot应用
 * 
 */
@Slf4j
@SpringBootApplication
@RequiredArgsConstructor
public class WorkflowApplication {
    
    private static final String WORKFLOW_CONFIG_FILE = "workflow-definition.json";
    private static final String SEPARATOR = "========================================";
    
    private final OpenAiConfig openAiConfig;
    
    /**
     * 应用程序入口点
     * 
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(WorkflowApplication.class, args);
    }
    
    /**
     * 创建CommandLineRunner bean以在启动时执行工作流
     * 
     * @param workflowEngine 工作流引擎（由Spring注入）
     * @return 执行演示工作流的CommandLineRunner
     */
    @Bean
    public CommandLineRunner run(WorkflowEngine workflowEngine) {
        return args -> {
            try {
                log.info("使用OpenAI baseUrl启动Agent工作流系统: {}", 
                         openAiConfig.getBaseUrl());
                
                // 从JSON加载工作流定义
                WorkflowDefinition workflow = loadWorkflowDefinition();
                
                // 使用OpenAI配置创建Agent工厂
                WorkflowEngine.AgentFactory agentFactory = this::createAgent;
                
                // 执行工作流
                WorkflowContext context = workflowEngine.executeWorkflow(workflow, agentFactory);
                
                // 打印最终结果
                printResults(context);
                
            } catch (Exception e) {
                log.error("运行工作流时发生致命错误", e);
                System.exit(1);
            }
        };
    }
    
    /**
     * 根据类名创建Agent实例
     * 
     * @param agentClassName Agent的简单类名
     * @return 创建的Agent实例
     * @throws IllegalArgumentException 如果Agent类未知
     */
    private Agent createAgent(String agentClassName) {
        log.debug("创建Agent: {}", agentClassName);
        
        switch (agentClassName) {
            case "WeatherAgent":
                return new WeatherAgent();
                
            case "NewsAgent":
                return new NewsAgent(
                    openAiConfig.getApiKey(),
                    openAiConfig.getBaseUrl(),
                    openAiConfig.getModelName(),
                    openAiConfig.getTemperature(),
                    openAiConfig.getTimeout()
                );
                
            case "AdvisorAgent":
                return new AdvisorAgent(
                    openAiConfig.getApiKey(),
                    openAiConfig.getBaseUrl(),
                    openAiConfig.getModelName(),
                    openAiConfig.getTemperature(),
                    openAiConfig.getTimeout()
                );
                
            default:
                String errorMsg = "未知的Agent类: " + agentClassName;
                log.error(errorMsg);
                throw new IllegalArgumentException(errorMsg);
        }
    }
    
    /**
     * 从JSON资源文件加载工作流定义
     * 
     * @return 加载的工作流定义
     * @throws IOException 如果无法读取或解析文件
     */
    private WorkflowDefinition loadWorkflowDefinition() throws IOException {
        log.debug("从以下位置加载工作流定义: {}", WORKFLOW_CONFIG_FILE);
        
        ObjectMapper mapper = new ObjectMapper();
        try (InputStream inputStream = new ClassPathResource(WORKFLOW_CONFIG_FILE).getInputStream()) {
            WorkflowDefinition workflow = mapper.readValue(inputStream, WorkflowDefinition.class);
            log.info("已加载工作流: {}，包含 {} 个节点", 
                     workflow.getWorkflowId(), 
                     workflow.getNodes().size());
            return workflow;
        }
    }
    
    /**
     * 将工作流执行结果打印到控制台
     * 
     * @param context 包含所有Agent输出的工作流上下文
     */
    private void printResults(WorkflowContext context) {
        log.info("\n");
        log.info(SEPARATOR);
        log.info("工作流执行结果");
        log.info(SEPARATOR);
        
        context.getAgentOutputs().forEach((nodeId, output) -> {
            log.info("\n[{}] 输出:", nodeId);
            log.info("{}", output);
        });
        
        log.info("\n{}", SEPARATOR);
        log.info("工作流执行成功完成");
        log.info(SEPARATOR);
    }
}

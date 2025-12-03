package com.interview.workflow.engine;

import com.interview.workflow.agent.Agent;
import com.interview.workflow.model.NodeDefinition;
import com.interview.workflow.model.WorkflowDefinition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

/**
 * 主工作流执行引擎
 */
@Slf4j
@Component
public class WorkflowEngine {
    private static final int MAX_ITERATIONS = 100;
    private static final long ITERATION_DELAY_MS = 100;
    
    /**
     * 执行工作流
     * @param workflow 工作流定义
     * @param agentFactory Agent实例创建工厂
     * @return 包含所有输出的工作流上下文
     */
    public WorkflowContext executeWorkflow(
            WorkflowDefinition workflow,
            AgentFactory agentFactory) {
        
        log.info("========================================");
        log.info("开始执行工作流: {}", workflow.getWorkflowId());
        log.info("描述: {}", workflow.getDescription());
        log.info("========================================");
        
        DAGScheduler scheduler = new DAGScheduler(workflow);
        WorkflowContext context = new WorkflowContext();
        ExecutorService executor = Executors.newFixedThreadPool(3);
        
        try {
            int iterations = 0;
            while (!scheduler.isWorkflowComplete() && iterations < MAX_ITERATIONS) {
                List<String> readyNodes = scheduler.getReadyNodes();
                
                if (readyNodes.isEmpty()) {
                    // 没有就绪节点，等待一下
                    Thread.sleep(ITERATION_DELAY_MS);
                    iterations++;
                    continue;
                }
                
                // 执行就绪节点（可能并行）
                List<Future<?>> futures = new ArrayList<>();
                for (String nodeId : readyNodes) {
                    scheduler.markRunning(nodeId);
                    
                    Future<?> future = executor.submit(() -> {
                        executeNode(nodeId, scheduler, context, agentFactory);
                    });
                    futures.add(future);
                }
                
                // 等待所有提交的任务完成
                for (Future<?> future : futures) {
                    future.get();
                }
                
                iterations++;
            }
            
            if (iterations >= MAX_ITERATIONS) {
                log.error("工作流执行超过最大迭代次数");
            }
            
            log.info("========================================");
            log.info("工作流完成: {}", workflow.getWorkflowId());
            log.info("========================================");
            
        } catch (Exception e) {
            log.error("执行工作流时出错", e);
        } finally {
            executor.shutdown();
        }
        
        return context;
    }
    
    /**
     * 执行单个节点
     */
    private void executeNode(
            String nodeId,
            DAGScheduler scheduler,
            WorkflowContext context,
            AgentFactory agentFactory) {
        
        NodeDefinition nodeDef = scheduler.getNodeDefinition(nodeId);
        
        try {
            log.info("执行节点: {} (Agent: {})", nodeId, nodeDef.getAgentClass());
            
            // 创建Agent实例
            Agent agent = agentFactory.createAgent(nodeDef.getAgentClass());
            agent.setNodeId(nodeId);
            
            // 设置参数
            agent.setParameters(nodeDef.getParameters());
            
            // 准备输入数据（从依赖中收集）
            Map<String, Object> inputs = new HashMap<>();
            for (String depId : nodeDef.getDependencies()) {
                if (context.hasOutput(depId)) {
                    inputs.put(depId, context.getOutput(depId));
                }
            }
            
            log.debug("节点 {} 配置了 {} 个输入和 {} 个参数",
                     nodeId, inputs.size(), nodeDef.getParameters().size());
            
            // 带超时执行Agent
            Long timeoutSeconds = nodeDef.getTimeoutSeconds();
            Object output;
            
            if (timeoutSeconds != null && timeoutSeconds > 0) {
                // 使用CompletableFuture实现超时
                CompletableFuture<Object> future = CompletableFuture.supplyAsync(
                    () -> agent.execute(inputs)
                );
                
                try {
                    output = future.get(timeoutSeconds, TimeUnit.SECONDS);
                } catch (TimeoutException e) {
                    future.cancel(true);
                    throw new RuntimeException(
                        String.format("节点 %s 执行超时，超过 %d 秒", 
                                     nodeId, timeoutSeconds), e);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("节点执行被中断", e);
                } catch (ExecutionException e) {
                    throw new RuntimeException("节点执行失败", e.getCause());
                }
            } else {
                // 无超时执行
                output = agent.execute(inputs);
            }
            
            // 将输出存储到上下文
            context.setOutput(nodeId, output);
            
            // 标记为已完成
            scheduler.markCompleted(nodeId);
            
            log.info("节点 {} 成功完成", nodeId);
            
        } catch (Exception e) {
            log.error("执行节点 {} 时出错", nodeId, e);
            scheduler.markFailed(nodeId);
        }
    }
    
    /**
     * 创建Agent实例的工厂接口
     */
    public interface AgentFactory {
        Agent createAgent(String agentClassName) throws Exception;
    }
}

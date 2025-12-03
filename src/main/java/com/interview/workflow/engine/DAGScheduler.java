package com.interview.workflow.engine;

import com.interview.workflow.model.LogicExpression;
import com.interview.workflow.model.NodeDefinition;
import com.interview.workflow.model.NodeState;
import com.interview.workflow.model.WorkflowDefinition;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * DAG调度器，用于管理工作流执行顺序和依赖关系
 */
@Slf4j
public class DAGScheduler {
    private final WorkflowDefinition workflow;
    private final Map<String, NodeState> nodeStates = new ConcurrentHashMap<>();
    private final Map<String, NodeDefinition> nodeMap = new HashMap<>();
    
    public DAGScheduler(WorkflowDefinition workflow) {
        this.workflow = workflow;
        initializeNodes();
    }
    
    /**
     * 初始化节点状态并构建节点映射
     */
    private void initializeNodes() {
        for (NodeDefinition node : workflow.getNodes()) {
            nodeStates.put(node.getNodeId(), NodeState.PENDING);
            nodeMap.put(node.getNodeId(), node);
        }
    }
    
    /**
     * 获取准备就绪可以执行的节点（所有依赖已满足）
     * @return 就绪节点ID列表
     */
    public List<String> getReadyNodes() {
        List<String> readyNodes = new ArrayList<>();
        
        for (NodeDefinition node : workflow.getNodes()) {
            String nodeId = node.getNodeId();
            
            // 跳过已经在运行或已完成的节点
            NodeState state = nodeStates.get(nodeId);
            if (state != NodeState.PENDING) {
                continue;
            }
            
            // 检查依赖是否满足
            if (areDependenciesSatisfied(node)) {
                readyNodes.add(nodeId);
            }
        }
        
        return readyNodes;
    }
    
    /**
     * 根据逻辑表达式检查节点的依赖是否满足
     * @param node 要检查的节点
     * @return 依赖是否满足
     */
    private boolean areDependenciesSatisfied(NodeDefinition node) {
        List<String> dependencies = node.getDependencies();
        
        // 没有依赖意味着可以执行
        if (dependencies == null || dependencies.isEmpty()) {
            return true;
        }
        
        LogicExpression expression = node.getLogicExpression();
        
        switch (expression) {
            case AND:
                // 所有依赖必须都已完成
                return dependencies.stream()
                    .allMatch(depId -> nodeStates.get(depId) == NodeState.COMPLETED);
                
            case OR:
                // 至少一个依赖已完成
                return dependencies.stream()
                    .anyMatch(depId -> nodeStates.get(depId) == NodeState.COMPLETED);
                
            case NOT:
                // 所有依赖都未完成
                return dependencies.stream()
                    .noneMatch(depId -> nodeStates.get(depId) == NodeState.COMPLETED);
                
            default:
                log.warn("未知的逻辑表达式: {}", expression);
                return false;
        }
    }
    
    /**
     * 将节点标记为运行中
     * @param nodeId 节点ID
     */
    public void markRunning(String nodeId) {
        nodeStates.put(nodeId, NodeState.RUNNING);
        log.info("节点 {} 状态: 运行中", nodeId);
    }
    
    /**
     * 将节点标记为已完成
     * @param nodeId 节点ID
     */
    public void markCompleted(String nodeId) {
        nodeStates.put(nodeId, NodeState.COMPLETED);
        log.info("节点 {} 状态: 已完成", nodeId);
    }
    
    /**
     * 将节点标记为失败
     * @param nodeId 节点ID
     */
    public void markFailed(String nodeId) {
        nodeStates.put(nodeId, NodeState.FAILED);
        log.error("节点 {} 状态: 失败", nodeId);
    }
    
    /**
     * 检查所有节点是否都处于终止状态（已完成或失败）
     * @return 工作流是否已结束
     */
    public boolean isWorkflowComplete() {
        return nodeStates.values().stream()
            .allMatch(state -> state == NodeState.COMPLETED || state == NodeState.FAILED);
    }
    
    /**
     * 根据ID获取节点定义
     * @param nodeId 节点ID
     * @return 节点定义
     */
    public NodeDefinition getNodeDefinition(String nodeId) {
        return nodeMap.get(nodeId);
    }
    
    /**
     * 获取节点的当前状态
     * @param nodeId 节点ID
     * @return 节点状态
     */
    public NodeState getNodeState(String nodeId) {
        return nodeStates.get(nodeId);
    }
}

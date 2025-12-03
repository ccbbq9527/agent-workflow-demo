package com.interview.workflow.model;

/**
 * 工作流节点的执行状态
 */
public enum NodeState {
    /**
     * 等待依赖完成
     */
    PENDING,
    
    /**
     * 正在执行中
     */
    RUNNING,
    
    /**
     * 执行成功完成
     */
    COMPLETED,
    
    /**
     * 执行失败
     */
    FAILED
}

package com.interview.workflow.model;

/**
 * 节点依赖关系的逻辑表达式类型
 */
public enum LogicExpression {
    /**
     * 所有依赖必须完成
     */
    AND,
    
    /**
     * 至少一个依赖完成即可
     */
    OR,
    
    /**
     * 依赖未完成时才执行
     */
    NOT
}

package com.interview.workflow.agent;

import java.util.HashMap;
import java.util.Map;

/**
 * 所有Agent的抽象基类
 * 每个Agent实现：输入 -> 处理（使用LLM/工具） -> 输出
 * Agent是独立的，不关心依赖关系，只关心输入数据
 */
public abstract class Agent {
    protected String nodeId;
    
    /**
     * 此Agent实例的配置参数
     * 允许在不修改代码的情况下自定义行为
     */
    protected Map<String, Object> parameters = new HashMap<>();
    
    /**
     * 执行此Agent
     * 
     * @param inputs 输入数据映射（key: 来源标识, value: 数据）
     * @return 此Agent的输出
     */
    public abstract Object execute(Map<String, Object> inputs);
    
    /**
     * 获取此Agent的节点ID
     */
    public String getNodeId() {
        return nodeId;
    }
    
    /**
     * 设置此Agent的节点ID
     */
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }
    
    /**
     * 设置此Agent的参数
     */
    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters != null ? parameters : new HashMap<>();
    }
    
    /**
     * 获取参数值，如果不存在则使用默认值
     */
    protected <T> T getParameter(String key, T defaultValue) {
        @SuppressWarnings("unchecked")
        T value = (T) parameters.get(key);
        return value != null ? value : defaultValue;
    }
}

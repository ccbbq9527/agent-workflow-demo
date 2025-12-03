package com.interview.workflow.model;

import lombok.Data;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 工作流节点的定义
 */
@Data
public class NodeDefinition {
    /**
     * 此节点的唯一标识符
     */
    private String nodeId;
    
    /**
     * Agent类名（简单名称，例如 "WeatherAgent"）
     */
    private String agentClass;
    
    /**
     * 此节点依赖的节点ID列表
     */
    private List<String> dependencies = new ArrayList<>();
    
    /**
     * 用于评估依赖关系的逻辑表达式
     */
    private LogicExpression logicExpression = LogicExpression.AND;
    
    /**
     * 此节点执行的超时时间（秒）
     * 默认: 300秒（5分钟）
     */
    private Long timeoutSeconds = 300L;
    
    /**
     * 传递给Agent的参数
     * 允许在不修改代码的情况下配置Agent行为
     */
    private Map<String, Object> parameters = new HashMap<>();
}

package com.interview.workflow.engine;

import lombok.Data;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 用于在工作流中的Agent之间共享数据的上下文
 */
@Data
public class WorkflowContext {
    /**
     * 存储每个Agent的输出，键为节点ID
     */
    private final Map<String, Object> agentOutputs = new ConcurrentHashMap<>();
    
    /**
     * 获取特定Agent的输出
     * @param nodeId Agent的节点ID
     * @return Agent的输出，如果未找到则返回null
     */
    public Object getOutput(String nodeId) {
        return agentOutputs.get(nodeId);
    }
    
    /**
     * 存储Agent的输出
     * @param nodeId Agent的节点ID
     * @param output Agent的输出
     */
    public void setOutput(String nodeId, Object output) {
        agentOutputs.put(nodeId, output);
    }
    
    /**
     * 检查某个Agent是否已产生输出
     * @param nodeId 要检查的节点ID
     * @return 如果输出存在则返回true
     */
    public boolean hasOutput(String nodeId) {
        return agentOutputs.containsKey(nodeId);
    }
    
    /**
     * 获取所有输出的格式化字符串，用于上下文传递
     * @return 格式化的上下文字符串
     */
    public String getFormattedContext() {
        StringBuilder sb = new StringBuilder();
        agentOutputs.forEach((nodeId, output) -> {
            sb.append(String.format("[%s]: %s\n", nodeId, output));
        });
        return sb.toString();
    }
}

package com.interview.workflow.model;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

/**
 * 完整工作流的定义
 */
@Data
public class WorkflowDefinition {
    /**
     * 此工作流的唯一标识符
     */
    private String workflowId;
    
    /**
     * 此工作流的功能描述
     */
    private String description;
    
    /**
     * 此工作流中的节点列表
     */
    private List<NodeDefinition> nodes = new ArrayList<>();
}

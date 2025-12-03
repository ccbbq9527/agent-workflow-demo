package com.interview.workflow.agent;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Agent1: 天气查询Agent
 * 模拟基于工具的Agent，查询天气信息
 * 支持通过参数配置城市名称
 */
@Slf4j
public class WeatherAgent extends Agent {
    
    private static final String DEFAULT_CITY = "Beijing";
    
    @Override
    public Object execute(Map<String, Object> inputs) {
        log.info("[{}] 开始查询天气...", nodeId);
        
        // 输入：从参数获取城市（默认：北京）
        String city = getParameter("city", DEFAULT_CITY);
        log.info("[{}] 查询城市天气: {}", nodeId, city);
        
        // 处理：模拟工具调用获取天气数据
        Map<String, Object> weatherData = queryWeatherTool(city);
        
        // 输出：返回天气信息
        String output = String.format(
            "%s天气: %s，温度: %d°C，湿度: %d%%",
            weatherData.get("city"),
            weatherData.get("condition"),
            weatherData.get("temperature"),
            weatherData.get("humidity")
        );
        
        log.info("[{}] 天气查询结果: {}", nodeId, output);
        return output;
    }
    
    /**
     * 模拟天气API工具
     */
    private Map<String, Object> queryWeatherTool(String city) {
        // 模拟API调用延迟
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // 返回模拟天气数据
        Map<String, Object> weatherData = new HashMap<>();
        weatherData.put("city", city);
        weatherData.put("condition", "晴天");
        weatherData.put("temperature", 22);
        weatherData.put("humidity", 45);
        
        return weatherData;
    }
}

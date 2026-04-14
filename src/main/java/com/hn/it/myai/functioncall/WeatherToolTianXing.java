package com.hn.it.myai.functioncall;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class WeatherToolTianXing {
    @Autowired
    private RestTemplate restTemplate;

    @Value("${tianxing.api-key}")
    private String apiKey;

    @Tool(description = "查询城市未来7天的天气预报,参数city是城市名称,返回值是json字符串，请自行分析结果内容")
    public String getWeatherBy7Day(String city){
        System.out.println("大模型要求调用getWeather，SpringBoot正在调用"+city);
        
        // 调用天行数据天气预报 API（type=7 表示7天预报）
        String url = "https://apis.tianapi.com/tianqi/index?type=7&key=" + apiKey + "&city=" + city;
        String r = restTemplate.getForObject(url, String.class);
        
        return r;
    }
}

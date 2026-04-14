package com.hn.it.myai.functioncall;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class WeatherTool {

    @Tool(description = "查询城市的天气预报,第一个参数dateStr是日期字符串，格式要求yyyy-MM-dd,第二个参数city是城市")
    public String getWeather(String dateStr,String city){
        System.out.println("大模型要求调用getWeather，SpringBoot正在调用"+dateStr+city);
        return city+"在"+dateStr+"的天气是多云转阳光，阵风2级";
    }
}
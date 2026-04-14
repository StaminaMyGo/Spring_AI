package com.hn.it.myai.functioncall;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class DateTimeTool {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Tool(description = "可以查询当前的时间")
    public String getNow(){
        LocalDateTime now = LocalDateTime.now();
        String timeStr = FORMATTER.format(now);
        System.out.println("大模型想调用我,我告诉他当前时间是" + timeStr);
        return "当前的时间是:" + timeStr;
    }
}
package com.hn.it.myai.web;

import com.hn.it.myai.functioncall.DateTimeTool;
import com.hn.it.myai.functioncall.WeatherTool;
import com.hn.it.myai.functioncall.WeatherToolTianXing;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class OllamaController {
//    private final ChatClient chatClient;
//    // 自动注入 Ollama 的 ChatClient
//    public OllamaController(ChatClient.Builder chatClientBuilder) {
//        this.chatClient = chatClientBuilder.build();
//    }
//    private final ChatClient ollamaClient;
//    private final ChatClient openaiClient;
//
//    public OllamaController(OllamaChatModel ollamaChatModel, OpenAiChatModel openAiChatModel) {
//        this.ollamaClient=ChatClient.create(ollamaChatModel);
//        this.openaiClient=ChatClient.create(openAiChatModel);
//    }

    @Autowired
    @Qualifier("ollamaClient")
    private ChatClient ollamaClient;
    @Autowired
    @Qualifier("openaiClient")
    private ChatClient openaiClient;
    @Autowired
    private DateTimeTool dateTimeTool;
    @Autowired
    private WeatherTool weatherTool;
    @Autowired
    private WeatherToolTianXing weatherToolTianXing;

    @GetMapping("/api/v1/ollama/chat")
    public String chat(String prompt){
        System.out.println("调用ollama");
        return ollamaClient.prompt()
                .system("你是一个学习小助手")
                .user(prompt)
                .call()
                .content();
    }
    @GetMapping("/api/v1/qwen/chat")
    public String chat2(String prompt){
        System.out.println("调用阿里云通义千问 API");
        
        // 获取完整的响应对象，包含用量信息
        ChatResponse response = openaiClient.prompt()
                .system("你是一只小狗，特别会安慰主人")
                .user(prompt)
                .tools(dateTimeTool, weatherTool)  // 添加工具支持
                .call()
                .chatResponse();
        
        // 打印 token 使用情况
        if (response.getMetadata() != null && response.getMetadata().getUsage() != null) {
            var usage = response.getMetadata().getUsage();
            System.out.println("========== Token 用量统计 ==========");
            System.out.println("输入 Token: " + usage.getPromptTokens());
            System.out.println("输出 Token: " + usage.getCompletionTokens());
            System.out.println("总 Token: " + usage.getTotalTokens());
            System.out.println("====================================");
        }
        
        return response.getResult().getOutput().getText();
    }

    /**
     * 直接测试 WeatherToolTianXing（不经过 AI）
     * 示例: http://localhost:1213/api/v1/weather/test?city=北京
     */
    @GetMapping("/api/v1/weather/test")
    public String testWeatherTool(String city) {
        System.out.println("直接调用天气工具，查询城市: " + city);
        try {
            String result = weatherToolTianXing.getWeatherBy7Day(city);
            System.out.println("天气数据获取成功");
            return result;
        } catch (Exception e) {
            System.err.println("天气数据获取失败: " + e.getMessage());
            return "{\"error\": \"获取天气失败: " + e.getMessage() + "\"}";
        }
    }

    /**
     * 通过 AI 模型调用 WeatherToolTianXing（让 AI 分析天气数据）
     * 示例: http://localhost:1213/api/v1/weather/ai?city=北京
     */
    @GetMapping("/api/v1/weather/ai")
    public String chatWithWeatherTool(String city) {
        System.out.println("通过 AI 调用天气工具，查询城市: " + city);
        
        ChatResponse response = openaiClient.prompt()
                .system("你是一个天气预报助手，请分析天气数据并用友好的方式告诉用户")
                .user("请帮我查询" + city + "的天气情况")
                .tools(weatherToolTianXing)  // 注册天气工具
                .call()
                .chatResponse();
        
        // 打印 token 使用情况
        if (response.getMetadata() != null && response.getMetadata().getUsage() != null) {
            var usage = response.getMetadata().getUsage();
            System.out.println("========== Token 用量统计 ==========");
            System.out.println("输入 Token: " + usage.getPromptTokens());
            System.out.println("输出 Token: " + usage.getCompletionTokens());
            System.out.println("总 Token: " + usage.getTotalTokens());
            System.out.println("====================================");
        }
        
        return response.getResult().getOutput().getText();
    }

}

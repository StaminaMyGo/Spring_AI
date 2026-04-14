package com.hn.it.myai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class MyConfig {
    @Autowired
    private OllamaChatModel ollamaChatModel;
    @Autowired
    private OpenAiChatModel openAiChatModel;
    @Bean("openaiClient")
    public ChatClient openChatClient(){
        return ChatClient.create(openAiChatModel);
    }
    @Bean("ollamaClient")
    public ChatClient ollamaClient(){
        return ChatClient.create(ollamaChatModel);
    }

    /**
     * 配置 RestTemplate Bean，用于 HTTP 请求
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}

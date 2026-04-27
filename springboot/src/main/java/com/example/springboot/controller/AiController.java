package com.example.springboot.controller;

import com.example.springboot.common.Result;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * AI 助手控制器 (Spring AI 实现)
 */
@RestController
@RequestMapping("/ai")
public class AiController {

    private final ChatClient chatClient;

    public AiController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    /**
     * 处理前端发来的 POST 请求，接口路径为 /ai/generate
     */
    @PostMapping("/generate")
    public Result generateDescription(@RequestBody Map<String, String> params) {
        String name = params.get("name");
        String keywords = params.get("keywords");

        String prompt = "You are a professional E-commerce copywriter. Please generate description for:\n" +
                "Name: " + name + "\n" +
                "Keywords: " + keywords + "\n" +
                "Requirements: Around 200-300 words with emojis.";

        try {
            // 使用 Spring AI 的同步 API 调用大模型
            String content = chatClient.prompt()
                    .system("You are a helpful assistant. Directly output the result.")
                    .user(prompt)
                    .call()
                    .content();

            return Result.success(content);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("500", "API Error: " + e.getMessage());
        }
    }
}
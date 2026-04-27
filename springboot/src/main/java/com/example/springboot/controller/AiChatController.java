package com.example.springboot.controller;

import cn.hutool.core.util.StrUtil;
import com.example.springboot.common.Result;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;
import jakarta.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/ai/chat")
public class AiChatController {

    private final ChatClient chatClient;

    public AiChatController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("你是一个友好的电商平台智能客服助手。你可以帮助用户查询商品信息、解答购物疑问、提供退换货规则等。你的回答应该简明扼要，态度热情。")
                // .defaultAdvisors(new MessageChatMemoryAdvisor(new InMemoryChatMemory())) // 如果需要上下文记忆（可根据用户需要开启，不过SSE保持连接时前端也可以带上历史记录）
                .build();
    }

    /**
     * 智能客服入口 (支持流式返回前端 SSE 效果)
     * 【最终极、零依赖解决乱码方案】完全弃用自动序列化！
     * 手动获取原生的 HttpServletResponse ，强制设定 UTF-8。
     * 直接遍历流的数据块并原样使用 PrintWriter 输出，绕过 Spring 各种消息转换器的私自转码。
     * 
     * @param message 用户的提问
     * @param response 原生响应体
     */
    @GetMapping(value = "/stream")
    public void chatStream(@RequestParam String message, HttpServletResponse response) {
        // 强制设置返回头，不依赖任何 Spring 的 Content-Type 推断
        response.setContentType("text/event-stream;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-cache");
        response.setHeader("Connection", "keep-alive");

        try {
            PrintWriter writer = response.getWriter();
            if (StrUtil.isBlank(message)) {
                writer.write("data: 请输入您的需求哦~\n\n");
                writer.flush();
                return;
            }

            // 通过 toIterable() 将反应式流变为同步阻塞遍历（避免 Servlet 提早关闭响应）
            Iterable<String> contents = chatClient.prompt()
                    .user(message)
                    .functions("searchGoods", "getStoreNotices", "getTopSalesGoods")
                    .stream()
                    .content()
                    .toIterable();

            for (String content : contents) {
                if (content == null) continue;
                // 转义大模型返回的文本中的换行符，防止破坏 SSE 自身的双换行格式
                String safeContent = content.replace("\n", "\\n");
                // 必须遵循 Server-Sent Events 的标准格式 "data: xxxx\n\n"
                writer.write("data: " + safeContent + "\n\n");
                writer.flush(); // 立刻将字符推送到缓冲，实现流式输出(打字机效果)
            }
            
            // 结束标识
            writer.write("data: [DONE]\n\n");
            writer.flush();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 普通聊天接口 (非流式)
     */
    @GetMapping(produces = "application/json;charset=UTF-8")
    public Result chat(@RequestParam String message, HttpServletResponse response) {
        response.setCharacterEncoding("UTF-8");
        if (StrUtil.isBlank(message)) {
            return Result.error("内容不能为空");
        }
        
        String chatResponse = chatClient.prompt()
                .user(message)
                .functions("searchGoods", "getStoreNotices", "getTopSalesGoods")
                .call()
                .content();
        
        return Result.success(chatResponse);
    }
}

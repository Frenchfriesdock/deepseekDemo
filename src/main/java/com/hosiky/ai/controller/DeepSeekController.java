package com.hosiky.ai.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class DeepSeekController {

    private final OpenAiChatModel chatModel;

    private final ChatClient chatClient;

    // 单轮对话：GET http://localhost:8080/ai/chat?msg=你好
    @GetMapping("/chat")
    public String chat(@RequestParam String msg) {
        return chatModel.call(msg);
    }

    /**
     * 都是单轮对话
     * @param msg
     * @return
     */
    @GetMapping("/chat1")
    public String chat1(@RequestParam String msg) {
        return chatClient.prompt()
                .user(msg)
                .call()
                .content();
    }
}
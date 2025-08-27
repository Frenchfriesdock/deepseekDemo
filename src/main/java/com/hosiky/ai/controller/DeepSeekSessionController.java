package com.hosiky.ai.controller;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class DeepSeekSessionController {

    private final OpenAiChatModel chatModel;
    private final List<Message> history = new ArrayList<>();

    @PostConstruct
    public void init() {
        history.add(new SystemMessage("你是 DeepSeek AI，一个乐于助人的助手。"));
    }


    // GET http://localhost:8080/ai/session?msg=你好
    @GetMapping("/session")
    public String session(@RequestParam String msg) {
        history.add(new UserMessage(msg));
        ChatResponse resp = chatModel.call(new Prompt(history));
        history.add(resp.getResult().getOutput());
        return resp.getResult().getOutput().getText();
    }
}
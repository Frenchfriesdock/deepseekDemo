package com.hosiky.ai.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

/**
 * 优化后的 GameController：
 * 只负责参数校验 + 把请求转交 GameEngine
 */
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class GameController {

    private final GameEngine gameEngine;   // 把游戏逻辑全部迁出

    /**
     *
     * @param req
     * @return
     */
    @PostMapping(value = "/game", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> play(@RequestBody GameRequest req) {
        return gameEngine.play(req.prompt(), req.chatId());
    }

    public record GameRequest(String prompt, String chatId) {}
}
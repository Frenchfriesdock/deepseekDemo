package com.hosiky.ai.controller;

import com.hosiky.ai.constant.SystemConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class GameEngine {

    private final ChatClient chatClient;

    // chatId -> 当前原谅值
    private final Map<String, Integer> scoreMap = new ConcurrentHashMap<>();

    public Flux<String> play(String prompt, String chatId) {
        String cid = (chatId == null || chatId.isBlank())
                ? UUID.randomUUID().toString()
                : chatId;

        int oldScore = scoreMap.getOrDefault(cid, 20);

        // 如果已经失败/通关，仅提示，可继续对话
        if (oldScore <= 0 || oldScore >= 100) {
            String tip = oldScore <= 0
                    ? "游戏已失败，但你仍可继续对话或更换 chatId 重新开始。"
                    : "游戏已通关！仍可以继续聊天或更换 chatId 重新开始。";
            return Flux.just(wrapSse(tip));
        }

        // 直接一次性调用，拿到完整回复
        String full = chatClient.prompt()
                .system(SystemConstants.GAME_SYSTEM_PROMPT)
                .user("当前原谅值：" + oldScore + "\n用户回复：" + prompt)
                .call()
                .content();

        // 解析并更新分数
        String result = parseAndUpdate(full, cid);

        return Flux.just(wrapSse(result));
    }

    /* ---------- 内部工具 ---------- */

    private String parseAndUpdate(String raw, String cid) {
        int delta = 0;
        int start = raw.indexOf("得分：");
        if (start >= 0) {
            int end = raw.indexOf('\n', start);
            if (end < 0) end = raw.length();
            try {
                delta = Integer.parseInt(raw.substring(start + 3, end).trim());
            } catch (NumberFormatException ignored) {}
        }

        int newScore = scoreMap.merge(cid, delta, Integer::sum);

        // 只在真正结束才追加提示，但会话本身不销毁
        if (newScore <= 0) {
            raw += "\n游戏结束，你的女朋友已经甩了你！";
            scoreMap.put(cid, 0);
        } else if (newScore >= 100) {
            raw += "\n恭喜你通关了，你的女朋友已经原谅你了！";
            scoreMap.put(cid, 100);
        }
        return raw;
    }

    private String wrapSse(String payload) {
        return "data: " + payload.replace("\n", "\ndata: ") + "\n\n";
    }

    /* 可选：提供手动重置接口 */
    public void reset(String chatId) {
        scoreMap.remove(chatId);
    }
}
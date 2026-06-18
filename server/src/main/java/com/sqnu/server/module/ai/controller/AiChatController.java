package com.sqnu.server.module.ai.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.ai.entity.AiConversation;
import com.sqnu.server.module.ai.service.AiChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AI对话控制器
 */
@Tag(name = "AI对话", description = "AI农业知识问答接口（模拟DeepSeek API）")
@RestController
@RequestMapping("/api/v1/ai/chat")
@RequiredArgsConstructor
public class AiChatController {

    private final AiChatService aiChatService;

    /**
     * AI对话接口
     * 请求体格式：{"question": "如何科学施肥？", "sessionId": "可选的会话ID"}
     */
    @Operation(summary = "AI对话")
    @PostMapping
    public Result<AiConversation> chat(@RequestBody Map<String, String> body) {
        String question = body.get("question");
        if (question == null || question.isBlank()) {
            return Result.error("请输入您的问题");
        }
        String sessionId = body.get("sessionId");
        // 从请求上下文中获取用户ID（简化处理，使用默认值1）
        Long userId = 1L;
        return Result.data(aiChatService.chat(userId, question, sessionId));
    }

    /**
     * 查询对话历史（分页）
     */
    @Operation(summary = "查询对话历史")
    @GetMapping("/history")
    public Result<Page<AiConversation>> history(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        // 简化：使用默认用户ID 1
        return Result.data(aiChatService.history(1L, page, size));
    }

    /**
     * 查询指定会话的对话历史
     */
    @Operation(summary = "查询指定会话的对话历史")
    @GetMapping("/session/{sessionId}")
    public Result<List<AiConversation>> sessionHistory(@PathVariable String sessionId) {
        return Result.data(aiChatService.sessionHistory(sessionId));
    }
}

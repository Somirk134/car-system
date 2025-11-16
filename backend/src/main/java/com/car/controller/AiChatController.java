package com.car.controller;

import com.car.common.Result;
import com.car.dto.ChatMessageDTO;
import com.car.service.DeepSeekService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * AI聊天控制器
 */
@Slf4j
@Tag(name = "AI客服")
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiChatController {

    private final DeepSeekService deepSeekService;

    @Operation(summary = "发送消息")
    @PostMapping("/chat")
    public Result<String> chat(@RequestBody ChatMessageDTO chatMessageDTO) {
        log.info("收到AI聊天请求，消息: {}", chatMessageDTO.getMessage());
        String response = deepSeekService.chat(chatMessageDTO.getMessage());
        log.info("返回AI响应: {}", response);
        // 使用success(String message, T data)方法，确保AI回复放在data字段中
        return Result.success("操作成功", response);
    }
}

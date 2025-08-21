package com.yu10.aiagentfromzero.controller;


import com.yu10.aiagentfromzero.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 聊天控制器
 *
 * 提供REST API接口，处理HTTP请求
 * 遵循RESTful设计原则
 */
@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*") // 允许跨域访问
public class ChatController {

    private final ChatService chatService;

    /**
     * 构造函数，注入聊天服务
     *
     * @param chatService 聊天服务实例
     */
    @Autowired
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * 发送聊天消息
     *
     * @param request 包含用户消息的请求体
     * @return 包含AI回复的响应
     */
    @PostMapping("/send")
    public ResponseEntity<Map<String, Object>> sendMessage(@RequestBody ChatRequest request) {
        try {
            // 验证请求参数
            if (request.getMessage() == null || request.getMessage().trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(createErrorResponse("消息不能为空"));
            }
            String conversationId = (request.getConversationId() == null || request.getConversationId().trim().isEmpty())
                    ? UUID.randomUUID().toString()
                    : request.getConversationId().trim();

            // 调用聊天服务获取AI回复
            String aiResponse = chatService.chat(request.getMessage().trim());

            // 构建成功响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", request.getMessage());
            response.put("response", aiResponse);
            response.put("timestamp", System.currentTimeMillis());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            // 异常处理
            return ResponseEntity.internalServerError()
                    .body(createErrorResponse("服务器内部错误：" + e.getMessage()));
        }
    }

    /**
     * 健康检查接口
     *
     * @return 服务状态信息
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "Simple AI Chat");
        health.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok(health);
    }

    /**
     * 创建错误响应
     *
     * @param errorMessage 错误信息
     * @return 错误响应Map
     */
    private Map<String, Object> createErrorResponse(String errorMessage) {
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("error", errorMessage);
        error.put("timestamp", System.currentTimeMillis());

        return error;
    }

    /**
     * 聊天请求的内部类
     */
    public static class ChatRequest {
        private String message;
        private String conversationId;

        // Getter和Setter
        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
        public String getConversationId() {
            return conversationId;
        }

        public void setConversationId(String conversationId) {
            this.conversationId = conversationId;
        }
    }
}
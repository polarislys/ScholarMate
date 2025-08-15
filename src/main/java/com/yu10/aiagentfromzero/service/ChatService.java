package com.yu10.aiagentfromzero.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 聊天服务类
 *
 * 负责处理与AI模型的对话逻辑
 * 使用Spring AI的ChatClient进行模型调用
 */
@Service
public class ChatService {

    private final ChatClient chatClient;

    // 系统提示词模板，用于设定AI的行为
    private static final String SYSTEM_PROMPT = """
        你是一个友好的AI助手，请用简洁明了的语言回答用户的问题。
        如果问题不清楚，请礼貌地请求澄清。
        请用中文回答。
        """;

    /**
     * 构造函数，注入ChatClient
     *
     * @param chatModel Spring AI自动配置的聊天模型
     */
    @Autowired
    public ChatService(ChatModel chatModel) {
        // 使用ChatClient.builder创建聊天客户端
        this.chatClient = ChatClient.builder(chatModel)
                .build();
    }

    /**
     * 发送消息并获取AI回复
     *
     * @param userMessage 用户输入的消息
     * @return AI的回复内容
     */
    public String chat(String userMessage) {
        try {
            SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(SYSTEM_PROMPT);
            // 创建包含系统提示词和用户消息的提示
            Prompt prompt = new Prompt(
                    systemPromptTemplate.createMessage(), // 创建系统消息
                    new UserMessage(userMessage)
            );

            // 调用AI模型获取回复
            String response = chatClient.prompt(prompt).call().content();

            return response;

        } catch (Exception e) {
            // 异常处理，返回友好的错误信息
            return "抱歉，我遇到了一些问题：" + e.getMessage();
        }
    }

    /**
     * 流式聊天（可选功能）
     *
     * @param userMessage 用户输入的消息
     * @return 流式回复内容
     */
    public String chatStream(String userMessage) {
        try {
            SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(SYSTEM_PROMPT);
            // 创建包含系统提示词和用户消息的提示
            Prompt prompt = new Prompt(
                    systemPromptTemplate.createMessage(), // 创建系统消息
                    new UserMessage(userMessage)
            );
            // 使用流式调用获取回复
            return chatClient.prompt(prompt).call().content();

        } catch (Exception e) {
            return "抱歉，流式聊天遇到问题：" + e.getMessage();
        }
    }
}
package com.yu10.aiagentfromzero.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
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
    private static final String GLOBAL_CONVERSATION_ID = "GLOBAL";
    private final ChatClient chatClient;

    // 系统提示词模板，用于设定AI的行为
    private static final String SYSTEM_PROMPT = """
        你是一个友好的AI助手，请用简洁明了的语言回答用户的问题。
        如果问题不清楚，请礼貌地请求澄清。
        请用中文回答。
        """;
    private final MessageWindowChatMemory chatMemory;

    /**
     * 构造函数，注入ChatClient
     *
     * @param chatModel Spring AI自动配置的聊天模型
     */
    @Autowired
    public ChatService(ChatModel chatModel) {
        // 使用窗口内存作为内置记忆实现（仅进程内存）
        this.chatMemory = MessageWindowChatMemory.builder()
                .maxMessages(20) // 可自行调整窗口大小
                .build();

        this.chatClient = ChatClient.builder(chatModel)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(this.chatMemory).build())
                .build();
    }
    public String chat(String userMessage) {
        return chat(GLOBAL_CONVERSATION_ID, userMessage);
    }
    public String chat(String conversationId, String userMessage) {
        try {
            SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(SYSTEM_PROMPT);

            // 使用链式API以便注入 advisors 参数
            String response = chatClient
                    .prompt()
                    .messages(
                            systemPromptTemplate.createMessage(),
                            new UserMessage(userMessage)
                    )
                    .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                    .call()
                    .content();

            return response;
        } catch (Exception e) {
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
package com.liyong.ai.agent;

import lombok.Data;
import lombok.Getter;
import opennlp.tools.util.StringUtil;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;

import java.util.ArrayList;
import java.util.List;

@Data
public abstract class BaseAgent {
    /**
     * 代理执行状态的枚举类
     */
    public enum AgentState {

        /**
         * 空闲状态
         */
        IDLE,

        /**
         * 运行中状态
         */
        RUNNING,

        /**
         * 已完成状态
         */
        FINISHED,

        /**
         * 错误状态
         */
        ERROR
    }
    // 核心属性
    private String name;

    // 提示词
    private String systemPrompt;
    private String nextStepPrompt;

    // 代理状态
    private AgentState state = AgentState.IDLE;

    // 执行步骤控制
    private int currentStep = 0;
    private int maxSteps = 10;

    // LLM 大模型
    private ChatClient chatClient;

    // Memory 记忆（需要自主维护会话上下文）
    private List<Message> messageList = new ArrayList<>();


    @Getter
    private List<Message> messages= new ArrayList<>();

    public void addMessage(Message message){
        messages.add(message);
    }

    public void setSystemPrompt(String systemPrompt) {
        messages.removeFirst();
        messages.addFirst(new SystemMessage(systemPrompt));
        this.systemPrompt = systemPrompt;
    }

    protected String run(String userPrompt){
        if(StringUtil.isEmpty(userPrompt)){
            throw new IllegalArgumentException("user prompt can't be empty");
        }
        messages.add(new UserMessage(userPrompt));
        String result = step();
        messages.add(new AssistantMessage(result));
        return "";
    }

    public abstract String step();
}

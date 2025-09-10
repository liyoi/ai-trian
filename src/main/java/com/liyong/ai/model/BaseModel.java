package com.liyong.ai.model;

import lombok.AllArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import reactor.core.publisher.Flux;


public interface BaseModel {
    @AllArgsConstructor
    class ModelInfo{
        boolean tool;
        boolean jsonOutput;
        boolean vision;

    }
    ChatModel chatModel = null;
    public ChatModel getChatModel();
    public ModelInfo getModelInfo();

    public String chat(String message,String chatId);

    public Flux<String> chatByStream(String message, String chatId);
}

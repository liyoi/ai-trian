package com.liyong.ai.service;

import com.liyong.ai.entity.User;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.image.Image;
import reactor.core.publisher.Flux;

import java.util.List;

public interface AIService {

    String chat(String chatId, String message, User loginUser);

    String chat(String chatId, String message, User loginUser, Image image);

    public Flux<String> chatByStream(String chatId, String message);

    public void stopChatStream(String chatId);

//    boolean initMemoryByChatId(String chatId, List<Message> messageList);

    public String doChatWithRag(String message, String chatId);

    public String doChatWithMcp(String message, String chatId);

    public String finetune();

    public boolean initMemoryByChatId(String chatId,List<Message> messageList);

}

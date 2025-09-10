package com.liyong.ai.message;

import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;

import java.util.Map;

public class TextMessage implements Message {
    public String text="";
    protected final MessageType messageType=MessageType.USER;

    @Override
    public MessageType getMessageType() {
        return null;
    }

    @Override
    public String getText() {
        return this.text;
    }

    @Override
    public Map<String, Object> getMetadata() {
        return Map.of();
    }
}

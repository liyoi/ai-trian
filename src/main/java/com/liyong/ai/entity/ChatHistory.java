package com.liyong.ai.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.mybatisflex.core.keygen.KeyGenerators;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.content.Media;
import org.springframework.ai.image.Image;
import org.springframework.ai.image.ImageMessage;
import org.springframework.util.MimeType;
import org.springframework.util.MimeTypeUtils;

import java.io.Serial;
import java.io.Serializable;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("chat_history")
public class ChatHistory implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Id(keyType = KeyType.Generator, value = KeyGenerators.snowFlakeId)
    private Long id;

    /**
     * 消息
     */
    private String message;

    /**
     * 序号
     * 标记该消息在对话中的位置
     */
    private int messageNumber;

    /**
     * user/ai
     */
    @Column("messageType")
    private String messageType;

    /**
     * 应用id
     */
    @Column("chatId")
    private Long chatId;

    /**
     * 创建用户id
     */
    @Column("userId")
    private Long userId;

    /**
     * 创建时间
     */
    @Column("createTime")
    private LocalDateTime createTime;

    /**
     * 是否删除
     */
    @Column(value = "isDelete", isLogicDelete = true)
    private Integer isDelete;

    public Message transform_message(String chatId){
        if(Objects.equals(messageType, MessageType.USER.getValue())){
            return new UserMessage(message);
        }else if(Objects.equals(messageType, MessageType.ASSISTANT.getValue())){
            return new AssistantMessage(message);
        }else if(Objects.equals(messageType, MessageType.TOOL.getValue())){
            return new AssistantMessage(message);
        }
        else if(Objects.equals(messageType, "image")){
            return UserMessage.builder().media(new Media(MimeTypeUtils.ALL, URI.create(this.message))).build();
        }
        System.out.println("[message] messageType:"+messageType+"is not valid.已经忽略此消息。"+ this);
        return null;
    }

    public static List<Message> transform_messages(List<ChatHistory> chatHistories){
        List<Message> messages = new ArrayList<>();
        for(ChatHistory chatHistory : chatHistories){
            Message message1 = chatHistory.transform_message(null);
            if(message1 == null){
                continue;
            }
            messages.add(message1);
        }
        return messages;
    }

}
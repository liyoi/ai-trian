package com.liyong.ai.service;

import com.liyong.ai.entity.ChatHistory;
import com.liyong.ai.entity.User;
import com.liyong.ai.entity.dto.chathistory.ChatHistoryQueryRequest;
import com.liyong.ai.mapper.ChatHistoryMapper;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.messages.Message;

import java.time.LocalDateTime;
import java.util.List;

public class ChatHistoryServiceImpl extends ServiceImpl<ChatHistoryMapper, ChatHistory> implements ChatHistoryService {

    @Override
    public boolean addChatMessage(Long appId, String message, String messageType, Long userId) {
        return false;
    }

    @Override
    public boolean deleteByAppId(Long appId) {
        return false;
    }

    @Override
    public Page<ChatHistory> listAppChatHistoryByPage(Long appId, int pageSize, LocalDateTime lastCreateTime, User loginUser) {
        return null;
    }

    @Override
    public int loadChatHistoryToMemory(Long appId, MessageWindowChatMemory chatMemory, int maxCount) {
        return 0;
    }

    @Override
    public QueryWrapper getQueryWrapper(ChatHistoryQueryRequest chatHistoryQueryRequest) {
        return null;
    }

    public List<Message> listAllMessages(String chatId) {
        List<ChatHistory> chatHistories = this.mapper.selectListByQuery(new QueryWrapper().eq("chatId", chatId));
        List<Message> messages = ChatHistory.transform_messages(chatHistories);
        return messages;
    }

}

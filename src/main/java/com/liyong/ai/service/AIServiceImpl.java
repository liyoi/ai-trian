package com.liyong.ai.service;

import com.liyong.ai.adviser.MyAdvisor;
import com.liyong.ai.entity.User;
import com.liyong.ai.fintune.RemoteServer;
import com.liyong.ai.model.DeepseekR1Model;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.image.Image;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class AIServiceImpl implements AIService {

    public MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder()
            .chatMemoryRepository(new InMemoryChatMemoryRepository())
            .maxMessages(20)
            .build();

    public HashMap<Long,List<Message>> history_ = new HashMap<>();



    public DeepseekR1Model deepseekR1Model = new DeepseekR1Model();


    private ChatClient chatClient;

    private final Map<String, Disposable> runningRequests = new ConcurrentHashMap<>();



    @PostConstruct
    public void init(){
        chatClient=ChatClient.builder(deepseekR1Model.getChatModel())
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build()
                        // 自定义日志 Advisor，可按需开启
//                        new MyAdvisor()
                )
                .build();

    }

    private static final String SYSTEM_PROMPT = "请你认真回答用户的问题。";

    /**
     * AI 基础对话（支持多轮对话记忆）
     *
     * @param message 用户消息
     * @param chatId 对话id
     * @return 大模型输出
     */
    @Override
    public String chat(String chatId, String message, User loginUser) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .system(SYSTEM_PROMPT)
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }

    @Override
    public String chat(String chatId, String message, User loginUser, Image image) {
        return null;
    }

    public Flux<String> chatByStream(String chatId, String message) {
        Prompt prompt = new Prompt(message);

        return chatClient.prompt(prompt)
                .system("你是聪明的人工智能，需要回复任何问题，请输出正确无误的回答，如果不明确，请不要回答！")
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .advisors(new MyAdvisor())
                .stream()
                .content();
    }

    public void stopChatStream(String chatId) {
        Disposable disposable = runningRequests.remove(chatId);
        if (disposable != null && !disposable.isDisposed()) {
            disposable.dispose();
            log.info("chat id: {} 已经停止输出",chatId);
        }
    }


    @Resource
    private ToolCallbackProvider imageTools;



    /**
     * 工具调用功能（调用 MCP 服务）
     *
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithMcp(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                // 开启日志，便于观察效果
                .advisors(new MyAdvisor())
                .toolCallbacks(imageTools)
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }


    RemoteServer remoteServer;
    @Override
    public String finetune() {
        if (remoteServer == null) {
            remoteServer = new RemoteServer();
        }

        try {
            remoteServer.connect(remoteServer.host, remoteServer.port, remoteServer.user, remoteServer.password);
            remoteServer.sendCommand("ls");
        }catch (Exception ignored){

        }


        return "";
    }

    @Override
    public boolean initMemoryByChatId(String chatId, List<Message> messageList) {
        this.chatMemory.clear(chatId);
        this.chatMemory.add(chatId, messageList);
        return true;
    }

    @Resource
    private VectorStore pgVectorVectorStore;


    /**
     * 和 RAG 知识库进行对话
     *
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithRag(String message, String chatId) {
        // 查询重写

//        String rewrittenMessage = queryRewriter.doQueryRewrite(message);
        String rewrittenMessage = message;
        ChatResponse chatResponse = chatClient
                .prompt()
                // 使用改写后的查询
                .user(rewrittenMessage)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                // 开启日志，便于观察效果
                .advisors(new MyAdvisor())
                // 应用 RAG 知识库问答
                .advisors(new QuestionAnswerAdvisor(pgVectorVectorStore))
                // 应用 RAG 检索增强服务（基于云知识库服务）
//                .advisors(loveAppRagCloudAdvisor)
                // 应用 RAG 检索增强服务（基于 PgVector 向量存储）
//                .advisors(new QuestionAnswerAdvisor(pgVectorVectorStore))
                // 应用自定义的 RAG 检索增强服务（文档查询器 + 上下文增强器）
//                .advisors(
//                        LoveAppRagCustomAdvisorFactory.createLoveAppRagCustomAdvisor(
//                                loveAppVectorStore, "单身"
//                        )
//                )
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }

    public String doChatForLlava(String message,String image_url,String chatId) {
        return doChatWithRag(message,chatId);
    }
}

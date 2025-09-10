package com.liyong.ai.model;

import io.micrometer.observation.ObservationRegistry;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;


@Component
public class DeepseekR1Model implements BaseModel {

//    @Autowired
//    @Autowired
    DeepseekConfig config=new DeepseekConfig();

    OpenAiChatModel chatModel = null;

    public ChatModel getChatModel() {
        if (chatModel == null) {
            chatModel = OpenAiChatModel.builder()
                    .openAiApi(OpenAiApi.builder()
                            .baseUrl(config.getBaseUrl())
                            .apiKey(config.getApiKey())
                            .build())
                    .defaultOptions(OpenAiChatOptions.builder().model(config.getModel()).build())
                    .build();
        }
        return chatModel;
    }

    @Override
    public ModelInfo getModelInfo() {
        return new ModelInfo(true, true, true);
    }

    @Override
    public String chat(String message, String chatId) {
        return "";
    }

    @Override
    public Flux<String> chatByStream(String message, String chatId) {
        return null;
    }

}

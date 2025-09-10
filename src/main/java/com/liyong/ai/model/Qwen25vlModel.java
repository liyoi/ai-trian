package com.liyong.ai.model;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaOptions;
import reactor.core.publisher.Flux;

public class Qwen25vlModel implements BaseModel{
    OllamaOptions options = OllamaOptions.builder()
            .model("qwen2.5vl")
            .build();
    OllamaOptions embeddingOptions = OllamaOptions.builder()
            .model("nomic-embed-text")
            .build();
    String baseurl="http://127.0.0.1:11434";
    ChatModel chatModel;
    ChatClient chatClient;
    EmbeddingModel embeddingModel;


    public Qwen25vlModel() {
        OllamaApi api = OllamaApi.builder().baseUrl(baseurl).build();
        this.chatModel = OllamaChatModel.builder().ollamaApi(api)
                .defaultOptions(options).build();
        this.chatClient=ChatClient.create(chatModel);
        this.embeddingModel= OllamaEmbeddingModel.builder()
                .ollamaApi(api)
                .defaultOptions(embeddingOptions)
                .build();

    }

    public Qwen25vlModel(String baseurl) {
        this.baseurl = baseurl;
        OllamaApi api = OllamaApi.builder().baseUrl(baseurl).build();
        this.chatModel = OllamaChatModel.builder().ollamaApi(api)
                .defaultOptions(options).build();
        this.chatClient=ChatClient.create(chatModel);
        this.embeddingModel= OllamaEmbeddingModel.builder()
                .ollamaApi(api)
                .defaultOptions(embeddingOptions)
                .build();
    }

    @Override
    public ChatModel getChatModel(){
        return chatModel;
    }

    @Override
    public ModelInfo getModelInfo() {
        return new ModelInfo(true,true,true);
    }

    @Override
    public String chat(String message, String chatId) {
        ChatClient.CallResponseSpec call = chatClient.prompt(message).call();
        return call.chatResponse().getResult().getOutput().getText();
    }

    @Override
    public Flux<String> chatByStream(String message, String chatId) {
        return chatClient.prompt(message).stream().content();
    }
}

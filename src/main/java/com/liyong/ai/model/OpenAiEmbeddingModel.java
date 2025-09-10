package com.liyong.ai.model;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.*;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaOptions;

import java.util.ArrayList;
import java.util.List;

import static com.liyong.ai.rag.PgVectorStoreConfig.randomEmbedding;

public class OpenAiEmbeddingModel implements EmbeddingModel {
    OllamaOptions embeddingOptions = OllamaOptions.builder()
            .model("nomic-embed-text")
            .build();
    String baseurl = "";
    OllamaApi api = OllamaApi.builder().baseUrl(baseurl).build();
    EmbeddingModel embeddingModel = OllamaEmbeddingModel.builder()
                .ollamaApi(api)
                .defaultOptions(embeddingOptions)
                .build();

    @Override
    public EmbeddingResponse call(EmbeddingRequest request) {
        EmbeddingOptions embeddingOptions = request.getOptions();
        Integer dimensions = null;

        if (embeddingOptions != null) {
            dimensions = embeddingOptions.getDimensions();
        } else {
            dimensions = 512;
        }
        dimensions = 512;
        List<String> instructions = request.getInstructions();
        List<Embedding> embeddings = new ArrayList<>();
        for (int i = 0; i < instructions.size(); i++) {
            Embedding embedding = new Embedding(embeddingModel.embed(instructions.get(i)),1536);
            embeddings.add(embedding);
        }
        return new EmbeddingResponse(embeddings);
    }

    @Override
    public float[] embed(Document document) {
        float[] floats = randomEmbedding(1536);
        return floats;
    }

    @Override
    public float[] embed(String text) {
        return EmbeddingModel.super.embed(text);
    }
}
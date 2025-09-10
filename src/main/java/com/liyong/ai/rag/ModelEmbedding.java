package com.liyong.ai.rag;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.*;

import java.util.ArrayList;
import java.util.List;

import static com.liyong.ai.rag.PgVectorStoreConfig.randomEmbedding;

public class ModelEmbedding implements EmbeddingModel {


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
            Embedding embedding = new Embedding(randomEmbedding(dimensions), i);
            embeddings.add(embedding);
        }
        return new EmbeddingResponse(embeddings);
    }

    @Override
    public float[] embed(Document document) {
        float[] floats = randomEmbedding(512);
        return floats;
    }

    @Override
    public float[] embed(String text) {
        return EmbeddingModel.super.embed(text);
    }
}

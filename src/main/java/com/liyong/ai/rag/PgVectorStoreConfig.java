package com.liyong.ai.rag;

import com.liyong.ai.model.DeepseekR1Model;
import jakarta.annotation.Resource;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.*;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.List;

import java.util.Random;

@Configuration
public class PgVectorStoreConfig {
    @Resource
    private DocLoader docLoader;

    private DeepseekR1Model deepseekR1Model = new DeepseekR1Model();

    private static final Random RANDOM = new Random();

    /**
     * 随机生成一个 embedding 向量
     * @param dimensions 向量维度
     * @return float[]
     */
    public static float[] randomEmbedding(int dimensions) {
        float[] vector = new float[dimensions];
        for (int i = 0; i < dimensions; i++) {
            // 生成 -1.0 到 1.0 之间的随机浮点数
//            vector[i] = -1f + 2f * RANDOM.nextFloat();
            vector[i] = 0.5f;
        }
        return vector;
    }

    @Bean
    public VectorStore pgVectorVectorStore(JdbcTemplate jdbcTemplate) {

        EmbeddingModel embeddingModel = new EmbeddingModel() {
            @Override
            public EmbeddingResponse call(EmbeddingRequest request) {

                EmbeddingOptions embeddingOptions = request.getOptions();
                Integer dimensions = null;
                if (embeddingOptions != null) {
                    dimensions = embeddingOptions.getDimensions();
                }else {
                    dimensions = 512;
                }
                dimensions = 512;
                List<String> instructions = request.getInstructions();
                List<Embedding> embeddings = new ArrayList<>();
                for(int i = 0;i<instructions.size();i++){
                    Embedding embedding = new Embedding(randomEmbedding(dimensions),i) ;
                    embeddings.add(embedding);
                }
                return new EmbeddingResponse(embeddings);
            }

            @Override
            public float[] embed(Document document) {
                float[] floats = randomEmbedding(512);
                return floats;
            }
        };
//        VectorStore vectorStore = PgVectorStore.builder(jdbcTemplate, dashscopeEmbeddingModel)
//                .dimensions(1536)                    // Optional: defaults to model dimensions or 1536
//                .distanceType(COSINE_DISTANCE)       // Optional: defaults to COSINE_DISTANCE
//                .indexType(HNSW)                     // Optional: defaults to HNSW
//                .initializeSchema(true)              // Optional: defaults to false
//                .schemaName("public")                // Optional: defaults to "public"
//                .vectorTableName("vector_store")     // Optional: defaults to "vector_store"
//                .maxDocumentBatchSize(10000)         // Optional: defaults to 10000
//                .build();
        SimpleVectorStore vectorStore = SimpleVectorStore.builder(embeddingModel).build();
        // 加载文档
        List<Document> documents = docLoader.loadMarkdowns();
        vectorStore.add(documents);

        return vectorStore;
    }
}

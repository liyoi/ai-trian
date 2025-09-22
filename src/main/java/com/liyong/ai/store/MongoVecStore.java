package com.liyong.ai.store;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.huggingface.HuggingFaceEmbeddingModel;
import dev.langchain4j.model.huggingface.client.HuggingFaceClient;
import dev.langchain4j.model.output.Response;
import lombok.Data;
import org.bson.BsonArray;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.bson.BsonArray;
import org.bson.BsonDouble;
import java.util.ArrayList;
import java.util.List;
import static java.time.Duration.ofSeconds;


class EmbeddingProvider {
    private static HuggingFaceEmbeddingModel embeddingModel;
    private static HuggingFaceEmbeddingModel getEmbeddingModel() {
        if (embeddingModel == null) {
//            HuggingFaceClient()
            String accessToken = "";
            if (accessToken == null || accessToken.isEmpty()) {
                throw new RuntimeException("HUGGING_FACE_ACCESS_TOKEN env variable is not set or is empty.");
            }
            embeddingModel = HuggingFaceEmbeddingModel.builder()
                    .accessToken(accessToken)
                    .modelId("mixedbread-ai/mxbai-embed-large-v1")
                    .waitForModel(true)
                    .timeout(ofSeconds(60))
                    .build();
        }
        return embeddingModel;
    }
    /**
     * Takes an array of strings and returns a BSON array of embeddings to
     * store in the database.
     */
    public List<BsonArray> getEmbeddings(List<String> texts) {
        List<TextSegment> textSegments = texts.stream()
                .map(TextSegment::from)
                .toList();
        Response<List<Embedding>> response = getEmbeddingModel().embedAll(textSegments);
        return response.content().stream()
                .map(e -> new BsonArray(
                        e.vectorAsList().stream()
                                .map(BsonDouble::new)
                                .toList()))
                .toList();
    }
    /**
     * Takes a single string and returns a BSON array embedding to
     * use in a vector query.
     */
    public BsonArray getEmbedding(String text) {
        Response<Embedding> response = getEmbeddingModel().embed(text);
        return new BsonArray(response.content().vectorAsList().stream()
                .map(BsonDouble::new)
                .toList());
    }
}


@Data
public class MongoVecStore implements VectorStore {

    private final MongoClient mongoClient;
    private final MongoDatabase database;
    private final MongoCollection<org.bson.Document> collection; // MongoDB 的 Document
    private final String vectorIndex;
    EmbeddingProvider embeddingProvider = new EmbeddingProvider();

    public MongoVecStore(String connectionString, String dbName, String collectionName, String vectorIndex) {
        this.vectorIndex = vectorIndex;
        mongoClient = MongoClients.create(connectionString);
        database = mongoClient.getDatabase(dbName);
        collection = database.getCollection(collectionName);
    }

    @Override
    public void add(List<Document> documents) {
        List<org.bson.Document> bsonDocs = new ArrayList<>();
        for (Document doc : documents) {
            org.bson.Document bsonDoc = new org.bson.Document()
                    .append("_id", doc.getId())
                    .append("text", doc.getText())
                    .append("plot_embedding",embeddingProvider.getEmbedding(doc.getText()));
            bsonDocs.add(bsonDoc);
        }
        if (!bsonDocs.isEmpty()) {
            collection.insertMany(bsonDocs);
        }
    }

    @Override
    public void delete(List<String> idList) {
        collection.deleteMany(new org.bson.Document("_id", new org.bson.Document("$in", idList)));
    }

    @Override
    public void delete(Filter.Expression filterExpression) {
        // 简化：暂不实现复杂过滤，可后续根据 filterExpression 构建 MongoDB 查询
        throw new UnsupportedOperationException("Filter delete not implemented yet");
    }

    @Override
    public List<Document> similaritySearch(SearchRequest request) {
        List<org.bson.Document> pipeline = new ArrayList<>();
        BsonArray embedding = embeddingProvider.getEmbedding(request.getQuery());
        pipeline.add(new org.bson.Document("$vectorSearch", new org.bson.Document()
                .append("index", "vector_index")
                .append("path", "plot_embedding")
                .append("queryVector", embedding)
                .append("numCandidates", 100)
                .append("limit", 5)
        ));

        pipeline.add(new org.bson.Document("$project", new org.bson.Document()
                .append("_id", 1)
                .append("text", 1)
                .append("score", new org.bson.Document("$meta", "vectorSearchScore"))
        ));

        List<Document> results = new ArrayList<>();
        collection.aggregate(pipeline).into(new ArrayList<>()).forEach(bsonDoc -> {
//            String docJson = bsonDoc.toJson();
            Document result = Document.builder()
                    .id(bsonDoc.getString("_id"))
                    .text(bsonDoc.getString("text"))
                    .score(bsonDoc.getDouble("score"))
                    .build();
            results.add(result);
        });

        return results;
    }

    public void close() {
        mongoClient.close();
    }
}

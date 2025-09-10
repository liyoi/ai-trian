package com.liyong.ai.rag;


import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

@Component
public class ETLPipline {
    VectorStore vectorStore;
    TokenTextSplitter tokenTextSplitter = new TokenTextSplitter();

}

package com.liyong.ai;

import com.liyong.ai.rag.DocLoader;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ResourceLoader;

import java.util.List;

@SpringBootTest
class AiApplicationTests {
    @Resource
    private DocLoader docLoader;
    @Test
    void contextLoads() {
    }

    @Test
    void contextLoads2() {
        List<Document> documents = docLoader.loadMarkdowns();
        documents.forEach(System.out::println);

        List<Document> documents1 = docLoader.loadTxt();
        documents1.forEach(System.out::println);


    }

}

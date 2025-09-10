package com.liyong.ai.rag;


import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class DocRAG {
    private ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();

    public List<Document> loadMarkdown(){
        List<Document> documents = new ArrayList<>();
        try {
            Resource[] resources = resolver.getResources("classpath:document/*.md");
            for (Resource resource : resources) {
                String fileName = resource.getFilename();
                if (fileName != null) {
                    MarkdownDocumentReaderConfig markdownDocumentReaderConfig = MarkdownDocumentReaderConfig.builder()
                            .withHorizontalRuleCreateDocument(true)
                            .withIncludeCodeBlock(true)
                            .withIncludeBlockquote(true)
                            .withAdditionalMetadata("filename", fileName)
                            .build();
                    MarkdownDocumentReader markdownDocumentReader = new MarkdownDocumentReader(resource,markdownDocumentReaderConfig);
                    documents.addAll(markdownDocumentReader.get());
                }
            }

        } catch (IOException e) {
            log.error("文档加载失败，已返回加载成功的文档:{}", e.getMessage());
//            e.printStackTrace();
//            throw new RuntimeException(e);
        }
        return documents;
    }
}

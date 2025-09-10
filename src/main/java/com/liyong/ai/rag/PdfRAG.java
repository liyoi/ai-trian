package com.liyong.ai.rag;


import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class PdfRAG {
    PdfDocumentReaderConfig pdfDocumentReaderConfig=PdfDocumentReaderConfig.builder()
            .withPageExtractedTextFormatter(ExtractedTextFormatter.builder().withNumberOfTopTextLinesToDelete(0).build())
            .withPageTopMargin(0)
            .withPagesPerDocument(1)
            .build();

    public List<Document> getDocsFromPdf(@DefaultValue("classpath:/sample1.pdf") String pdfPath) throws IOException {
        PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(pdfPath,
                pdfDocumentReaderConfig);
        return pdfReader.read();
    }
}

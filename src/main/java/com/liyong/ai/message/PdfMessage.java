package com.liyong.ai.message;


import com.liyong.ai.rag.PdfRAG;
import org.jetbrains.annotations.NotNull;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PdfMessage implements Message {
    public static final String MESSAGE_TYPE = "messageType";
    protected final MessageType messageType=MessageType.TOOL;
    Map<String,Object> metadata=Map.of();

    PdfRAG pdfRAG = new PdfRAG();

    public String url;

    public PdfMessage(){}
    public PdfMessage(String sourceUrl) {
        this.url = sourceUrl;
    }

    @NotNull
    @Override
    public MessageType getMessageType() {
        return this.messageType;
    }

    @Override
    public String getText() {
        try {
            List<Document> docsFromPdf = pdfRAG.getDocsFromPdf(url);
            return docsFromPdf.getFirst().getFormattedContent();
        } catch (IOException e) {
            e.printStackTrace();
            return "";
//            throw new RuntimeException(e);
        }

    }

    @Override
    public Map<String, Object> getMetadata() {
        this.metadata = new HashMap<>(metadata);
        this.metadata.put("messageType", messageType);
        return this.metadata;
    }
}

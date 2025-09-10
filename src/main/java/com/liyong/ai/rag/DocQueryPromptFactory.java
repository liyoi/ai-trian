package com.liyong.ai.rag;

import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;

public class DocQueryPromptFactory {
     static PromptTemplate emptyPrompt = new PromptTemplate("你应该输出以下内容：" +
                "抱歉，我无法解决您的问题");


    public static ContextualQueryAugmenter getPromptTemplate(){
        return ContextualQueryAugmenter.builder()
                .allowEmptyContext(false)
                .emptyContextPromptTemplate(emptyPrompt)
                .build();
    }
}

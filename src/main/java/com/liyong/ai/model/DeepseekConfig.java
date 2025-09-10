package com.liyong.ai.model;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.Map;

@Configuration
@Getter
@Setter
public class DeepseekConfig {
//    @Value("${ai.deepseek.base-url}")
    private String baseUrl;//="https://api.deepseek.com";
//    @Value("${ai.deepseek.api-key}")
    private String apiKey;
//    @Value("${ai.deepseek.model}")
    private String model;

    DeepseekConfig(){
        Yaml yaml = new Yaml();
        InputStream inputStream = DeepseekConfig.class
                .getClassLoader()
                .getResourceAsStream("application-dev.yml");

        Map<String, Object> obj = yaml.load(inputStream);
        Map<String, Object> ai = (Map<String, Object>) obj.get("ai");
        Map<String, Object> deepseek = (Map<String, Object>) ai.get("deepseek");
//        int timeout = (int) ai.get("timeout");
        baseUrl = (String) deepseek.get("base-url");
        apiKey = (String) deepseek.get("api-key");
        model = (String) deepseek.get("model");
        System.out.println("AI API Key: " + apiKey);
        System.out.println("AI Model: " + model);
//        System.out.println("Timeout: " + timeout);

    }

    @PostConstruct
    public void init() {
        System.out.println("baseUrl=" + baseUrl);
        System.out.println("apiKey=" + apiKey);
        System.out.println("model=" + model);
    }
}

package com.liyong.ai.controller;

import com.liyong.ai.adviser.MyAdvisor;
import com.liyong.ai.entity.ChatHistory;
import com.liyong.ai.model.DeepseekR1Model;
import com.liyong.ai.service.AIService;
import com.liyong.ai.service.ChatHistoryService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.image.ImageMessage;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.io.File;
import java.io.IOException;
import java.util.*;

@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
public class AIAgentController {
    // 1. 创建模型参数
    OllamaOptions options = OllamaOptions.builder()
            .model("qwen2.5vl")
            .build();

    String baseurl="http://172.16.51.231:11434";
    OllamaApi api = OllamaApi.builder().baseUrl(baseurl).build();
    ChatModel chatModel =OllamaChatModel.builder().ollamaApi(api)
            .defaultOptions(options).build();

    @Autowired
    DeepseekR1Model deepseekR1Model;
    public ChatModel deepseek;
    public ChatClient chatClient;

//    public HashMap<Long,List<Message>> history = new HashMap<>();

    @Resource
    public AIService aiService;

    @PostConstruct
    public void init() {
        deepseek = deepseekR1Model.getChatModel();
        chatClient=ChatClient.create(deepseek);
        System.out.println("deepseek and chatClient已经初始化");
    }

    @RequestMapping("/llm/gen")
    public String generate(String message,String chatId){
        String output = aiService.chat(chatId, message, null);
        return output;
    }

    @RequestMapping(value = "/ai/deepseek/chat/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> deepseek_chat(String message,String chatId){
        // 1. 如果是停止指令
        if ("__STOP__".equalsIgnoreCase(message.trim())) {
            stopChat(chatId);
            return Flux.just("[STOP]");
        }
        Flux<String> stream = aiService.chatByStream(chatId, message);
        return stream;
    }

    @DeleteMapping("/{chatId}")
    public void stopChat(@PathVariable String chatId) {
        aiService.stopChatStream(chatId);
        return;
    }


    @RequestMapping("/llm/generate")
    public List<Message> generate_msg(String message,@RequestParam("file") MultipartFile multipartFile){
        Prompt prompt = new Prompt("介绍量子存储");

        return null;

//        ChatClient.CallResponseSpec call = chatClient.prompt(prompt).system("你是聪明的人工智能，需要回复任何问题，请输出正确无误的回答，如果不明确，请不要回答！")
//                .call();
//
//        Generation result = Objects.requireNonNull(call.chatResponse()).getResult();
//        Message as = result.getOutput();
//        long id = 0;
//        List<Message> messages = history.get(id);
//        if(messages==null){
//            messages = new ArrayList<>();
//        }
//        messages.add(as);
//        return messages;
    }


    @Value(value = "${file.uploads}")
    private String uploadPath;

    @RequestMapping("/upload")
    public String upload(@RequestParam("file") MultipartFile file){
        if (file.isEmpty()) return "上传失败";

        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        File dest = new File(uploadPath + "/" + fileName);

        try {
            file.transferTo(dest);
            return "http://localhost:8080/uploads/" + fileName;
        } catch (IOException e) {
            e.printStackTrace();
            return "上传失败";
        }
//        try {
//            if (multipartFile.isEmpty()) {
//                return ("文件为空,请重新选择!");
//            }
//            // 上传的图片全部保存在 "/Users/fangjinliang/Java/Upload/MyManagerPro/uploadImg/" 目录下
//            File file = new File(uploadPath);
//            if (!file.exists()) {
//                // 创建完整的目录
//                file.mkdirs();
//            }
//            // 获取文件原始名(包含后缀名)
//            String orgName = multipartFile.getOriginalFilename();
//            // 获取文件名（不包括后缀）
//            assert orgName != null;
//            String prefixName = orgName.substring(0, orgName.lastIndexOf("."));
//            // 获取文件后缀名
//            String suffixName = orgName.substring(orgName.lastIndexOf("."));
//            // 这是处理后的新文件名
//            String fileName;
//            if (orgName.contains(".")) {
//                // 示例：avatar.123.png，经过处理后得到：avatar.123_1661136943533.png
//                fileName = prefixName + "_" + System.currentTimeMillis() + suffixName;
//            } else {
//                // 上传的图片没有后缀（这压根就不算是一个正常的图片吧？）
//                return ("上传图片格式错误,请重新选择！");
//            }
//            String savePath = file.getPath() + File.separator + fileName;
//            File saveFile = new File(savePath);
//            // 将上传的文件复制到指定目录
//            FileCopyUtils.copy(multipartFile.getBytes(), saveFile);            // 返回给前端的图片保存路径；前台可以根据返回的路径拼接完整地址，即可在浏览器上预览该图片
//            String path = "upload" + File.separator + fileName;
//            if (path.contains("\\")) {
//                path = path.replace("\\", "/");
//            }
//            return (path);
//        } catch (IOException e) {
//            return e.getMessage();
//        }
    }

    @RequestMapping("/vlm/generate")
    public Message vlm_generate(String message,String image_path){
        Prompt prompt = new Prompt("介绍量子存储");

        WebClient client = WebClient.create("http://example.com");
        Map<String,Object> map = new HashMap<>();
        map.put("image_path",image_path);
        map.put("message",message);

        String response = client.post()
                .uri("/api/test")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(map)  // 可以是 POJO
                .retrieve()
                .bodyToMono(String.class)
                .block(); // 阻塞等待结果（异步时可用 subscribe）
        return new AssistantMessage(response);
    }

    @RequestMapping("/vlm/finetune")
    public String vlm_finetune(){
        aiService.finetune();
        return "";
    }

    @RequestMapping("/chat/rag")
    public String chat_rag(String message,String chatId){

        String s = aiService.doChatWithRag(message, chatId);
//        System.out.println(s);
        return s;
    }

    @PostMapping("/vlm/gen")
    public String vlm_gen(String message,String chatId){

        String s = aiService.doChatWithRag(message, chatId);
//        System.out.println(s);
        return s;
    }

    @Resource
    ChatHistoryService chatHistoryService;
    @RequestMapping("/chat/init/{chatId}")
    public List<Message> chat_init(@PathVariable String chatId){
        List<Message> messages = chatHistoryService.listAllMessages(chatId);
//
        aiService.initMemoryByChatId(chatId,messages);
        return messages;
    }

}

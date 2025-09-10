package com.liyong.ai;

import com.jcraft.jsch.*;
import com.liyong.ai.store.MongoVecStore;
import com.mongodb.*;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
//import org.bson.Document;
import java.io.*;
import java.util.Collections;
import java.util.HashMap;

import org.springframework.ai.document.Document;
@Slf4j
@SpringBootTest
public class SSHClientTest {


    public static class SshClient {
        public static void main(String[] args) {
            String host = "172.16.51.231"; // 远程服务器地址
            String user = "liyong";        // 登录用户名
            String password = "123456";    // 登录密码
            int port = 22;                   // SSH 默认端口

            try {
                JSch jsch = new JSch();
                Session session = jsch.getSession(user, host, port);
                session.setPassword(password);

                // 跳过首次连接的 known_hosts 校验
                session.setConfig("StrictHostKeyChecking", "no");
                session.connect(30000); // 30 秒超时

                // 打开一个 exec 通道
                ChannelExec channel = (ChannelExec) session.openChannel("exec");
                channel.setCommand("ls"); // 要执行的命令

                // 获取命令输出流
                InputStream inputStream = channel.getInputStream();
                channel.connect();

                // 实时读取输出
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        System.out.println("[远程输出] " + line);
                    }
                }

                // 等命令执行完毕再关闭
                while (!channel.isClosed()) {
                    Thread.sleep(100);
                }

                System.out.println("Exit status: " + channel.getExitStatus());

                channel.disconnect();
                session.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Test
    public void test_1(){
        SshClient.main(null);
    }

//    @Resource
//    MongoClient mongoClient;
    @Test
    public void main_1() {
//        String connectionString = "mongodb+srv://root:ly54088088@cluster0.lkj9s9c.mongodb.net/?retryWrites=true&w=majority&appName=Cluster0";
//        ServerApi serverApi = ServerApi.builder()
//                .version(ServerApiVersion.V1)
//                .build();
//        MongoClientSettings settings = MongoClientSettings.builder()
//                .applyConnectionString(new ConnectionString(connectionString))
//                .serverApi(serverApi)
//                .build();
//
//        // Create a new client and connect to the server
//        try (MongoClient mongoClient = MongoClients.create(settings)) {
//            try {
//                // Send a ping to confirm a successful connection
//                MongoDatabase database = mongoClient.getDatabase("admin");
//                database.runCommand(new Document("ping", 1));
//
//                System.out.println("Pinged your deployment. You successfully connected to MongoDB!");
//            } catch (MongoException e) {
//                e.printStackTrace();
//            }
//        }
    }


    @Test
    public void main_2() {
        System.setProperty("HF_ENDPOINT", "https://hf-mirror.com");
        String connectionString = "mongodb+srv://root:ly54088088@cluster0.0btze0w.mongodb.net/?retryWrites=true&w=majority&appName=Cluster0";
        MongoVecStore mongoVecStore = new MongoVecStore(connectionString,"sample_mflix",
                "embedded_movies","vector_index");

        Document document = new Document("lili", "hello,我叫李泳，我的id是ljjff。", new HashMap<>());
        mongoVecStore.add(Collections.singletonList(document));
    }
}

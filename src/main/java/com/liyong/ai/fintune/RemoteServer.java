package com.liyong.ai.fintune;

import com.jcraft.jsch.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class RemoteServer {
    public String host = "172.16.40.51";   // 远程服务器地址
    public String user = "user";   // 登录用户名
    public String password = "transformer666"; // 登录密码
    public int port = 22;            // SSH 默认端口

    private Session session;
    private ChannelShell channel;
    private PrintWriter commander;

    public String outString="";

    private final List<ProgressListener> listeners = new ArrayList<>();

    public interface ProgressListener {
        void onMessage(String source, String message, boolean overwrite);
    }

    public void addProgressListener(ProgressListener listener) {
        listeners.add(listener);
    }

    private void notifyListeners(String source, String msg, boolean overwrite) {
        for (ProgressListener l : listeners) {
            l.onMessage(source, msg, overwrite);
        }
    }

    /**
     * 建立 SSH 连接
     */
    public void connect(String host, int port, String user, String password) throws Exception {
        JSch jsch = new JSch();
        session = jsch.getSession(user, host, port);
        session.setPassword(password);
        session.setConfig("StrictHostKeyChecking", "no");
        session.connect(30000);
    }

    /**
     * 打开交互式 shell
     */
    public void openShell() throws Exception {
        channel = (ChannelShell) session.openChannel("shell");
        channel.setPty(true); // 让服务器以交互模式执行

        InputStream stdout = channel.getInputStream();
        InputStream stderr = channel.getExtInputStream();
        OutputStream output = channel.getOutputStream();
        commander = new PrintWriter(output, true);

        channel.connect(5000);

        // 分别监听 stdout/stderr
        new Thread(() -> readStream(stdout, "STDOUT")).start();
        new Thread(() -> readStream(stderr, "STDERR")).start();
    }

    private void readStream(InputStream stream, String tag) {
        try {
            StringBuilder buffer = new StringBuilder();
            int ch;
            while ((ch = stream.read()) != -1) {
                char c = (char) ch;
                if (c == '\r') {
                    notifyListeners(tag, buffer.toString(), true);
                    // 不要清空 buffer，让它能累积被覆盖的内容
                } else if (c == '\n') {
                    notifyListeners(tag, buffer.toString(), false);
                    buffer.setLength(0);
                } else {
                    buffer.append(c);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 发送命令
     */
    public void sendCommand(String command) {
        commander.println(command);
        commander.flush();
    }

    /**
     * 关闭连接
     */
    public void disconnect() {
        if (channel != null && channel.isConnected()) channel.disconnect();
        if (session != null && session.isConnected()) session.disconnect();
    }

    // 示例
    public static void main(String[] args) throws Exception {
        RemoteServer client = new RemoteServer();
        client.connect(client.host, client.port, client.user, client.password);
        client.openShell();

        // 添加监听器，实时输出
        client.addProgressListener((source, msg, overwrite) -> {
            String out = "\r[" + source + "] " + msg;
            if (overwrite) {
                System.out.print(out);
            } else {
                System.out.println(out);
            }
            client.outString = out;
        });

        // 执行训练任务
        client.sendCommand("conda activate vlm");
        client.sendCommand("cd ./ly");
        client.sendCommand("ls");
//        client.sendCommand("python finetune.py");

        // 保持运行，不要立刻 disconnect()
    }
}
package com.car.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * DeepSeek AI服务
 */
@Slf4j
@Service
public class DeepSeekService {

    @Value("${deepseek.api.key:}")
    private String apiKey;

    @Value("${deepseek.api.url:https://api.deepseek.com/v1/chat/completions}")
    private String apiUrl;

    private final OkHttpClient client;
    private final Gson gson;

    public DeepSeekService() {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
        this.gson = new Gson();
    }

    /**
     * 发送消息到DeepSeek AI
     */
    public String chat(String userMessage) {
        log.info("收到用户消息: {}", userMessage);
        
        if (apiKey == null || apiKey.isEmpty()) {
            log.error("DeepSeek API Key未配置");
            return "请在application.yml中配置deepseek.api.key";
        }

        try {
            // 构建请求体
            JsonObject requestBody = new JsonObject();
            requestBody.addProperty("model", "deepseek-chat");
            
            JsonArray messages = new JsonArray();
            JsonObject systemMessage = new JsonObject();
            systemMessage.addProperty("role", "system");
            systemMessage.addProperty("content", "你是一个专业的汽车维修保养客服助手，负责解答客户关于车辆保养、维修、故障诊断等方面的问题。请用专业、友好的语气回答问题。");
            messages.add(systemMessage);
            
            JsonObject userMsg = new JsonObject();
            userMsg.addProperty("role", "user");
            userMsg.addProperty("content", userMessage);
            messages.add(userMsg);
            
            requestBody.add("messages", messages);
            requestBody.addProperty("temperature", 0.7);
            requestBody.addProperty("max_tokens", 2000);

            // 构建请求
            RequestBody body = RequestBody.create(
                    requestBody.toString(),
                    MediaType.parse("application/json; charset=utf-8")
            );

            Request request = new Request.Builder()
                    .url(apiUrl)
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .addHeader("Content-Type", "application/json")
                    .post(body)
                    .build();

            // 发送请求
            log.info("正在调用DeepSeek API...");
            try (Response response = client.newCall(request).execute()) {
                String responseBody = response.body().string();
                log.info("收到DeepSeek API响应，状态码: {}", response.code());
                
                if (!response.isSuccessful()) {
                    log.error("DeepSeek API请求失败: {}, 响应: {}", response.code(), responseBody);
                    if (response.code() == 402) {
                        return "您的DeepSeek账户余额不足，请前往 https://platform.deepseek.com/ 充值后继续使用。";
                    }
                    return "AI服务暂时不可用，请稍后再试";
                }

                log.debug("响应内容: {}", responseBody);
                JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
                
                // 解析响应
                if (jsonResponse.has("choices")) {
                    JsonArray choices = jsonResponse.getAsJsonArray("choices");
                    if (choices.size() > 0) {
                        JsonObject choice = choices.get(0).getAsJsonObject();
                        JsonObject message = choice.getAsJsonObject("message");
                        String aiResponse = message.get("content").getAsString();
                        log.info("AI回复: {}", aiResponse);
                        return aiResponse;
                    }
                }
                
                log.error("AI响应解析失败，响应体: {}", responseBody);
                return "AI响应解析失败";
            }
        } catch (IOException e) {
            log.error("DeepSeek API调用异常", e);
            return "网络连接失败，请检查网络或稍后再试";
        } catch (Exception e) {
            log.error("处理AI响应时发生异常", e);
            return "处理响应时发生错误";
        }
    }
}

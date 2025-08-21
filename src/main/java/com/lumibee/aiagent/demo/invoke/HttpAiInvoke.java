package com.lumibee.aiagent.demo.invoke;
import cn.hutool.http.Header;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

/**
 * 示例代码：使用 Hutool HTTP 客户端调用百炼 AI 接口
 * 该示例展示了如何使用 Hutool HTTP 客户端进行文本生成，包含系统消息和用户消息。
 */

public class HttpAiInvoke {

    public static void main(String[] args) {
        // 1. 从环境变量中获取API Key
        String apiKey = TestApiKey.API_KEY;

        // 2. 定义请求的URL
        String url = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";

        // 3. 使用Hutool的JSONObject构建请求体 (更推荐的方式)
        // 这样做比直接拼接字符串更安全、更灵活
        JSONObject paramMap = new JSONObject();
        paramMap.set("model", "qwen-plus");

        // 构建 input -> messages 结构
        JSONArray messages = new JSONArray();

        paramMap.set("input", new JSONObject().set("messages", messages));

        // 构建 parameters 结构
        paramMap.set("parameters", new JSONObject().set("result_format", "message"));

        // 将JSON对象转换为字符串
        String jsonBody = paramMap.toString();
        System.out.println("发送的JSON: " + JSONUtil.formatJsonStr(jsonBody));

        try {
            // 4. 构建并发送HTTP请求
            HttpResponse response = HttpRequest.post(url)
                    // 设置Authorization请求头，格式为 "Bearer <YOUR_API_KEY>"
                    .header(Header.AUTHORIZATION, "Bearer " + apiKey)
                    // 设置Content-Type，Hutool会自动识别为 application/json
                    .header(Header.CONTENT_TYPE, "application/json")
                    // 设置请求体
                    .body(jsonBody)
                    // 执行请求
                    .execute();

            // 5. 处理响应
            if (response.isOk()) {
                System.out.println("\n请求成功!");
                // 美化输出的JSON结果
                String resultBody = response.body();
                System.out.println("响应内容: " + JSONUtil.formatJsonStr(resultBody));
            } else {
                System.err.println("\n请求失败，状态码: " + response.getStatus());
                System.err.println("错误信息: " + response.body());
            }

        } catch (Exception e) {
            System.err.println("请求发生异常: " + e.getMessage());
            // e.printStackTrace();
        }
    }
}
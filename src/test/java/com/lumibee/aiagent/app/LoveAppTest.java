package com.lumibee.aiagent.app;

import com.lumibee.aiagent.AiAgentApplication;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
class LoveAppTest {

    @Autowired
    private LoveApp loveApp;

    @Autowired
    @Qualifier("loveAppvectorStore")
    private VectorStore vectorStore;

    @Test
    void testDoChat() {
        String message = "你好，我叫影子";
        String conversationId = UUID.randomUUID().toString();

        // Act
        String response = loveApp.doChat(message, conversationId);

        message = "我叫什么名字，之前和你说过的";
        response = loveApp.doChat(message, conversationId);

        // Assert
        assertNotNull(response);
        assertFalse(response.isEmpty());
    }

    @Test
    void testDoChatWithReport() {
        String message = "我想知道如何表达爱意";
        String conversationId = UUID.randomUUID().toString();

        // Act
        LoveApp.LoveReport report = loveApp.doChatWithReport(message, conversationId);

        // Assert
        assertNotNull(report);
        assertNotNull(report.title());
        assertFalse(report.suggestions().isEmpty());
    }

    @Test
    void doChatWithRag() {
        String message = "i am single, how to find a girlfriend";

        String conversationId = UUID.randomUUID().toString();

        // Act
        String response = loveApp.doChatWithRag(message, conversationId);

        // Assert
        assertNotNull(response);
        assertFalse(response.isEmpty());
    }

    @Test
    void doChatWithTools() {
        String message = "今天扬州的天气怎么样？";
        String conversationId = UUID.randomUUID().toString();
        String response = loveApp.doChatWithTools(message, conversationId);
        Assertions.assertNotNull(response);

    }

    @Test
    void doChatWithMcp() {
        // 测试图片搜索 MCP
        String conversationId = UUID.randomUUID().toString();
        String message = "帮我搜索一些哄另一半开心的图片，我们现在是恋爱中，我想要温馨一点的";
        String answer =  loveApp.doChatWithMcp(message, conversationId);
        System.out.println(answer);
        Assertions.assertNotNull(answer);
    }



    @Test
    void test() {
        List<Document> documents = List.of(
                new Document("Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!!", Map.of("meta1", "meta1")),
                new Document("The World is Big and Salvation Lurks Around the Corner"),
                new Document("You walk forward facing the past and you turn back toward the future.", Map.of("meta2", "meta2")));
        // 将文档添加到向量存储中
        vectorStore.add(documents);
        // 从向量存储中查询相似文档
        List<Document> results = vectorStore.similaritySearch(SearchRequest.builder().query("Spring").topK(3).build());
        Assertions.assertNotNull(results);
    }


}
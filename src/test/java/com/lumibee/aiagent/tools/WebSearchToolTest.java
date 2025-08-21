package com.lumibee.aiagent.tools;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
public class WebSearchToolTest {

    @Value("${search-api.api-key}")
    private String searchApi;

    @Test
    public void testSearchWeb() {
        WebSearchTool tool = new WebSearchTool(searchApi);
        String query = "bilibili";
        String result = tool.searchWeb(query);
        System.out.println(result);
        assertNotNull(result);
    }
}

package com.lumibee.aiagent.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WebScrapingToolTest {

    @Test
    void scrapeWebPage() {

        WebScrapingTool webScrapingTool = new WebScrapingTool();
        String url = "https://www.hivelumi.com";
        String result = webScrapingTool.scrapeWebPage(url);
        System.out.println(result);
        assertNotNull(result);
    }
}
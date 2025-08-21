package com.lumibee.aiagent.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FileOperationToolTest {

    @Test
    void readFile() {
        FileOperationTool tool = new FileOperationTool();
        String fileName = "lumibee.txt";
        String result = tool.readFile(fileName);
        System.out.println(result);
        assertNotNull(result);
    }

    @Test
    void writeFile() {
        FileOperationTool tool = new FileOperationTool();
        String fileName = "lumibee.txt";
        String content = "这里是 lumibee 的个人中心.";
        String result = tool.writeFile(fileName, content);
        assertTrue(result.contains("File written successfully"));
    }
}
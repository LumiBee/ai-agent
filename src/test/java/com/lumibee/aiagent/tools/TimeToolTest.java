package com.lumibee.aiagent.tools;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

class TimeToolTest {

    @Test
    void testGetCurrentTimeZone() {
        TimeTool timeTool = new TimeTool();
        String currentTime = timeTool.getCurrentTimeZone();
        System.out.println(currentTime);

        assertNotNull(currentTime);
    }

}
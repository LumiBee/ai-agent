package com.lumibee.aiagent.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TerminalOperationToolTest {

    @Test
    void executeTerminalCommand() {
        TerminalOperationTool terminalOperationTool = new TerminalOperationTool();
        String command = "ls -l";
        String result = terminalOperationTool.executeTerminalCommand(command);
        System.out.println("Command Output: " + result);
        assertNotNull(result);
    }
}
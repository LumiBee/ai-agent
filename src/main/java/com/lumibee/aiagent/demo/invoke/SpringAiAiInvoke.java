package com.lumibee.aiagent.demo.invoke;


/**
 * 示例代码：使用 Spring AI 调用生成接口
 * 该示例展示了如何使用 Spring AI 进行文本生成。
 */

import jakarta.annotation.Resource;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SpringAiAiInvoke implements CommandLineRunner {

    @Resource
    private ChatModel dashScopeChatModel;

    @Override
    public void run(String... args) throws Exception {
        AssistantMessage assistantMessage = dashScopeChatModel.call(new Prompt("你是谁"))
                .getResult()
                .getOutput();
        System.out.println(assistantMessage.getText());
    }
}

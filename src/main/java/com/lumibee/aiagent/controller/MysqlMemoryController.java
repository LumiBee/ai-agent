//package com.lumibee.aiagent.controller;
//
//import com.alibaba.cloud.ai.memory.jdbc.MysqlChatMemoryRepository;
//import org.springframework.ai.chat.client.ChatClient;
//import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
//import org.springframework.ai.chat.memory.MessageWindowChatMemory;
//import org.springframework.ai.chat.messages.Message;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/advisor/memory/mysql")
//public class MysqlMemoryController {
//
//    private final ChatClient chatClient;
//    private final int MAXMESSAGES = 100;
//    private final MessageWindowChatMemory messageWindowChatMemory;
//
//    public MysqlMemoryController(ChatClient.Builder builder, MysqlChatMemoryRepository mysqlChatMemoryRepository) {
//        this.messageWindowChatMemory = MessageWindowChatMemory.builder()
//                .chatMemoryRepository(mysqlChatMemoryRepository)
//                .maxMessages(MAXMESSAGES)
//                .build();
//
//        this.chatClient = builder
//                .defaultAdvisors(
//                        MessageChatMemoryAdvisor.builder(messageWindowChatMemory)
//                                .build()
//                )
//                .build();
//    }
//
//    @GetMapping("/call")
//    public String call(@RequestParam(value = "query", defaultValue = "你好，我的外号是影子，请记住呀") String query,
//                       @RequestParam(value = "conversationid", defaultValue = "yingzi") String conversationId
//    ) {
//        return chatClient.prompt(query)
//                .advisors(
//                        a -> a.param("conversationId", conversationId)
//                )
//                .call().content();
//    }
//
//    @GetMapping("/messages")
//    public List<Message> messages(@RequestParam(value = "conversationid", defaultValue = "yingzi") String conversationId) {
//        return messageWindowChatMemory.get(conversationId);
//    }
//}
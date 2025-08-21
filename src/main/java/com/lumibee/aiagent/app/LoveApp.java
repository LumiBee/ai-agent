package com.lumibee.aiagent.app;

import com.lumibee.aiagent.advisor.MyLoggerAdvisor;
import com.lumibee.aiagent.rag.LoveAppRagCustomAdvisorFactory;
import com.lumibee.aiagent.rag.QueryRewriter;
import com.lumibee.aiagent.utils.TransApi;
import lombok.extern.log4j.Log4j2;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@Log4j2
public class LoveApp {

    private final ChatClient chatClient;
    private final PromptTemplate lovePromptTemplate;
    private final MessageWindowChatMemory messageWindowChatMemory;
    private final VectorStore loveAppvectorStore;
    private final Advisor loveAppRagCloudAdvisor;
    private final QueryRewriter queryRewriter;


    @Value("${baidu.translate.app-id}")
    private String APP_ID;
    @Value("${baidu.translate.security-key}")
    private String SECURITY_KEY;

    @javax.annotation.Resource
    private ToolCallback[] allTools;

    @javax.annotation.Resource
    private ToolCallbackProvider toolCallbackProvider;


    /**
     * LoveApp的构造函数，通过Spring进行依赖注入。
     * 所有的依赖都通过构造函数参数传入，确保 final 字段被正确初始化。
     */
    public LoveApp(ChatClient.Builder builder,
                   //MysqlChatMemoryRepository mysqlChatMemoryRepository,
                   QueryRewriter queryRewriter,
                   @Value("classpath:/prompts/love-prompt.st") Resource lovePromptResource,
                   @Qualifier("loveAppvectorStore") VectorStore loveAppvectorStore,
                   @Qualifier("loveAppRagCloudAdvisor") Advisor loveAppRagCloudAdvisor) {

        this.lovePromptTemplate = new PromptTemplate(lovePromptResource);
        this.loveAppvectorStore = loveAppvectorStore;
        this.loveAppRagCloudAdvisor = loveAppRagCloudAdvisor;
        this.queryRewriter = queryRewriter;

        this.messageWindowChatMemory = MessageWindowChatMemory.builder()
                //.chatMemoryRepository(mysqlChatMemoryRepository)
                .maxMessages(100) // 直接在这里使用魔法值，或者定义为常量
                .build();

        this.chatClient = builder
                .defaultAdvisors(new MyLoggerAdvisor())
                .build();
    }

    public String doChat(String message, String conversationId) {
        log.info("LoveApp.doChat: message={}, conversationId={}", message, conversationId);
        return chatClient.prompt(lovePromptTemplate.create(Map.of("username", "lumi")))
                .user(message)
                .advisors(a -> a.param("conversationId", conversationId))
                .call()
                .content();
    }

    // record 定义保持不变
    record LoveReport(String title, List<String> suggestions) {}

    public LoveReport doChatWithReport(String message, String conversationId) {
        log.info("LoveApp.doChatWithReport: message={}, conversationId={}", message, conversationId);
        return chatClient.prompt(lovePromptTemplate.create(Map.of("username", "lumi")))
                .user(message)
                .advisors(a -> a.param("conversationId", conversationId))
                .call()
                .entity(LoveReport.class);
    }

    public String doChatWithRag(String message, String conversationId) {
        log.info("LoveApp.doChatWithRag: message={}, conversationId={}", message, conversationId);
        // 使用 QueryRewriter 来重写和翻译查询, 获取翻译后的消息
        String apiResponse = new TransApi(APP_ID, SECURITY_KEY)
                .getTransResult(queryRewriter.rewriteQuery(message), "auto", "zh");

        // 解析API响应，提取翻译后的消息
        String translatedMessage = new JSONObject(apiResponse)
                .getJSONArray("trans_result")
                .getJSONObject(0)
                .getString("dst");

        log.info("Translated message: {}", translatedMessage);

        return chatClient.prompt()
                .user(translatedMessage)
                .advisors(a -> a.param("conversationId", conversationId))
                .advisors(loveAppRagCloudAdvisor)
                .advisors(new QuestionAnswerAdvisor(loveAppvectorStore))
                .call()
                .content();
    }

    public String doChatWithTools(String message, String conversationId) {
        log.info("LoveApp.doChatWithTools: message={}, conversationId={}", message, conversationId);
        return chatClient.prompt(lovePromptTemplate.create(Map.of("username", "lumi")))
                .user(message)
                .advisors(a -> a.param("conversationId", conversationId))
                .toolCallbacks(allTools)
                .call()
                .content();
    }

    public String doChatWithMcp(String message, String conversationId) {
        log.info("LoveApp.doChatWithMcp: message={}, conversationId={}", message, conversationId);
        return chatClient.prompt(lovePromptTemplate.create(Map.of("username", "lumi")))
                .user(message)
                .advisors(a -> a.param("conversationId", conversationId))
                .advisors(new MyLoggerAdvisor())
                .toolCallbacks(toolCallbackProvider)
                .call()
                .content();
    }
}
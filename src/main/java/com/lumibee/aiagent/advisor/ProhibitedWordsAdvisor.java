package com.lumibee.aiagent.advisor;

import lombok.extern.log4j.Log4j2;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 违禁词校验 Advisor (参照官方 SafeGuardAdvisor 重写)
 *
 * <p>
 * 这个 Advisor 实现了 CallAdvisor 接口，用于在 AI 调用前后进行内容审查。
 * 它能够：
 * 1.  在请求发送前，检查用户输入是否包含违禁词。
 * 2.  在收到响应后，检查 AI 模型输出是否包含违禁词。
 * 3.  如果检测到任何违禁词，则中断流程并返回一个预设的安全提示。
 * 4.  提供一个链式调用的 Builder 用于优雅地创建实例。
 * </p>
 */
@Log4j2
public class ProhibitedWordsAdvisor implements CallAdvisor {

    // 默认的安全提示文本
    private static final String DEFAULT_FAILURE_RESPONSE = "对不起，由于内容限制，我无法回答该问题。";
    // 默认的执行顺序
    private static final int DEFAULT_ORDER = 0;

    private final String failureResponse;
    private final List<String> prohibitedWords;
    private final int order;

    /**
     * 构造函数.
     * @param prohibitedWords 违禁词列表
     * @param failureResponse 检测到违禁词时的安全提示
     * @param order Advisor 的执行顺序
     */
    public ProhibitedWordsAdvisor(List<String> prohibitedWords, String failureResponse, int order) {
        Assert.notNull(prohibitedWords, "违禁词列表不能为空！");
        Assert.notNull(failureResponse, "安全提示文本不能为空！");
        this.prohibitedWords = prohibitedWords;
        this.failureResponse = failureResponse;
        this.order = order;
    }

    /**
     * 提供一个静态的 builder 方法，用于链式创建对象
     * @return Builder 实例
     */
    public static Builder builder() {
        return new Builder();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public int getOrder() {
        return this.order;
    }

    /**
     * adviseCall 是 CallAdvisor 接口的核心方法，包裹了整个 AI 调用过程
     *
     * @param chatClientRequest 原始的 AI 请求.
     * @param callAdvisorChain  Advisor 调用链.
     * @return ChatClientResponse 响应对象.
     */
    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {
        // 1. 【前置检查】：检查用户的输入
        log.debug("--- [违禁词 Advisor] 开始检查用户输入 ---");
        String userInput = chatClientRequest.prompt().getContents();
        if (containsProhibitedWord(userInput)) {
            log.warn("--- [违禁词 Advisor] 在用户输入中检测到违禁词，请求被拦截。---");
            // 如果输入包含违禁词，立即创建并返回一个安全响应，中断后续流程
            return createFailureResponse(chatClientRequest);
        }

        // 2. 【执行调用】：如果输入没有问题，则继续调用链，让请求发往 AI 模型
        log.debug("--- [违禁词 Advisor] 用户输入合规，请求继续 ---");
        ChatClientResponse chatClientResponse = callAdvisorChain.nextCall(chatClientRequest);

        // 3. 【后置检查】：检查 AI 模型的输出
        log.debug("--- [违禁词 Advisor] 开始检查模型输出 ---");
        String modelOutput = chatClientResponse.chatResponse().getResult().getOutput().getText();
        if (containsProhibitedWord(modelOutput)) {
            log.warn("--- [违禁词 Advisor] 在模型输出中检测到违禁词，响应被替换。---");
            // 如果输出包含违禁词，同样创建并返回一个安全响应
            return createFailureResponse(chatClientRequest);
        }

        // 4. 【返回结果】：如果输入和输出都没有问题，则返回原始的、合规的 AI 响应
        log.debug("--- [违禁词 Advisor] 模型输出合规 ---");
        return chatClientResponse;
    }

    /**
     * 检查给定文本是否包含违禁词的辅助方法
     * @param text 待检查的文本
     * @return 如果包含则返回 true，否则返回 false
     */
    private boolean containsProhibitedWord(String text) {
        if (CollectionUtils.isEmpty(this.prohibitedWords) || !StringUtils.hasText(text)) {
            return false;
        }
        return this.prohibitedWords.stream().anyMatch(text::contains);
    }

    /**
     * 创建一个包含安全提示的 ChatClientResponse。
     * 这个方法完全参照官方 SafeGuardAdvisor 的实现，使用了标准的 Builder API，确保了兼容性。
     * @param chatClientRequest 原始请求，用于复制上下文信息
     * @return 一个新建的、安全的 ChatClientResponse 对象
     */
    private ChatClientResponse createFailureResponse(ChatClientRequest chatClientRequest) {
        ChatResponse chatResponse = ChatResponse.builder()
                .generations(List.of(new Generation(new AssistantMessage(this.failureResponse))))
                .build();

        return ChatClientResponse.builder()
                .chatResponse(chatResponse)
                .context(Map.copyOf(chatClientRequest.context()))
                .build();
    }


    /**
     * 参照官方 SafeGuardAdvisor 的标准 Builder 模式
     */
    public static final class Builder {
        private List<String> prohibitedWords = Collections.emptyList();
        private String failureResponse = DEFAULT_FAILURE_RESPONSE;
        private int order = DEFAULT_ORDER;

        private Builder() {
        }

        public Builder withProhibitedWords(List<String> prohibitedWords) {
            this.prohibitedWords = prohibitedWords;
            return this;
        }

        public Builder withFailureResponse(String failureResponse) {
            this.failureResponse = failureResponse;
            return this;
        }

        public Builder withOrder(int order) {
            this.order = order;
            return this;
        }

        public ProhibitedWordsAdvisor build() {
            return new ProhibitedWordsAdvisor(this.prohibitedWords, this.failureResponse, this.order);
        }
    }
}
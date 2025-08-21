package com.lumibee.aiagent.chatmemory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.objenesis.strategy.StdInstantiatorStrategy;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;

/**
 * 基于文件的聊天记忆实现类
 * 使用Kryo序列化库将聊天消息持久化到本地文件系统
 * 实现Spring AI的ChatMemory接口，提供对话历史的存储和检索功能
 */
public class FileBasedChatMemory implements ChatMemory {

    /** 存储聊天记录的基础目录路径 */
    private final String BASE_DIR;
    
    /** Kryo序列化器实例，用于对象的序列化和反序列化 */
    private static final Kryo kryo = new Kryo();

    /**
     * 静态初始化块，配置Kryo序列化器
     */
    static {
        // 禁用注册要求，允许序列化未注册的类
        kryo.setRegistrationRequired(false);
        // 设置实例化策略，使用Objenesis的StdInstantiatorStrategy
        // 这允许Kryo创建没有无参构造函数的对象
        kryo.setInstantiatorStrategy(new StdInstantiatorStrategy());
    }

    /**
     * 构造函数
     * @param dir 存储聊天记录的基础目录路径
     */
    public FileBasedChatMemory(String dir) {
        this.BASE_DIR = dir;
        File file = new File(dir);
        // 如果目录不存在，则创建目录结构
        if (!file.exists()) {
            file.mkdirs();
        }
    }

    /**
     * 添加消息到指定对话
     * @param conversationId 对话ID，用于标识不同的对话
     * @param messages 要添加的消息列表
     */
    @Override
    public void add(String conversationId, List<Message> messages) {
        // 获取或创建对话的消息列表
        List<Message> conversationMessages = getOrCreateConversation(conversationId);
        // 将新消息添加到现有消息列表中
        conversationMessages.addAll(messages);
        // 保存更新后的对话到文件
        saveConversation(conversationId, conversationMessages);
    }

    /**
     * 获取指定对话的所有消息
     * @param conversationId 对话ID
     * @return 该对话的所有消息列表的不可修改副本
     */
    @Override
    public List<Message> get(String conversationId) {
        List<Message> allMessages = getOrCreateConversation(conversationId);
        // 返回不可修改的消息列表副本，防止外部修改影响内部状态
        return allMessages.stream().toList();
    }

    /**
     * 清除指定对话的所有消息
     * @param conversationId 要清除的对话ID
     */
    @Override
    public void clear(String conversationId) {
        File file = getConversationFile(conversationId);
        // 如果文件存在，则删除该文件
        if (file.exists()) {
            file.delete();
        }
    }

    /**
     * 获取或创建指定对话的消息列表
     * 如果文件不存在，则创建新的空列表
     * @param conversationId 对话ID
     * @return 该对话的消息列表
     */
    private List<Message> getOrCreateConversation(String conversationId) {
        File file = getConversationFile(conversationId);
        List<Message> messages = new ArrayList<>();
        
        // 如果文件存在，则从文件中读取消息
        if (file.exists()) {
            try (Input input = new Input(new FileInputStream(file))) {
                // 使用Kryo反序列化消息列表
                messages = kryo.readObject(input, ArrayList.class);
            } catch (IOException e) {
                // 如果读取失败，打印错误信息并返回空列表
                e.printStackTrace();
            }
        }
        return messages;
    }

    /**
     * 保存对话消息到文件
     * @param conversationId 对话ID
     * @param messages 要保存的消息列表
     */
    private void saveConversation(String conversationId, List<Message> messages) {
        File file = getConversationFile(conversationId);
        try (Output output = new Output(new FileOutputStream(file))){
            // 使用Kryo序列化消息列表到文件
            kryo.writeObject(output, messages);
        } catch (FileNotFoundException e) {
            // 如果文件创建失败，抛出运行时异常
            throw new RuntimeException(e);
        }
    }

    /**
     * 获取指定对话对应的文件对象
     * @param conversationId 对话ID
     * @return 对应的文件对象，文件扩展名为.kryo
     */
    private File getConversationFile(String conversationId) {
        // 文件名格式：{conversationId}.kryo
        return new File(BASE_DIR, conversationId + ".kryo");
    }
}

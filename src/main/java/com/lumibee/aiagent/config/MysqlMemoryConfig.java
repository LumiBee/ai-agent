//package com.lumibee.aiagent.config;
//
//import com.alibaba.cloud.ai.memory.jdbc.MysqlChatMemoryRepository;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.jdbc.core.JdbcTemplate;
//
//@Configuration
//public class MysqlMemoryConfig {
//
//    @Bean public MysqlChatMemoryRepository mysqlChatMemoryRepository(@Qualifier("primaryJdbcTemplate") JdbcTemplate jdbcTemplate) {
//
//        return MysqlChatMemoryRepository.mysqlBuilder()
//                .jdbcTemplate(jdbcTemplate)
//                .build();
//    }
//}
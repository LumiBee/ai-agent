//package com.lumibee.aiagent.rag;
//
//import org.springframework.ai.embedding.EmbeddingModel;
//import org.springframework.ai.vectorstore.VectorStore;
//import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.context.annotation.Primary;
//import org.springframework.jdbc.core.JdbcTemplate;
//
//import static org.springframework.ai.vectorstore.pgvector.PgVectorStore.PgDistanceType.COSINE_DISTANCE;
//import static org.springframework.ai.vectorstore.pgvector.PgVectorStore.PgIndexType.HNSW;
//
//@Configuration
//public class VectorStoreConfig {
//
//    /**
//     * 手动创建 PgVectorStore Bean，并明确指定使用哪个数据源
//     * @param jdbcTemplate 通过 @Qualifier 指定注入名为 "secondaryJdbcTemplate" 的 JdbcTemplate，
//     * @param dashscopeEmbeddingModel Spring AI会根据您的 dashscope 配置自动创建一个 EmbeddingModel Bean，我们直接注入使用即可
//     * @return 配置完成的 VectorStore
//     */
//    @Primary
//    @Bean(name = "simpleVectorStore")
//    public VectorStore vectorStore(
//            @Qualifier("secondaryJdbcTemplate") JdbcTemplate jdbcTemplate,
//            EmbeddingModel dashscopeEmbeddingModel) {
//
//        // 使用构造函数创建 PgVectorStore 实例
//        // 参数与您在 YML 文件中的配置相对应
//        return PgVectorStore.builder(jdbcTemplate, dashscopeEmbeddingModel)
//                .dimensions(1536)                    // Optional: defaults to model dimensions or 1536
//                .distanceType(COSINE_DISTANCE)       // Optional: defaults to COSINE_DISTANCE
//                .indexType(HNSW)                     // Optional: defaults to HNSW
//                .initializeSchema(true)              // Optional: defaults to false
//                .schemaName("public")                // Optional: defaults to "public"
//                .vectorTableName("vector_store")     // Optional: defaults to "vector_store"
//                .maxDocumentBatchSize(10000)         // Optional: defaults to 10000
//                .build();
//    }
//}
//

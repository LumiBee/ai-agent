package com.lumibee.aiagent.rag;

import com.alibaba.cloud.ai.document.TextDocumentParser;
import com.lumibee.aiagent.rag.GitHubDocumentReader;
import com.lumibee.aiagent.rag.GitHubResource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.Assumptions;
import org.springframework.ai.document.Document;
import com.alibaba.cloud.ai.document.DocumentParser;
import java.util.List;

/**
 * Integration tests for GitHub document loader. Tests are only run if GITHUB_TOKEN
 * environment variable is set.
 */
class GitHubDocumentLoaderIT {

    private static final String GITHUB_TOKEN = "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";

    private static final String TEST_OWNER = "LumiBee";

    private static final String TEST_REPO = "community";

    // Static initializer to log a message if GITHUB_TOKEN is not set
    static {
        if (GITHUB_TOKEN == null || GITHUB_TOKEN.isEmpty()) {
            System.out
                    .println("Skipping GitHub document loader tests because GITHUB_TOKEN environment variable is not set.");
        }
    }

    private GitHubDocumentReader reader;

    private List<GitHubResource> source;

    private DocumentParser parser = new TextDocumentParser();

    @BeforeEach
    public void beforeEach() {
        // Only create the GitHubResource and reader if GITHUB_TOKEN is available
        String githubToken = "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";
        if (githubToken != null && !githubToken.isEmpty()) {
            source = GitHubResource.builder()
                    .gitHubToken(githubToken)
                    .owner(TEST_OWNER)
                    .repo(TEST_REPO)
                    .branch("main")
                    .path("src")
                    .buildBatch();

            reader = new GitHubDocumentReader(source, parser);
        }
    }

    @Test
    public void should_load_file() {
        Assumptions.assumeTrue(reader != null, "Skipping test because GITHUB_TOKEN is not set");

        List<Document> document = reader.get();
        String content = document.get(0).getText();
        System.out.println(content);
        // assertThat(content).contains("<groupId>com.alibaba.cloud</groupId>");
    }

}
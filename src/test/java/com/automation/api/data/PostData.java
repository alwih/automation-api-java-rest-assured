package com.automation.api.data;

import com.automation.api.model.Post;
import net.datafaker.Faker;

/**
 * Random test data. The values change on every run, so a scenario checks the value it sent, never a fixed text.
 * Datafaker does not promise that one Faker is safe across threads, so every scenario thread gets its own.
 */
public final class PostData {

    private static final ThreadLocal<Faker> FAKER = ThreadLocal.withInitial(Faker::new);

    private PostData() {
    }

    public static Post randomPost(int userId) {
        return Post.builder()
                .userId(userId)
                .title(FAKER.get().lorem().sentence(5))
                .body(FAKER.get().lorem().paragraph(3))
                .build();
    }
}

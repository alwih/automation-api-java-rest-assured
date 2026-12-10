package com.automation.api.data;

import com.automation.api.model.Post;
import net.datafaker.Faker;

/**
 * Random test data. The values change on every run, so a scenario checks the value it sent, never a fixed text.
 */
public final class PostData {

    private static final Faker FAKER = new Faker();

    private PostData() {
    }

    public static Post randomPost(int userId) {
        return Post.builder()
                .userId(userId)
                .title(FAKER.lorem().sentence(5))
                .body(FAKER.lorem().paragraph(3))
                .build();
    }
}

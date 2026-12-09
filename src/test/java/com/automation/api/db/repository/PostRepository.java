package com.automation.api.db.repository;

import com.automation.api.db.entity.PostEntity;

public class PostRepository extends EntityRepository<PostEntity> {

    public PostRepository() {
        super(PostEntity.class);
    }
}

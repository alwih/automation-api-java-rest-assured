package com.automation.api.db.repository;

import com.automation.api.db.entity.CommentEntity;

public class CommentRepository extends EntityRepository<CommentEntity> {

    public CommentRepository() {
        super(CommentEntity.class);
    }
}

package com.automation.api.db.repository;

import com.automation.api.db.entity.UserEntity;

public class UserRepository extends EntityRepository<UserEntity> {

    public UserRepository() {
        super(UserEntity.class);
    }
}

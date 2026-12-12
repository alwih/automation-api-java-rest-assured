package com.automation.api.db.repository;

import com.automation.api.db.entity.TodoEntity;

public class TodoRepository extends EntityRepository<TodoEntity> {

    public TodoRepository() {
        super(TodoEntity.class);
    }
}

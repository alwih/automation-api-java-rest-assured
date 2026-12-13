package com.automation.api.db.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/** A todo row. The id is the todo number of the API, not a generated value. */
@Entity
@Table(name = "todos")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class TodoEntity {
    @Id
    private Integer id;

    @Column(name = "user_id")
    private Integer userId;

    private String title;
    private Boolean completed;
}

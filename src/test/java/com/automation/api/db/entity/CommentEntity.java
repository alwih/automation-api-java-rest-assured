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

/** A comment row. The id is the comment number of the API, not a generated value. */
@Entity
@Table(name = "comments")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class CommentEntity {
    @Id
    private Integer id;

    @Column(name = "post_id")
    private Integer postId;

    private String name;
    private String email;

    @Column(length = 2000)
    private String body;
}

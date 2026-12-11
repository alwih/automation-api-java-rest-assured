package com.automation.api.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Album {
    private Integer id;
    private Integer userId;
    private String title;
}

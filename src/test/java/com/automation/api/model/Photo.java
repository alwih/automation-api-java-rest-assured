package com.automation.api.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Photo {
    private Integer id;
    private Integer albumId;
    private String title;
    private String url;
    private String thumbnailUrl;
}

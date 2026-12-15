package com.automation.api.context;

import com.automation.api.db.entity.PostEntity;
import com.automation.api.db.entity.UserEntity;
import com.automation.api.model.Post;
import io.restassured.response.Response;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

/**
 * State shared between step classes of one scenario.
 * Cucumber PicoContainer creates a new instance for every scenario.
 */
@Getter
@Setter
public class ScenarioContext {

    private Response response;
    private Post sentPost;
    private Integer newPostId;
    private Map<String, Long> recordCounts;
    private UserEntity storedUser;
    private PostEntity storedPost;
}

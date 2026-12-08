package com.automation.api.steps;

import com.automation.api.client.PostsApi;
import com.automation.api.context.ScenarioContext;
import com.automation.api.model.Comment;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.assertj.core.api.Assertions.assertThat;

public class CommentSteps {

    private final ScenarioContext context;
    private final PostsApi postsApi = new PostsApi();

    public CommentSteps(ScenarioContext context) {
        this.context = context;
    }

    @When("the client requests the comments of post number {int}")
    public void requestComments(int postId) {
        context.setResponse(postsApi.getComments(postId));
    }

    @Then("every comment belongs to post number {int}")
    public void verifyCommentsPost(int postId) {
        assertThat(context.getResponse().as(Comment[].class))
                .isNotEmpty()
                .allSatisfy(comment -> assertThat(comment.getPostId()).isEqualTo(postId));
    }
}

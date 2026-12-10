package com.automation.api.steps;

import com.automation.api.client.CommentsApi;
import com.automation.api.client.PostsApi;
import com.automation.api.context.ScenarioContext;
import com.automation.api.model.Comment;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.assertj.core.api.Assertions.assertThat;

public class CommentSteps {

    private final ScenarioContext context;
    private final PostsApi postsApi = new PostsApi();
    private final CommentsApi commentsApi = new CommentsApi();

    public CommentSteps(ScenarioContext context) {
        this.context = context;
    }

    @When("the client requests the comments of post number {int}")
    public void requestComments(int postId) {
        context.setResponse(postsApi.getComments(postId));
    }

    @When("the client requests comment number {int}")
    public void requestComment(int id) {
        context.setResponse(commentsApi.getComment(id));
    }

    @Then("the comment is number {int}")
    public void verifyCommentId(int id) {
        assertThat(context.getResponse().as(Comment.class).getId()).isEqualTo(id);
    }

    @Then("the comment belongs to post number {int}")
    public void verifyCommentPost(int postId) {
        assertThat(context.getResponse().as(Comment.class).getPostId()).isEqualTo(postId);
    }

    @Then("every comment belongs to post number {int}")
    public void verifyCommentsPost(int postId) {
        assertThat(context.getResponse().as(Comment[].class))
                .isNotEmpty()
                .allSatisfy(comment -> assertThat(comment.getPostId()).isEqualTo(postId));
    }
}

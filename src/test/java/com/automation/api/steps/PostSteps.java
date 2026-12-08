package com.automation.api.steps;

import com.automation.api.client.PostsApi;
import com.automation.api.context.ScenarioContext;
import com.automation.api.model.Post;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class PostSteps {

    private final ScenarioContext context;
    private final PostsApi postsApi = new PostsApi();

    public PostSteps(ScenarioContext context) {
        this.context = context;
    }

    @When("the client requests post number {int}")
    public void requestPost(int id) {
        context.setResponse(postsApi.getPost(id));
    }

    @When("the client requests all posts")
    public void requestAllPosts() {
        context.setResponse(postsApi.getPosts());
    }

    @When("the client creates this post:")
    public void createPost(Map<String, String> post) {
        context.setResponse(postsApi.createPost(toPost(post)));
    }

    @When("the client replaces post number {int} with this post:")
    public void replacePost(int id, Map<String, String> post) {
        context.setResponse(postsApi.replacePost(id, toPost(post)));
    }

    @When("the client changes the title of post number {int} to {string}")
    public void changeTitle(int id, String title) {
        context.setResponse(postsApi.updatePost(id, Map.of("title", title)));
    }

    @When("the client deletes post number {int}")
    public void deletePost(int id) {
        context.setResponse(postsApi.deletePost(id));
    }

    @Then("the system accepts the new post")
    public void verifyCreated() {
        assertThat(context.getResponse().statusCode()).isEqualTo(201);
    }

    @Then("the post is number {int}")
    public void verifyPostId(int id) {
        assertThat(post().getId()).isEqualTo(id);
    }

    @Then("the post is written by user number {int}")
    public void verifyAuthor(int userId) {
        assertThat(post().getUserId()).isEqualTo(userId);
    }

    @Then("the post has a title")
    public void verifyHasTitle() {
        assertThat(post().getTitle()).isNotBlank();
    }

    @Then("the post title is {string}")
    public void verifyTitle(String title) {
        assertThat(post().getTitle()).isEqualTo(title);
    }

    @Then("the post text is {string}")
    public void verifyText(String text) {
        assertThat(post().getBody()).isEqualTo(text);
    }

    @Then("the system returns no post details")
    public void verifyEmptyAnswer() {
        assertThat(context.getResponse().asString()).isEqualTo("{}");
    }

    private Post post() {
        return context.getResponse().as(Post.class);
    }

    private static Post toPost(Map<String, String> row) {
        return Post.builder()
                .title(row.get("title"))
                .body(row.get("text"))
                .userId(Integer.valueOf(row.get("user number")))
                .build();
    }
}

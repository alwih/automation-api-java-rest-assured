package com.automation.api.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.automation.api.client.PostsApi;
import com.automation.api.context.ScenarioContext;
import com.automation.api.data.PostData;
import com.automation.api.model.Post;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.Map;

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

    @When("the client requests the posts of user number {int}")
    public void requestPostsOfUser(int userId) {
        context.setResponse(postsApi.getPostsByUser(userId));
    }

    @When("the client requests all posts")
    public void requestAllPosts() {
        context.setResponse(postsApi.getPosts());
    }

    @When("the client creates this post:")
    public void createPost(Map<String, String> post) {
        context.setResponse(postsApi.createPost(toPost(post)));
    }

    @When("the client creates a random post for user number {int}")
    public void createRandomPost(int userId) {
        context.setSentPost(PostData.randomPost(userId));
        context.setResponse(postsApi.createPost(context.getSentPost()));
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

    @Given("the client has created this post:")
    public void hasCreatedPost(Map<String, String> post) {
        createPost(post);
        verifyStatus(201);
    }

    @Given("the client has replaced post number {int} with this post:")
    public void hasReplacedPost(int id, Map<String, String> post) {
        replacePost(id, post);
        verifyStatus(200);
    }

    @Given("the client has deleted post number {int}")
    public void hasDeletedPost(int id) {
        deletePost(id);
        verifyStatus(200);
    }

    @Given("the client has created a random post for user number {int}")
    public void hasCreatedRandomPost(int userId) {
        createRandomPost(userId);
        verifyStatus(201);
        context.setNewPostId(post().getId());
    }

    @Given("the client has changed the title of the new post to {string}")
    public void hasChangedTitleOfNewPost(String title) {
        changeTitle(newPostId(), title);
        verifyStatus(200);
    }

    @Given("the client has deleted the new post")
    public void hasDeletedNewPost() {
        deletePost(newPostId());
        verifyStatus(200);
    }

    @When("the client requests the new post")
    public void requestNewPost() {
        requestPost(newPostId());
    }

    @Then("the system accepts the new post")
    public void verifyCreated() {
        assertThat(context.getResponse().statusCode()).isEqualTo(201);
    }

    @Then("the post is written by user number {int}")
    public void verifyAuthor(int userId) {
        assertThat(post().getUserId()).isEqualTo(userId);
    }

    @Then("every post is written by user number {int}")
    public void verifyEveryAuthor(int userId) {
        assertThat(context.getResponse().as(Post[].class))
                .isNotEmpty()
                .allSatisfy(post -> assertThat(post.getUserId()).isEqualTo(userId));
    }

    @Then("the post title is the title the client sent")
    public void verifySentTitle() {
        assertThat(post().getTitle()).isEqualTo(context.getSentPost().getTitle());
    }

    @Then("the post text is the text the client sent")
    public void verifySentText() {
        assertThat(post().getBody()).isEqualTo(context.getSentPost().getBody());
    }

    @Then("the post text is {string}")
    public void verifyText(String text) {
        assertThat(post().getBody()).isEqualTo(text);
    }

    @Then("the system returns no post details")
    public void verifyEmptyAnswer() {
        assertThat(context.getResponse().asString()).isEqualTo("{}");
    }

    private void verifyStatus(int expected) {
        assertThat(context.getResponse().statusCode())
                .as("status code of the system answer")
                .isEqualTo(expected);
    }

    private int newPostId() {
        assertThat(context.getNewPostId())
                .as("number of the new post: add 'the client has created a random post ...' first")
                .isNotNull();
        return context.getNewPostId();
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

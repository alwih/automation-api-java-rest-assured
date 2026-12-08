package com.automation.api.steps;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

public class PostSteps {

    private static final String BASE_URI = "https://jsonplaceholder.typicode.com";

    private Response response;

    @When("the client requests the post with id {int}")
    public void requestPostById(int id) {
        response = given().baseUri(BASE_URI)
                .when().get("/posts/{id}", id);
    }

    @When("the client requests all posts")
    public void requestAllPosts() {
        response = given().baseUri(BASE_URI)
                .when().get("/posts");
    }

    @Then("the response status code is {int}")
    public void verifyStatusCode(int expected) {
        assertThat(response.statusCode()).isEqualTo(expected);
    }

    @Then("the post has id {int} and user id {int}")
    public void verifyPostIds(int id, int userId) {
        assertThat(response.jsonPath().getInt("id")).isEqualTo(id);
        assertThat(response.jsonPath().getInt("userId")).isEqualTo(userId);
    }

    @Then("the post title is not empty")
    public void verifyTitleNotEmpty() {
        assertThat(response.jsonPath().getString("title")).isNotBlank();
    }

    @Then("the response contains {int} posts")
    public void verifyPostCount(int expected) {
        assertThat(response.jsonPath().getList("$")).hasSize(expected);
    }
}

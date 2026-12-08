package com.automation.api.steps;

import com.automation.api.context.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static net.serenitybdd.rest.SerenityRest.given;
import static org.assertj.core.api.Assertions.assertThat;

public class PostSteps {

    private final ScenarioContext context;

    public PostSteps(ScenarioContext context) {
        this.context = context;
    }

    @When("the client requests the post with id {int}")
    public void requestPostById(int id) {
        context.setResponse(given().when().get("/posts/{id}", id));
    }

    @When("the client requests all posts")
    public void requestAllPosts() {
        context.setResponse(given().when().get("/posts"));
    }

    @Then("the post has id {int} and user id {int}")
    public void verifyPostIds(int id, int userId) {
        assertThat(context.getResponse().jsonPath().getInt("id")).isEqualTo(id);
        assertThat(context.getResponse().jsonPath().getInt("userId")).isEqualTo(userId);
    }

    @Then("the post title is not empty")
    public void verifyTitleNotEmpty() {
        assertThat(context.getResponse().jsonPath().getString("title")).isNotBlank();
    }
}

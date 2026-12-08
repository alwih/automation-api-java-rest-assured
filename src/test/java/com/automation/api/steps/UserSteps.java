package com.automation.api.steps;

import com.automation.api.context.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static net.serenitybdd.rest.SerenityRest.given;
import static org.assertj.core.api.Assertions.assertThat;

public class UserSteps {

    private final ScenarioContext context;

    public UserSteps(ScenarioContext context) {
        this.context = context;
    }

    @When("the client requests the user with id {int}")
    public void requestUserById(int id) {
        context.setResponse(given().when().get("/users/{id}", id));
    }

    @When("the client requests all users")
    public void requestAllUsers() {
        context.setResponse(given().when().get("/users"));
    }

    @Then("the user has id {int} and username {string}")
    public void verifyUserIdentity(int id, String username) {
        assertThat(context.getResponse().jsonPath().getInt("id")).isEqualTo(id);
        assertThat(context.getResponse().jsonPath().getString("username")).isEqualTo(username);
    }

    @Then("the user email is {string}")
    public void verifyUserEmail(String email) {
        assertThat(context.getResponse().jsonPath().getString("email")).isEqualTo(email);
    }
}

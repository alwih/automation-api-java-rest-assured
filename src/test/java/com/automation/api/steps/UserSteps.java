package com.automation.api.steps;

import com.automation.api.client.UsersApi;
import com.automation.api.context.ScenarioContext;
import com.automation.api.model.User;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.assertj.core.api.Assertions.assertThat;

public class UserSteps {

    private final ScenarioContext context;
    private final UsersApi usersApi = new UsersApi();

    public UserSteps(ScenarioContext context) {
        this.context = context;
    }

    @When("the client requests user number {int}")
    public void requestUser(int id) {
        context.setResponse(usersApi.getUser(id));
    }

    @When("the client requests all users")
    public void requestAllUsers() {
        context.setResponse(usersApi.getUsers());
    }

    @Then("the user is number {int}")
    public void verifyUserId(int id) {
        assertThat(user().getId()).isEqualTo(id);
    }

    @Then("the user login name is {string}")
    public void verifyUsername(String username) {
        assertThat(user().getUsername()).isEqualTo(username);
    }

    @Then("the user email address is {string}")
    public void verifyEmail(String email) {
        assertThat(user().getEmail()).isEqualTo(email);
    }

    private User user() {
        return context.getResponse().as(User.class);
    }
}

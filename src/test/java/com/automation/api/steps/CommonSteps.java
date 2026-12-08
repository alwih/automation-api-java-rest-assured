package com.automation.api.steps;

import com.automation.api.context.ScenarioContext;
import io.cucumber.java.en.Then;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

public class CommonSteps {

    private final ScenarioContext context;

    public CommonSteps(ScenarioContext context) {
        this.context = context;
    }

    @Then("the request succeeds")
    public void verifySuccess() {
        assertThat(context.getResponse().statusCode()).isEqualTo(200);
    }

    @Then("the system says the post/user does not exist")
    public void verifyNotFound() {
        assertThat(context.getResponse().statusCode()).isEqualTo(404);
        assertThat(context.getResponse().asString()).isEqualTo("{}");
    }

    @Then("the client gets {int} posts/users/comments")
    public void verifyListSize(int expected) {
        assertThat(context.getResponse().jsonPath().getList("$")).hasSize(expected);
    }

    @Then("the {word} has all agreed details")
    public void verifySchema(String resource) {
        context.getResponse().then().body(matchesJsonSchemaInClasspath("schemas/" + resource + ".json"));
    }
}

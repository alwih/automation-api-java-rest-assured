package com.automation.api.steps;

import com.automation.api.context.ScenarioContext;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.en.Then;
import io.restassured.RestAssured;

import static org.assertj.core.api.Assertions.assertThat;

public class CommonSteps {

    private static final String BASE_URI = "https://jsonplaceholder.typicode.com";

    private final ScenarioContext context;

    public CommonSteps(ScenarioContext context) {
        this.context = context;
    }

    @BeforeAll
    public static void configureRestAssured() {
        RestAssured.baseURI = BASE_URI;
    }

    @Then("the response status code is {int}")
    public void verifyStatusCode(int expected) {
        assertThat(context.getResponse().statusCode()).isEqualTo(expected);
    }

    @Then("the response contains {int} posts/users")
    public void verifyListSize(int expected) {
        assertThat(context.getResponse().jsonPath().getList("$")).hasSize(expected);
    }
}

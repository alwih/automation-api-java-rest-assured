package com.automation.api.steps;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchema;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

import com.automation.api.client.ApiSpec;
import com.automation.api.context.ScenarioContext;
import com.automation.api.model.Album;
import com.automation.api.model.Comment;
import com.automation.api.model.Photo;
import com.automation.api.model.Post;
import com.automation.api.model.Todo;
import com.automation.api.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.cucumber.java.Before;
import io.cucumber.java.en.Then;
import java.io.IOException;
import java.util.Map;
import org.opentest4j.TestAbortedException;

public class CommonSteps {

    private static final Map<String, Class<?>> LIST_TYPES = Map.of(
            "posts", Post[].class,
            "users", User[].class,
            "comments", Comment[].class,
            "todos", Todo[].class,
            "albums", Album[].class,
            "photos", Photo[].class);

    private static final ObjectMapper JSON = new ObjectMapper();

    private final ScenarioContext context;

    public CommonSteps(ScenarioContext context) {
        this.context = context;
    }

    /** Scenarios tagged @local need json-server: in another environment they are skipped, not failed. */
    @Before("@local")
    public void requireLocalServer() {
        if (!"local".equals(ApiSpec.ENVIRONMENT)) {
            throw new TestAbortedException("@local scenarios run only with -Denvironment=local (json-server)");
        }
    }

    @Then("the request succeeds")
    public void verifySuccess() {
        assertThat(context.getResponse().statusCode()).isEqualTo(200);
    }

    @Then("the system says the {word} does not exist")
    public void verifyNotFound(String resource) {
        assertThat(context.getResponse().statusCode())
                .as("status code for a %s that does not exist", resource)
                .isEqualTo(404);
        assertThat(context.getResponse().asString()).isEqualTo("{}");
    }

    @Then("the client gets {int} {word}")
    public void verifyListSize(int expected, String resource) {
        Class<?> listType = LIST_TYPES.get(resource);
        assertThat(listType)
                .as("list of %s: known resources are %s", resource, LIST_TYPES.keySet())
                .isNotNull();
        assertThat((Object[]) context.getResponse().as(listType)).hasSize(expected);
    }

    @Then("the {word} is number {int}")
    public void verifyNumber(String resource, int id) {
        assertThat(LIST_TYPES).as("known resources").containsKey(resource + "s");
        assertThat(context.getResponse().jsonPath().<Integer>get("id"))
                .as("number of the %s", resource)
                .isEqualTo(id);
    }

    @Then("the {word} title is {string}")
    public void verifyTitle(String resource, String title) {
        assertThat(LIST_TYPES).as("known resources").containsKey(resource + "s");
        assertThat(context.getResponse().jsonPath().getString("title"))
                .as("title of the %s", resource)
                .isEqualTo(title);
    }

    @Then("the {word} has all agreed details")
    public void verifySchema(String resource) {
        context.getResponse().then().body(matchesJsonSchemaInClasspath("schemas/" + resource + ".json"));
    }

    /**
     * Checks every item of a list answer against the schema of one item: the item schema goes into an array schema
     * with at least one item, so an empty list fails.
     */
    @Then("every {word} has all agreed details")
    public void verifyListSchema(String resource) throws IOException {
        assertThat(LIST_TYPES).as("known resources").containsKey(resource + "s");
        ObjectNode item = (ObjectNode) JSON.readTree(getClass().getResource("/schemas/" + resource + ".json"));
        ObjectNode list = JSON.createObjectNode()
                .put("$schema", item.remove("$schema").asText())
                .put("type", "array")
                .put("minItems", 1);
        list.set("items", item);
        context.getResponse().then().body(matchesJsonSchema(list.toString()));
    }

    @Then("the system answers in the agreed data format")
    public void verifyJsonContentType() {
        assertThat(context.getResponse().contentType())
                .as("content type of the answer")
                .startsWith("application/json");
    }

    @Then("the system answers within the time limit")
    public void verifyResponseTime() {
        assertThat(context.getResponse().time())
                .as("answer time in ms, limit api.max.response.ms = %d", ApiSpec.MAX_RESPONSE_MS)
                .isLessThanOrEqualTo(ApiSpec.MAX_RESPONSE_MS);
    }
}

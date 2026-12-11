package com.automation.api.client;

import io.restassured.response.Response;

import java.util.Map;

import static net.serenitybdd.rest.SerenityRest.given;

public class TodosApi {

    public Response getTodo(int id) {
        return given().spec(ApiSpec.REQUEST).get("/todos/{id}", id);
    }

    public Response getTodos(int userId, boolean completed) {
        return given().spec(ApiSpec.REQUEST)
                .queryParam("userId", userId)
                .queryParam("completed", completed)
                .get("/todos");
    }

    public Response updateTodo(int id, Map<String, Object> changes) {
        return given().spec(ApiSpec.REQUEST).body(changes).patch("/todos/{id}", id);
    }
}

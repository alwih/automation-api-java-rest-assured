package com.automation.api.client;

import io.restassured.response.Response;

import static net.serenitybdd.rest.SerenityRest.given;

public class CommentsApi {

    public Response getComment(int id) {
        return given().spec(ApiSpec.REQUEST).get("/comments/{id}", id);
    }
}

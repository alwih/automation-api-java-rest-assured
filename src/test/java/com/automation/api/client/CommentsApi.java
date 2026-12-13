package com.automation.api.client;

import static net.serenitybdd.rest.SerenityRest.given;

import io.restassured.response.Response;

public class CommentsApi {

    public Response getComment(int id) {
        return given().spec(ApiSpec.REQUEST).get("/comments/{id}", id);
    }
}

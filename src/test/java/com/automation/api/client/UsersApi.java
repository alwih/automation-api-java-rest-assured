package com.automation.api.client;

import io.restassured.response.Response;

import static net.serenitybdd.rest.SerenityRest.given;

public class UsersApi {

    public Response getUser(int id) {
        return given().spec(ApiSpec.REQUEST).get("/users/{id}", id);
    }

    public Response getUsers() {
        return given().spec(ApiSpec.REQUEST).get("/users");
    }

    public Response getAlbums(int userId) {
        return given().spec(ApiSpec.REQUEST).get("/users/{id}/albums", userId);
    }

    public Response getTodos(int userId) {
        return given().spec(ApiSpec.REQUEST).get("/users/{id}/todos", userId);
    }
}

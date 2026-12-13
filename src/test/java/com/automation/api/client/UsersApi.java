package com.automation.api.client;

import static net.serenitybdd.rest.SerenityRest.given;

import io.restassured.response.Response;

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

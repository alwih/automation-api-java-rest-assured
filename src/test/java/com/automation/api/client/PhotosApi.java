package com.automation.api.client;

import io.restassured.response.Response;

import static net.serenitybdd.rest.SerenityRest.given;

public class PhotosApi {

    public Response getPhoto(int id) {
        return given().spec(ApiSpec.REQUEST).get("/photos/{id}", id);
    }
}

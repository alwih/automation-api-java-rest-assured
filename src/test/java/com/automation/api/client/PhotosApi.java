package com.automation.api.client;

import static net.serenitybdd.rest.SerenityRest.given;

import io.restassured.response.Response;

public class PhotosApi {

    public Response getPhoto(int id) {
        return given().spec(ApiSpec.REQUEST).get("/photos/{id}", id);
    }
}

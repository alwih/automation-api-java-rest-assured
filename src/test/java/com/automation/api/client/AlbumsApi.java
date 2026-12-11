package com.automation.api.client;

import io.restassured.response.Response;

import static net.serenitybdd.rest.SerenityRest.given;

public class AlbumsApi {

    public Response getAlbum(int id) {
        return given().spec(ApiSpec.REQUEST).get("/albums/{id}", id);
    }

    public Response getPhotos(int albumId) {
        return given().spec(ApiSpec.REQUEST).get("/albums/{id}/photos", albumId);
    }
}

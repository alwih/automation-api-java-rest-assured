package com.automation.api.client;

import static net.serenitybdd.rest.SerenityRest.given;

import io.restassured.response.Response;

public class AlbumsApi {

    public Response getAlbum(int id) {
        return given().spec(ApiSpec.REQUEST).get("/albums/{id}", id);
    }

    public Response getPhotos(int albumId) {
        return given().spec(ApiSpec.REQUEST).get("/albums/{id}/photos", albumId);
    }
}

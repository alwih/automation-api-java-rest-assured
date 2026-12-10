package com.automation.api.client;

import com.automation.api.model.Post;
import io.restassured.response.Response;

import java.util.Map;

import static net.serenitybdd.rest.SerenityRest.given;

public class PostsApi {

    public Response getPost(int id) {
        return given().spec(ApiSpec.REQUEST).get("/posts/{id}", id);
    }

    public Response getPosts() {
        return given().spec(ApiSpec.REQUEST).get("/posts");
    }

    public Response getPostsByUser(int userId) {
        return given().spec(ApiSpec.REQUEST).queryParam("userId", userId).get("/posts");
    }

    public Response createPost(Post post) {
        return given().spec(ApiSpec.REQUEST).body(post).post("/posts");
    }

    public Response replacePost(int id, Post post) {
        return given().spec(ApiSpec.REQUEST).body(post).put("/posts/{id}", id);
    }

    public Response updatePost(int id, Map<String, Object> changes) {
        return given().spec(ApiSpec.REQUEST).body(changes).patch("/posts/{id}", id);
    }

    public Response deletePost(int id) {
        return given().spec(ApiSpec.REQUEST).delete("/posts/{id}", id);
    }

    public Response getComments(int postId) {
        return given().spec(ApiSpec.REQUEST).get("/posts/{id}/comments", postId);
    }
}

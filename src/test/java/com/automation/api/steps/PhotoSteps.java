package com.automation.api.steps;

import com.automation.api.client.AlbumsApi;
import com.automation.api.client.PhotosApi;
import com.automation.api.context.ScenarioContext;
import com.automation.api.model.Photo;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.assertj.core.api.Assertions.assertThat;

public class PhotoSteps {

    private final ScenarioContext context;
    private final PhotosApi photosApi = new PhotosApi();
    private final AlbumsApi albumsApi = new AlbumsApi();

    public PhotoSteps(ScenarioContext context) {
        this.context = context;
    }

    @When("the client requests photo number {int}")
    public void requestPhoto(int id) {
        context.setResponse(photosApi.getPhoto(id));
    }

    @When("the client requests the photos of album number {int}")
    public void requestPhotosOfAlbum(int albumId) {
        context.setResponse(albumsApi.getPhotos(albumId));
    }

    @Then("the photo belongs to album number {int}")
    public void verifyAlbum(int albumId) {
        assertThat(context.getResponse().as(Photo.class).getAlbumId()).isEqualTo(albumId);
    }

    @Then("every photo belongs to album number {int}")
    public void verifyEveryAlbum(int albumId) {
        assertThat(context.getResponse().as(Photo[].class))
                .isNotEmpty()
                .allSatisfy(photo -> assertThat(photo.getAlbumId()).isEqualTo(albumId));
    }
}

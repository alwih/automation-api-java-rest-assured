package com.automation.api.steps;

import com.automation.api.client.AlbumsApi;
import com.automation.api.client.UsersApi;
import com.automation.api.context.ScenarioContext;
import com.automation.api.model.Album;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.assertj.core.api.Assertions.assertThat;

public class AlbumSteps {

    private final ScenarioContext context;
    private final AlbumsApi albumsApi = new AlbumsApi();
    private final UsersApi usersApi = new UsersApi();

    public AlbumSteps(ScenarioContext context) {
        this.context = context;
    }

    @When("the client requests album number {int}")
    public void requestAlbum(int id) {
        context.setResponse(albumsApi.getAlbum(id));
    }

    @When("the client requests the albums of user number {int}")
    public void requestAlbumsOfUser(int userId) {
        context.setResponse(usersApi.getAlbums(userId));
    }

    @Then("the album belongs to user number {int}")
    public void verifyOwner(int userId) {
        assertThat(context.getResponse().as(Album.class).getUserId()).isEqualTo(userId);
    }

    @Then("every album belongs to user number {int}")
    public void verifyEveryOwner(int userId) {
        assertThat(context.getResponse().as(Album[].class))
                .isNotEmpty()
                .allSatisfy(album -> assertThat(album.getUserId()).isEqualTo(userId));
    }
}

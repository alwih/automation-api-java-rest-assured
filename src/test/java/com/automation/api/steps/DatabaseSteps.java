package com.automation.api.steps;

import com.automation.api.context.ScenarioContext;
import com.automation.api.db.HibernateUtil;
import com.automation.api.db.repository.PostRepository;
import com.automation.api.db.repository.UserRepository;
import io.cucumber.java.AfterAll;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class DatabaseSteps {

    private final ScenarioContext context;
    private final UserRepository userRepository = new UserRepository();
    private final PostRepository postRepository = new PostRepository();

    public DatabaseSteps(ScenarioContext context) {
        this.context = context;
    }

    @AfterAll
    public static void closeDatabase() {
        HibernateUtil.close();
    }

    @When("the client counts the users and posts in the test database")
    public void countRecords() {
        context.setRecordCounts(Map.of(
                "users", userRepository.count(),
                "posts", postRepository.count()));
    }

    @When("the client reads user number {int} from the test database")
    public void readUser(int id) {
        context.setStoredUser(userRepository.findById(id));
    }

    @When("the client reads post number {int} from the test database")
    public void readPost(int id) {
        context.setStoredPost(postRepository.findById(id));
    }

    @Then("the test database holds {int} {word}")
    public void verifyCount(int expected, String records) {
        assertThat(context.getRecordCounts()).containsEntry(records, (long) expected);
    }

    @Then("the user in the test database has login name {string}")
    public void verifyStoredUsername(String username) {
        assertThat(context.getStoredUser()).isNotNull();
        assertThat(context.getStoredUser().getUsername()).isEqualTo(username);
    }

    @Then("the user in the test database has email address {string}")
    public void verifyStoredEmail(String email) {
        assertThat(context.getStoredUser()).isNotNull();
        assertThat(context.getStoredUser().getEmail()).isEqualTo(email);
    }

    @Then("the post in the test database is written by user number {int}")
    public void verifyStoredAuthor(int userId) {
        assertThat(context.getStoredPost()).isNotNull();
        assertThat(context.getStoredPost().getUserId()).isEqualTo(userId);
    }
}

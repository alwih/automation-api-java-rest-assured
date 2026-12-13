package com.automation.api.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.automation.api.context.ScenarioContext;
import com.automation.api.db.HibernateUtil;
import com.automation.api.db.entity.CommentEntity;
import com.automation.api.db.entity.PostEntity;
import com.automation.api.db.entity.TodoEntity;
import com.automation.api.db.entity.UserEntity;
import com.automation.api.db.repository.CommentRepository;
import com.automation.api.db.repository.PostRepository;
import com.automation.api.db.repository.TodoRepository;
import com.automation.api.db.repository.UserRepository;
import com.automation.api.model.Comment;
import com.automation.api.model.Post;
import com.automation.api.model.Todo;
import com.automation.api.model.User;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.Map;
import net.serenitybdd.core.Serenity;

public class DatabaseSteps {

    private final ScenarioContext context;
    private final UserRepository userRepository = new UserRepository();
    private final PostRepository postRepository = new PostRepository();
    private final CommentRepository commentRepository = new CommentRepository();
    private final TodoRepository todoRepository = new TodoRepository();

    public DatabaseSteps(ScenarioContext context) {
        this.context = context;
    }

    @Before("@db")
    public void resetDatabase() {
        HibernateUtil.reset();
    }

    @AfterAll
    public static void closeDatabase() {
        HibernateUtil.close();
    }

    @When("the client counts what the test database holds")
    public void countRecords() {
        context.setRecordCounts(Map.of(
                "users", userRepository.count(),
                "posts", postRepository.count(),
                "comments", commentRepository.count(),
                "todos", todoRepository.count()));
    }

    @When("the client reads user number {int} from the test database")
    public void readUser(int id) {
        context.setStoredUser(recordRow(userRepository.findById(id)));
    }

    @When("the client reads post number {int} from the test database")
    public void readPost(int id) {
        context.setStoredPost(recordRow(postRepository.findById(id)));
    }

    @When("the client saves the post in the test database")
    public void savePost() {
        Post post = context.getResponse().as(Post.class);
        recordRow(postRepository.save(PostEntity.builder()
                .id(post.getId())
                .userId(post.getUserId())
                .title(post.getTitle())
                .body(post.getBody())
                .build()));
    }

    /** Removes the row only when the system answer confirms the delete: status 200 and an empty body. */
    @When("the client removes post number {int} from the test database")
    public void removePost(int id) {
        if (context.getResponse().statusCode() == 200
                && "{}".equals(context.getResponse().asString())) {
            postRepository.deleteById(id);
        }
    }

    @Then("the test database holds {int} {word}")
    public void verifyCount(int expected, String records) {
        assertThat(context.getRecordCounts()).containsEntry(records, (long) expected);
    }

    @Then("the test database now holds {int} posts")
    public void verifyPostCountNow(int expected) {
        assertThat(postRepository.count()).isEqualTo(expected);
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

    @Then("no user is found in the test database")
    public void verifyNoStoredUser() {
        assertThat(context.getStoredUser()).isNull();
    }

    @Then("the post in the test database is written by user number {int}")
    public void verifyStoredAuthor(int userId) {
        assertThat(context.getStoredPost()).isNotNull();
        assertThat(context.getStoredPost().getUserId()).isEqualTo(userId);
    }

    @Then("post number {int} in the test database has title {string}")
    public void verifyStoredTitle(int id, String title) {
        PostEntity row = recordRow(postRepository.findById(id));
        assertThat(row).as("post number %d in the test database", id).isNotNull();
        assertThat(row.getTitle()).isEqualTo(title);
    }

    @Then("the user in the test database matches the system answer")
    public void verifyUserMatchesAnswer() {
        User answer = context.getResponse().as(User.class);
        UserEntity row = recordRow(userRepository.findById(answer.getId()));
        assertThat(row)
                .as("user number %d in the test database", answer.getId())
                .isNotNull();
        assertThat(answer).usingRecursiveComparison().isEqualTo(row);
    }

    @Then("the post in the test database matches the system answer")
    public void verifyPostMatchesAnswer() {
        Post answer = context.getResponse().as(Post.class);
        PostEntity row = recordRow(postRepository.findById(answer.getId()));
        assertThat(row)
                .as("post number %d in the test database", answer.getId())
                .isNotNull();
        assertThat(answer).usingRecursiveComparison().isEqualTo(row);
    }

    @Then("the comment in the test database matches the system answer")
    public void verifyCommentMatchesAnswer() {
        Comment answer = context.getResponse().as(Comment.class);
        CommentEntity row = recordRow(commentRepository.findById(answer.getId()));
        assertThat(row)
                .as("comment number %d in the test database", answer.getId())
                .isNotNull();
        assertThat(answer).usingRecursiveComparison().isEqualTo(row);
    }

    @Then("the todo in the test database matches the system answer")
    public void verifyTodoMatchesAnswer() {
        Todo answer = context.getResponse().as(Todo.class);
        TodoEntity row = recordRow(todoRepository.findById(answer.getId()));
        assertThat(row)
                .as("todo number %d in the test database", answer.getId())
                .isNotNull();
        assertThat(answer).usingRecursiveComparison().isEqualTo(row);
    }

    @Then("post number {int} is no longer in the test database")
    public void verifyPostRemoved(int id) {
        assertThat(recordRow(postRepository.findById(id))).isNull();
    }

    /** Adds the row to the Serenity report as evidence of the step. */
    private static <T> T recordRow(T row) {
        Serenity.recordReportData().asEvidence().withTitle("Test database row").andContents(String.valueOf(row));
        return row;
    }
}

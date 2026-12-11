package com.automation.api.steps;

import com.automation.api.client.TodosApi;
import com.automation.api.client.UsersApi;
import com.automation.api.context.ScenarioContext;
import com.automation.api.model.Todo;
import io.cucumber.java.ParameterType;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class TodoSteps {

    private final ScenarioContext context;
    private final TodosApi todosApi = new TodosApi();
    private final UsersApi usersApi = new UsersApi();

    public TodoSteps(ScenarioContext context) {
        this.context = context;
    }

    /** "done" or "not done" in a step: the completed value of a todo. */
    @ParameterType("done|not done")
    public Boolean status(String status) {
        return "done".equals(status);
    }

    @When("the client requests todo number {int}")
    public void requestTodo(int id) {
        context.setResponse(todosApi.getTodo(id));
    }

    @When("the client requests the todos of user number {int}")
    public void requestTodosOfUser(int userId) {
        context.setResponse(usersApi.getTodos(userId));
    }

    @When("the client requests the todos of user number {int} that are {status}")
    public void requestTodosByStatus(int userId, Boolean completed) {
        context.setResponse(todosApi.getTodos(userId, completed));
    }

    @When("the client marks todo number {int} as {status}")
    public void markTodo(int id, Boolean completed) {
        context.setResponse(todosApi.updateTodo(id, Map.of("completed", completed)));
    }

    @Then("the todo belongs to user number {int}")
    public void verifyOwner(int userId) {
        assertThat(todo().getUserId()).isEqualTo(userId);
    }

    @Then("the todo title is {string}")
    public void verifyTitle(String title) {
        assertThat(todo().getTitle()).isEqualTo(title);
    }

    @Then("the todo is {status}")
    public void verifyStatus(Boolean completed) {
        assertThat(todo().getCompleted()).isEqualTo(completed);
    }

    @Then("every todo belongs to user number {int}")
    public void verifyEveryOwner(int userId) {
        assertThat(todos()).isNotEmpty().allSatisfy(todo -> assertThat(todo.getUserId()).isEqualTo(userId));
    }

    @Then("every todo is {status}")
    public void verifyEveryStatus(Boolean completed) {
        assertThat(todos()).isNotEmpty().allSatisfy(todo -> assertThat(todo.getCompleted()).isEqualTo(completed));
    }

    private Todo todo() {
        return context.getResponse().as(Todo.class);
    }

    private Todo[] todos() {
        return context.getResponse().as(Todo[].class);
    }
}

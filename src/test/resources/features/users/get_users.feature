@users @regression
Feature: Get users
  The client reads user profiles from the JSONPlaceholder API.

  @smoke
  Scenario: Get one user by id
    When the client requests the user with id 1
    Then the response status code is 200
    And the user has id 1 and username "Bret"
    And the user email is "Sincere@april.biz"

  Scenario: Get all users
    When the client requests all users
    Then the response status code is 200
    And the response contains 10 users

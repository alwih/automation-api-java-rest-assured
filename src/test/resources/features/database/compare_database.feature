@db @regression
Feature: Compare the system with the test database
  The test database holds a copy of the users and posts of the system.
  The system does not keep changes, so the client saves its answers in the test database.
  The test database goes back to the starting copy before each scenario.

  @smoke
  Scenario: A user from the system matches the test database
    When the client requests user number 1
    Then the request succeeds
    And the user in the test database matches the system answer

  Scenario: A post from the system matches the test database
    When the client requests post number 1
    Then the request succeeds
    And the post in the test database matches the system answer

  Scenario: Save a new post in the test database
    Given the client has created this post:
      | title       | My first post |
      | text        | Hello world   |
      | user number | 1             |
    When the client saves the post in the test database
    Then the test database now holds 101 posts
    And post number 101 in the test database has title "My first post"

  Scenario: Save a changed post in the test database
    Given the client has replaced post number 1 with this post:
      | title       | Updated title |
      | text        | Updated text  |
      | user number | 1             |
    When the client saves the post in the test database
    Then the test database now holds 100 posts
    And post number 1 in the test database has title "Updated title"

  Scenario: Remove a deleted post from the test database
    Given the client has deleted post number 1
    When the client removes post number 1 from the test database
    Then the test database now holds 99 posts
    And post number 1 is no longer in the test database

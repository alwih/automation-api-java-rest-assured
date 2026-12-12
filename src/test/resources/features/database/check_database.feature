@db @regression
Feature: Check the test database
  The test database holds a copy of the users, posts, comments and todos of the system.
  The test database goes back to the starting copy before each scenario.
  Later checks compare the answers of the system with this copy.

  @smoke
  Scenario: The test database starts with 10 users, 100 posts, 500 comments and 200 todos
    When the client counts what the test database holds
    Then the test database holds 10 users
    And the test database holds 100 posts
    And the test database holds 500 comments
    And the test database holds 200 todos

  Scenario Outline: The test database holds the login name and email address of a user
    When the client reads user number <user number> from the test database
    Then the user in the test database has login name "<login name>"
    And the user in the test database has email address "<email address>"

    Examples:
      | user number | login name     | email address            |
      | 1           | Bret           | Sincere@april.biz        |
      | 5           | Kamren         | Lucio_Hettinger@annie.ca |
      | 10          | Moriah.Stanton | Rey.Padberg@karina.biz   |

  @negative
  Scenario: The test database has no user number 11
    When the client reads user number 11 from the test database
    Then no user is found in the test database

  Scenario Outline: The test database holds the author of a post
    When the client reads post number <post number> from the test database
    Then the post in the test database is written by user number <user number>

    Examples:
      | post number | user number |
      | 1           | 1           |
      | 50          | 5           |
      | 100         | 10          |

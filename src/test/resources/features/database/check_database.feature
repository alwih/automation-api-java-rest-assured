@db @regression
Feature: Check the test database
  The test database holds a copy of the users and posts of the system.
  The test database goes back to the starting copy before each scenario.
  Later checks compare the answers of the system with this copy.

  @smoke
  Scenario: Count the users and posts in the test database
    When the client counts the users and posts in the test database
    Then the test database holds 10 users
    And the test database holds 100 posts

  Scenario: Read one user from the test database
    When the client reads user number 1 from the test database
    Then the user in the test database has login name "Bret"
    And the user in the test database has email address "Sincere@april.biz"

  Scenario: Read one post from the test database
    When the client reads post number 1 from the test database
    Then the post in the test database is written by user number 1

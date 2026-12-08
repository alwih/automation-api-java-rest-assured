@users @regression
Feature: Get users
  The client reads user profiles from the system.
  All agreed details of a user are the number, name, login name, email address, address, phone, website and company.

  @smoke
  Scenario: Get one user by number
    When the client requests user number 1
    Then the request succeeds
    And the user is number 1
    And the user login name is "Bret"
    And the user email address is "Sincere@april.biz"
    And the user has all agreed details

  Scenario: Get all users
    When the client requests all users
    Then the request succeeds
    And the client gets 10 users

  Scenario: Ask for a user that does not exist
    When the client requests user number 11
    Then the system says the user does not exist

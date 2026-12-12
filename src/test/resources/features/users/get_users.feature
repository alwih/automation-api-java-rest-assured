@users @regression
Feature: Get users
  The client reads user profiles from the system.
  All agreed details of a user are the number, name, login name, email address, address, phone, website and company.

  Scenario: The system returns all 10 users
    When the client requests all users
    Then the request succeeds
    And the client gets 10 users
    And every user has all agreed details

  Scenario Outline: The system returns a user by number with login name and email address
    When the client requests user number <user number>
    Then the request succeeds
    And the user is number <user number>
    And the user login name is "<login name>"
    And the user email address is "<email address>"
    And the user has all agreed details

    @smoke
    Examples: First user
      | user number | login name | email address     |
      | 1           | Bret       | Sincere@april.biz |

    Examples: Middle and last user
      | user number | login name     | email address            |
      | 5           | Kamren         | Lucio_Hettinger@annie.ca |
      | 10          | Moriah.Stanton | Rey.Padberg@karina.biz   |

  @negative
  Scenario Outline: The system says a user with an unknown number does not exist
    When the client requests user number <user number>
    Then the system says the user does not exist

    Examples:
      | user number |
      | 0           |
      | 11          |
      | -1          |

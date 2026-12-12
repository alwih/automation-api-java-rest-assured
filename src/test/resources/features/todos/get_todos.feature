@todos @regression
Feature: Get todos
  The client reads the todos (to-do items) of each user, to see what each user has done and has still to do.
  All agreed details of a todo are its number, user, title and status (done or not done), and nothing more.

  Scenario Outline: The system returns a todo by its number with its user and title
    When the client requests todo number <todo number>
    Then the request succeeds
    And the todo is number <todo number>
    And the todo belongs to user number <user number>
    And the todo title is "<title>"
    And the todo has all agreed details

    @smoke
    Examples: First todo
      | todo number | user number | title              |
      | 1           | 1           | delectus aut autem |

    Examples: Middle and last todo
      | todo number | user number | title                                            |
      | 100         | 5           | excepturi a et neque qui expedita vel voluptate |
      | 200         | 10          | ipsam aperiam voluptates qui                     |

  Scenario Outline: Each user has 20 todos
    When the client requests the todos of user number <user number>
    Then the request succeeds
    And the client gets 20 todos
    And every todo belongs to user number <user number>
    And every todo has all agreed details

    Examples:
      | user number |
      | 1           |
      | 5           |
      | 10          |

  Scenario Outline: The system returns only the todos of a user with the asked status
    When the client requests the todos of user number <user number> that are <status>
    Then the request succeeds
    And the client gets <count> todos
    And every todo belongs to user number <user number>
    And every todo is <status>

    Examples:
      | user number | status   | count |
      | 1           | done     | 11    |
      | 1           | not done | 9     |
      | 10          | done     | 12    |
      | 10          | not done | 8     |

  @negative
  Scenario: The system returns no todos for a user that does not exist
    When the client requests the todos of user number 11
    Then the request succeeds
    And the client gets 0 todos

  @negative
  Scenario Outline: The system says a todo with an unknown number does not exist
    When the client requests todo number <todo number>
    Then the system says the todo does not exist

    Examples:
      | todo number |
      | 0           |
      | 201         |
      | -1          |

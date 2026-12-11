@todos @regression
Feature: Update a todo
  The client marks a todo (to-do item) as done, or as not done again.
  The system answers as if it saved the change, but it keeps nothing.

  Scenario Outline: The system returns the todo with the new status and its other details unchanged
    When the client marks todo number <todo number> as <status>
    Then the request succeeds
    And the todo is number <todo number>
    And the todo is <status>
    And the todo title is "<title>"
    And the todo belongs to user number 1

    @smoke
    Examples: Mark as done
      | todo number | status | title              |
      | 1           | done   | delectus aut autem |

    Examples: Mark as not done
      | todo number | status   | title            |
      | 4           | not done | et porro tempora |

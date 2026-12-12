@db @regression
Feature: Compare the system with the test database
  The test database holds a copy of the users, posts, comments and todos of the system.
  The system does not keep changes, so the client saves its answers in the test database.
  The test database goes back to the starting copy before each scenario.

  Scenario Outline: A user from the system matches the test database
    When the client requests user number <user number>
    Then the request succeeds
    And the user in the test database matches the system answer

    @smoke
    Examples: First user
      | user number |
      | 1           |

    Examples: Middle and last user
      | user number |
      | 5           |
      | 10          |

  Scenario Outline: A post from the system matches the test database
    When the client requests post number <post number>
    Then the request succeeds
    And the post in the test database matches the system answer

    Examples:
      | post number |
      | 1           |
      | 50          |
      | 100         |

  Scenario Outline: A comment from the system matches the test database
    When the client requests comment number <comment number>
    Then the request succeeds
    And the comment in the test database matches the system answer

    @smoke
    Examples: First comment
      | comment number |
      | 1              |

    Examples: Middle and last comment
      | comment number |
      | 250            |
      | 500            |

  Scenario Outline: A todo from the system matches the test database
    When the client requests todo number <todo number>
    Then the request succeeds
    And the todo is <status>
    And the todo in the test database matches the system answer

    Examples: First, middle and last todo
      | todo number | status   |
      | 1           | not done |
      | 100         | not done |
      | 200         | not done |

    Examples: A todo that is done
      | todo number | status |
      | 4           | done   |

  Scenario: The test database holds one more post after a new post is saved
    Given the client has created this post:
      | title       | My first post |
      | text        | Hello world   |
      | user number | 1             |
    When the client saves the post in the test database
    Then the test database now holds 101 posts
    And post number 101 in the test database has title "My first post"

  Scenario: The test database holds the new title after a changed post is saved
    Given the client has replaced post number 1 with this post:
      | title       | Updated title |
      | text        | Updated text  |
      | user number | 1             |
    When the client saves the post in the test database
    Then the test database now holds 100 posts
    And post number 1 in the test database has title "Updated title"

  Scenario: The test database holds one post less after a deleted post is removed
    Given the client has deleted post number 1
    When the client removes post number 1 from the test database
    Then the test database now holds 99 posts
    And post number 1 is no longer in the test database

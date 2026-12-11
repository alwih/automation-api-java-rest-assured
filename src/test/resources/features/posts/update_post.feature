@posts @regression
Feature: Update a post
  The client changes a blog post that exists.
  The system answers as if it saved the change, but it keeps nothing.

  Scenario: The system returns the post with all details replaced
    When the client replaces post number 1 with this post:
      | title       | Updated title |
      | text        | Updated text  |
      | user number | 2             |
    Then the request succeeds
    And the post is number 1
    And the post title is "Updated title"
    And the post text is "Updated text"
    And the post is written by user number 2

  Scenario Outline: The system returns the post with only the title changed
    When the client changes the title of post number 1 to "<title>"
    Then the request succeeds
    And the post is number 1
    And the post title is "<title>"
    And the post is written by user number 1

    Examples:
      | title         |
      | New title     |
      | X             |
      | Café & crème  |

  @negative
  Scenario: The system says a post that does not exist cannot be replaced
    When the client replaces post number 101 with this post:
      | title       | Updated title |
      | text        | Updated text  |
      | user number | 1             |
    Then the system says the post does not exist

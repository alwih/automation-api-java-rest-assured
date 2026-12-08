@posts @regression
Feature: Update a post
  The client changes a blog post that exists.
  The system answers as if it saved the change, but it keeps nothing.

  Scenario: Replace all details of a post
    When the client replaces post number 1 with this post:
      | title       | Updated title |
      | text        | Updated text  |
      | user number | 1             |
    Then the request succeeds
    And the post is number 1
    And the post title is "Updated title"
    And the post text is "Updated text"

  Scenario: Change only the title of a post
    When the client changes the title of post number 1 to "New title"
    Then the request succeeds
    And the post title is "New title"
    And the post is written by user number 1

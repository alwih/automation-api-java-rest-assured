@posts @regression
Feature: Delete a post
  The client removes a blog post.
  The system answers as if it removed the post, but it keeps every post.

  Scenario: Delete a post
    When the client deletes post number 1
    Then the request succeeds
    And the system returns no post details

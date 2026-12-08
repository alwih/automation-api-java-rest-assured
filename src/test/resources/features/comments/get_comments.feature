@comments @regression
Feature: Get comments
  The client reads the comments that people wrote under a blog post.

  @smoke
  Scenario: Get the comments of a post
    When the client requests the comments of post number 1
    Then the request succeeds
    And the client gets 5 comments
    And every comment belongs to post number 1

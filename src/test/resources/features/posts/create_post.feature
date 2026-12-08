@posts @regression
Feature: Create a post
  The client adds a new blog post.
  The system answers as if it saved the post, but it keeps nothing.
  It always gives the new post number 101.

  @smoke
  Scenario: Create a post
    When the client creates this post:
      | title       | My first post |
      | text        | Hello world   |
      | user number | 1             |
    Then the system accepts the new post
    And the post is number 101
    And the post title is "My first post"
    And the post text is "Hello world"
    And the post is written by user number 1
    And the post has all agreed details

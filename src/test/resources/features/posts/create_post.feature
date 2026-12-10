@posts @regression
Feature: Create a post
  The client adds a new blog post.
  The system answers as if it saved the post, but it keeps nothing.
  It always gives the new post number 101.
  All agreed details of a post are its number, author, title and text, and nothing more.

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

  Scenario Outline: Create a post with a random title and text
    When the client creates a random post for user number <user number>
    Then the system accepts the new post
    And the post is number 101
    And the post title is the title the client sent
    And the post text is the text the client sent
    And the post is written by user number <user number>

    Examples:
      | user number |
      | 1           |
      | 10          |

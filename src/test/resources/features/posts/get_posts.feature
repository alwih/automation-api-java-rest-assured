@posts @regression
Feature: Get posts
  The client reads blog posts from the system.
  All agreed details of a post are its number, author, title and text, and nothing more.

  @smoke
  Scenario: Get one post by number
    When the client requests post number 1
    Then the request succeeds
    And the post is number 1
    And the post is written by user number 1
    And the post has a title
    And the post has all agreed details

  Scenario: Get all posts
    When the client requests all posts
    Then the request succeeds
    And the client gets 100 posts

  Scenario: Ask for a post that does not exist
    When the client requests post number 101
    Then the system says the post does not exist

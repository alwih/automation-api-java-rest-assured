@posts @regression
Feature: Get posts
  The client reads blog posts from the JSONPlaceholder API.

  @smoke
  Scenario: Get one post by id
    When the client requests the post with id 1
    Then the response status code is 200
    And the post has id 1 and user id 1
    And the post title is not empty

  Scenario: Get all posts
    When the client requests all posts
    Then the response status code is 200
    And the response contains 100 posts

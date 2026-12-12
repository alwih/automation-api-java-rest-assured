@posts @regression
Feature: Get posts
  The client reads blog posts from the system.
  All agreed details of a post are its number, author, title and text, and nothing more.

  Scenario: The system returns all 100 posts
    When the client requests all posts
    Then the request succeeds
    And the client gets 100 posts
    And every post has all agreed details

  Scenario Outline: The system returns a post by its number with its author
    When the client requests post number <post number>
    Then the request succeeds
    And the post is number <post number>
    And the post is written by user number <user number>
    And the post has all agreed details

    @smoke
    Examples: First post
      | post number | user number |
      | 1           | 1           |

    Examples: Middle and last post
      | post number | user number |
      | 50          | 5           |
      | 100         | 10          |

  Scenario Outline: Each user has 10 posts
    When the client requests the posts of user number <user number>
    Then the request succeeds
    And the client gets 10 posts
    And every post is written by user number <user number>
    And every post has all agreed details

    Examples:
      | user number |
      | 1           |
      | 5           |
      | 10          |

  @negative
  Scenario: The system returns no posts for a user that does not exist
    When the client requests the posts of user number 11
    Then the request succeeds
    And the client gets 0 posts

  @negative
  Scenario Outline: The system says a post with an unknown number does not exist
    When the client requests post number <post number>
    Then the system says the post does not exist

    Examples:
      | post number |
      | 0           |
      | 101         |
      | -1          |

@comments @regression
Feature: Get comments
  The client reads the comments that people wrote under a blog post.
  All agreed details of a comment are its number, post, name, email address and text.

  Scenario Outline: Each post has 5 comments
    When the client requests the comments of post number <post number>
    Then the request succeeds
    And the client gets 5 comments
    And every comment belongs to post number <post number>
    And every comment has all agreed details

    @smoke
    Examples: First post
      | post number |
      | 1           |

    Examples: Middle and last post
      | post number |
      | 50          |
      | 100         |

  Scenario Outline: A comment found by its number belongs to its post
    When the client requests comment number <comment number>
    Then the request succeeds
    And the comment is number <comment number>
    And the comment belongs to post number <post number>
    And the comment has all agreed details

    Examples:
      | comment number | post number |
      | 1              | 1           |
      | 250            | 50          |
      | 500            | 100         |

  @negative
  Scenario: The system returns no comments for a post that does not exist
    When the client requests the comments of post number 101
    Then the request succeeds
    And the client gets 0 comments

  @negative
  Scenario Outline: The system says a comment with an unknown number does not exist
    When the client requests comment number <comment number>
    Then the system says the comment does not exist

    Examples:
      | comment number |
      | 0              |
      | 501            |
      | -1             |

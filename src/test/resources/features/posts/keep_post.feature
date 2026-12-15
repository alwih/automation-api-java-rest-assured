@local @posts @regression
Feature: Keep a post on the local copy of the system
  The local copy runs on the test machine and starts with the same 100 posts as the public system.
  Unlike the public system, it keeps every new post, change and delete.
  In these scenarios, "the system" is the local copy.
  These scenarios run only against the local copy.

  Scenario: The local copy keeps a new post with the title and text that the client sent
    Given the client has created a random post for user number 1
    When the client requests the new post
    Then the request succeeds
    And the post title is the title the client sent
    And the post text is the text the client sent
    And the post is written by user number 1

  Scenario: The local copy keeps the changed title of a new post
    Given the client has created a random post for user number 2
    And the client has changed the title of the new post to "Changed title"
    When the client requests the new post
    Then the request succeeds
    And the post title is "Changed title"
    And the post text is the text the client sent

  @negative
  Scenario: The local copy says a deleted post does not exist
    Given the client has created a random post for user number 3
    And the client has deleted the new post
    When the client requests the new post
    Then the system says the post does not exist

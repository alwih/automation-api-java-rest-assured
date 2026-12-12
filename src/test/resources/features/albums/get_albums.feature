@albums @regression
Feature: Get albums
  The client reads the photo albums of each user, to see which photos each user has put together.
  All agreed details of an album are its number, user and title, and nothing more.

  Scenario Outline: The system returns an album by its number with its user and title
    When the client requests album number <album number>
    Then the request succeeds
    And the album is number <album number>
    And the album belongs to user number <user number>
    And the album title is "<title>"
    And the album has all agreed details

    @smoke
    Examples: First album
      | album number | user number | title                 |
      | 1            | 1           | quidem molestiae enim |

    Examples: Middle and last album
      | album number | user number | title                              |
      | 50           | 5           | sed qui sed quas sit ducimus dolor |
      | 100          | 10          | enim repellat iste                 |

  Scenario Outline: Each user has 10 albums
    When the client requests the albums of user number <user number>
    Then the request succeeds
    And the client gets 10 albums
    And every album belongs to user number <user number>
    And every album has all agreed details

    Examples:
      | user number |
      | 1           |
      | 5           |
      | 10          |

  @negative
  Scenario: The system returns no albums for a user that does not exist
    When the client requests the albums of user number 11
    Then the request succeeds
    And the client gets 0 albums

  @negative
  Scenario Outline: The system says an album with an unknown number does not exist
    When the client requests album number <album number>
    Then the system says the album does not exist

    Examples:
      | album number |
      | 0            |
      | 101          |
      | -1           |

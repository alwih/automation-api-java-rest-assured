@photos @regression
Feature: Get photos
  The client reads the photos of an album, to show each picture with its title.
  All agreed details of a photo are its number, album, title, picture link and small picture link, and nothing more.

  Scenario Outline: The system returns a photo by its number with its album and title
    When the client requests photo number <photo number>
    Then the request succeeds
    And the photo is number <photo number>
    And the photo belongs to album number <album number>
    And the photo title is "<title>"
    And the photo has all agreed details

    @smoke
    Examples: First photo
      | photo number | album number | title                                              |
      | 1            | 1            | accusamus beatae ad facilis cum similique qui sunt |

    Examples: Middle and last photo
      | photo number | album number | title                                                |
      | 2500         | 50           | debitis rerum perferendis reprehenderit id possimus |
      | 5000         | 100          | error quasi sunt cupiditate voluptate ea odit beatae |

  Scenario Outline: Each album has 50 photos
    When the client requests the photos of album number <album number>
    Then the request succeeds
    And the client gets 50 photos
    And every photo belongs to album number <album number>
    And every photo has all agreed details

    Examples:
      | album number |
      | 1            |
      | 50           |
      | 100          |

  @negative
  Scenario: The system returns no photos for an album that does not exist
    When the client requests the photos of album number 101
    Then the request succeeds
    And the client gets 0 photos

  @negative
  Scenario Outline: The system says a photo with an unknown number does not exist
    When the client requests photo number <photo number>
    Then the system says the photo does not exist

    Examples:
      | photo number |
      | 0            |
      | 5001         |
      | -1           |

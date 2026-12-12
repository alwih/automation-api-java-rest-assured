@contract @regression
Feature: Data format and speed of the system answers
  The client program reads answers only in the agreed data format, JSON (a plain text format for data).
  Every answer must arrive within the time limit: 3 seconds, unless the test settings give an environment another limit.

  Scenario Outline: The system answers in the agreed data format when the client <action>
    When the client <action>
    Then the system answers in the agreed data format

    # Each row is a When step of the resource features; change both together.
    @smoke
    Examples: Read one post
      | action                 |
      | requests post number 1 |

    Examples: Read a list, add, change and remove
      | action                                          |
      | requests all users                              |
      | creates a random post for user number 1         |
      | changes the title of post number 1 to "Changed" |
      | deletes post number 1                           |

    @negative
    Examples: Ask for something that does not exist
      | action                               |
      | requests post number 101             |
      | requests the posts of user number 11 |

  Scenario Outline: The system answers within the time limit when the client <action>
    When the client <action>
    Then the system answers within the time limit

    # Each row is a When step of the resource features; change both together.
    @smoke
    Examples: Read one post
      | action                 |
      | requests post number 1 |

    Examples: Read a list, add, change and remove
      | action                                          |
      | requests all posts                              |
      | creates a random post for user number 1         |
      | changes the title of post number 1 to "Changed" |
      | deletes post number 1                           |

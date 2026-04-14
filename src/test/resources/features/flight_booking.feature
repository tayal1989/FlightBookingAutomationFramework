Feature: Flight Booking Flow

  Background:
    Given User is on the flight booking home page

  @booking
  Scenario: Book a flight from New Delhi to Ayodhya and reach the payment page
    When User enters source city "New Delhi"
    And User enters destination city "Ayodhya"
    And User selects departure date
    And User clicks on search flights button
    Then User should see search results
    When User selects a preferred flight
    And User proceeds to book the flight
    Then User should be prompted to login to ixigo with mobile number

  @negative
  Scenario: Search flight with invalid source city
    When User enters source city "InvalidCityXYZ"
    Then No matching city options should be displayed

  @negative
  Scenario: Search flight without providing mandatory fields or same source and destination
    When User enters source city "New Delhi"
    And User enters same destination city "New Delhi"
    Then An error or warning indicating same source and destination should be displayed

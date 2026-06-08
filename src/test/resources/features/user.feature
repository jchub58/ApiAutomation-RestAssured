@user
Feature: User Management API
  As an API consumer
  I want to manage users in the Petstore
  So that I can perform lifecycle operations on user accounts

  Scenario: Create a new user successfully
    Given I have a valid user payload
    When I send a POST request to create the user
    Then the response status code should be 200
    And the response message should not be null

  Scenario: Get an existing user by username
    Given a user already exists in the system
    When I send a GET request to retrieve the user by username
    Then the response status code should be 200
    And the response username should match the created username
    And the response email should match the created email

  Scenario: Delete a user by username
    Given a user already exists in the system
    When I send a DELETE request for the user
    Then the response status code should be 200
    And a GET request for the deleted user should return 404

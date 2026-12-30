@pet
Feature: Pet Management API
  As an API consumer
  I want to manage pets in the Petstore
  So that I can perform CRUD operations on pet resources

  Scenario: Create a new pet successfully
    Given I have a valid pet payload
    When I send a POST request to create the pet
    Then the response status code should be 200
    And the response should contain the correct pet id
    And the response should contain the correct pet name

  Scenario: Get an existing pet by ID
    Given a pet already exists in the system
    When I send a GET request to retrieve the pet by id
    Then the response status code should be 200
    And the response should return the correct pet name

  Scenario: Update an existing pet status
    Given a pet already exists in the system
    When I update the pet status to "sold"
    Then the response status code should be 200
    And the pet status in the response should be "sold"

  Scenario: Delete a pet by ID
    Given a pet already exists in the system
    When I send a DELETE request for the pet
    Then the response status code should be 200
    And a GET request for the deleted pet should return 404

  Scenario Outline: Find pets by status
    When I send a GET request to find pets by status "<status>"
    Then the response status code should be 200
    And all returned pets should have status "<status>"

    Examples:
      | status    |
      | available |
      | pending   |
      | sold      |

  Scenario: Get a non-existent pet by ID
    When I send a GET request for a non-existent pet id
    Then the response status code should be 404

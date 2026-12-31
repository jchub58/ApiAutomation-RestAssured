@store
Feature: Store Order Management API
  As an API consumer
  I want to manage store orders in the Petstore
  So that I can place, retrieve and cancel pet orders

  Scenario: Place a new store order successfully
    Given a pet exists for ordering
    And I have a valid order payload for that pet
    When I send a POST request to place the order
    Then the response status code should be 200
    And the response should contain the correct order id
    And the order status in the response should be "placed"

  Scenario: Get an existing order by ID
    Given a store order already exists in the system
    When I send a GET request to retrieve the order by id
    Then the response status code should be 200
    And the response should contain the correct pet id in the order

  Scenario: Delete a store order by ID
    Given a store order already exists in the system
    When I send a DELETE request for the order
    Then the response status code should be 200
    And a GET request for the deleted order should return 404

  Scenario: Retrieve store inventory by status
    When I send a GET request to retrieve store inventory
    Then the response status code should be 200
    And the inventory response should not be empty

  Scenario: Get a non-existent order by ID
    When I send a GET request for a non-existent order id
    Then the response status code should be 404

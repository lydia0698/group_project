# Smart Kitchen Assistant

## Team Information

### Team Members

- Yaxuan Yu
- Xinyi Lu
- Yudong Zhang
- Chong lyu

---

## Project Description

### Domain

Smart Kitchen Assistant is a Java desktop application designed to help users manage their kitchen ingredients, plan meals, and organize grocery shopping.

Users can add, edit, and remove ingredients from their pantry, including quantities and expiration dates. The application uses an external recipe API to suggest meals based on available ingredients, helping users decide what to cook.

Users can search for a recipe by name and generate a shopping list of missing or insufficient ingredients by comparing the recipe requirements with their pantry quantities. Additionally, the application highlights ingredients that are close to expiring to help reduce food waste.

The goal of Smart Kitchen Assistant is to make everyday cooking and grocery shopping easier, more organized, and more efficient.

---

## User Stories

### User Story 1: Manage Pantry Inventory

As a user, I want to add, edit, and remove ingredients from my pantry, so that I can keep track of what food I have at home.

### User Story 2: Find Recipes Based on Available Ingredients

As a user, I want to search for recipes based on the ingredients I already have, so that I can decide what to cook without buying unnecessary groceries.

### User Story 3: Generate a Shopping List

As a user, I want to search for a recipe by name and see which ingredients I need to buy after comparing the recipe requirements with my pantry quantities, so that I can prepare for grocery shopping.

### User Story 4: Track Ingredient Expiration Dates

As a user, I want to see which ingredients are close to expiring, so that I can use them before they go bad and reduce food waste.

---

## Use Cases

### Use Case 1

| Field | Description |
|---|---|
| **Name** | Manage Pantry Inventory |
| **Primary Actor** | User |
| **Preconditions** | The application is running. |
| **Trigger** | The user chooses to add, edit, or remove an ingredient. |
| **Success Outcome** | The pantry inventory is updated. |

**Main Success Scenario**

1. The user opens the pantry management interface.
2. The system displays the current inventory.
3. The user selects an action to add, edit, or remove an ingredient.
4. The system displays the appropriate input fields or confirmation option.
5. The user enters or confirms the ingredient information.
6. The system updates the pantry inventory.
7. The system displays the updated inventory.

**Extensions**

- **5a.** The user cancels → The system returns without changes.
- **6a.** The entered information is invalid → The system displays an error message and allows the user to correct it.
- **6b.** The ingredient cannot be found → The system informs the user and leaves the inventory unchanged.

---

### Use Case 2

| Field | Description |
|---|---|
| **Name** | Find Recipes Based on Available Ingredients |
| **Primary Actor** | User |
| **Supporting Actor** | External Recipe API |
| **Preconditions** | The application is running, and the pantry contains at least one ingredient. |
| **Trigger** | The user requests recipe suggestions. |
| **Success Outcome** | The system displays matching recipes and their details. |

**Main Success Scenario**

1. The user opens the recipe search interface.
2. The system displays the available pantry ingredients.
3. The user requests recipe suggestions.
4. The system sends the available ingredients to the external recipe API.
5. The API returns matching recipes.
6. The system displays the recipe suggestions.
7. The user selects a recipe.
8. The system displays the recipe's ingredients and cooking instructions.

**Extensions**

- **5a.** The API is unavailable → The system displays an error message.
- **5b.** No matching recipes are found → The system informs the user.
- **7a.** The user does not select a recipe → The system continues displaying the suggestions.

---

### Use Case 3: Generate a Shopping List

| **Field** | **Description** |
|---|---|
| **Name** | Generate a Shopping List |
| **Primary Actor** | User |
| **Supporting Actor** | External Recipe API |
| **Preconditions** | The application is running. The pantry may be empty. |
| **Trigger** | The user searches for a recipe on the Shopping List page. |
| **Success Outcome** | The system displays a shopping list of missing or insufficient ingredients, showing the required quantity, pantry quantity, and quantity to buy where these can be calculated. Amounts requiring confirmation are clearly marked. |

**Main Success Scenario**

1. The user opens the Shopping List page and enters a recipe name.
2. The system searches for recipes and displays matching results.
3. The user selects a recipe and requests a shopping list.
4. The system retrieves the selected recipe's ingredients and required amounts.
5. The system retrieves the current pantry inventory.
6. The system matches ingredients and compares quantities using compatible units, converting supported units where necessary.
7. The system identifies missing ingredients and calculates shortages. Ingredients fully covered by the pantry are omitted.
8. The system displays the shopping list in a table with Ingredient, Required, In pantry, To buy, and Purchased columns.

**Extensions**

- **1a.** The recipe name is blank → The system asks the user to enter a recipe name.
- **2a.** No matching recipes are found → The system informs the user and allows another search.
- **2b.** The recipe search fails → The system displays an error and allows the user to try again.
- **3a.** No recipe is selected → Shopping list generation remains unavailable until the user selects a recipe.
- **4a.** Recipe details cannot be retrieved, or ingredient information is unavailable → The system displays an error instead of generating an incomplete list.
- **5a.** The pantry is empty → All required ingredients are listed. Recognized quantities are shown in full; unrecognized amounts are retained for confirmation.
- **6a.** An amount cannot be interpreted or the recipe and pantry units cannot be compared → The system preserves the original recipe amount and available pantry information, and marks the ingredient for confirmation. The user may select the row, enter the total required quantity and unit, and request an updated list. If the units are still incompatible, the ingredient remains marked for review.
- **7a.** Pantry quantities cover all recipe requirements → The system displays an empty list and informs the user that no additional ingredients are needed.
- **8a.** The user marks an ingredient as purchased → The system updates the shopping progress. This does not add the ingredient to the pantry.
- **8b.** The user selects All, Unpurchased, or Needs confirmation → The system filters the displayed rows without changing the full list.
- **8c.** The user copies the shopping list → The system copies the full list, including rows hidden by a filter, to the clipboard and displays confirmation.
- **8d.** The user confirms a quantity → The system recalculates the list and preserves purchase checkmarks only for unchanged rows. Generating a fresh list resets purchase checkmarks.
- **8e.** The user chooses Change Recipe → The system expands the recipe search area so the user can search for or select another recipe.

---

### Use Case 4: Track Ingredient Expiration Dates

| **Field** | **Description** |
|---|---|
| **Name** | Track Ingredient Expiration Dates |
| **Primary Actor** | User |
| **Supporting Actor** | Food Shelf-Life Data Source |
| **Preconditions** | The application is running, and the pantry contains ingredients with recorded purchase dates and storage conditions. |
| **Trigger** | The user opens the expiration tracking interface. |
| **Success Outcome** | The system displays ingredients with estimated expiration dates and highlights those that may be close to expiring. |

**Main Success Scenario**

1. The user opens the expiration tracking interface.
2. The system retrieves the pantry ingredients, purchase dates, and storage conditions.
3. The system retrieves estimated shelf-life information for the ingredients from the food shelf-life data source.
4. The system calculates estimated expiration dates based on the purchase dates and shelf-life information.
5. The system compares the estimated expiration dates with the current date.
6. The system identifies ingredients that may be expired or close to expiring.
7. The system displays the ingredients with their estimated expiration status.

**Extensions**

- **3a.** Shelf-life information is unavailable → The system informs the user that an estimated expiration date cannot be calculated.
- **3b.** An ingredient is not found in the data source → The system allows the user to enter an expiration date manually.
- **6a.** No ingredients are close to expiring → The system displays a message indicating that there are no expiration warnings.

---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case |
|-------------|--------------|
| Yudong Zhang | Manage Pantry Inventory |
| Chong Lyu | Find Recipes Based on Available Ingredients |
| Yaxuan Yu | Generate a Shopping List |
| Xinyi Lu | Track Ingredient Expiration Dates |

---

## Entities

### PantryItem

Represents an ingredient in the pantry, including its ID, name, quantity, unit, and date and storage information.

### Recipe

Represents a recipe and its ingredients and cooking instructions.

### RecipeSummary

Contains basic recipe information used during searches, including its ID, name, and image URL.

### RecipeIngredient

Represents an ingredient required by a recipe and its original measurement text.

### IngredientQuantity

Represents a numeric amount and unit, supporting compatible quantity comparisons and unit conversions.

### ShoppingListItem

Represents an ingredient to buy or review, including required, available, and missing quantities where these can be calculated.

---

## API Usage

The application uses TheMealDB for live recipe requests and a bundled USDA
FoodKeeper dataset for shelf-life guidance.

### TheMealDB API — Recipe Search and Details

**Used by:** UC2 (Find Recipes) and UC3 (Generate a Shopping List).

**Documentation:** [TheMealDB API](https://www.themealdb.com/api.php)

**Base URL:** `https://www.themealdb.com/api/json/v1/1/`

| Operation | Endpoint and example | Used by |
|---|---|---|
| Find recipes containing one ingredient | `filter.php?i=chicken_breast` | UC2 |
| Search recipes by name | `search.php?s=chicken` | UC3 |
| Retrieve recipe details by ID | `lookup.php?i=52795` | UC2 and UC3 |

- **UC2:** Searches for recipes using selected pantry ingredients. For multiple
  ingredients, the application makes separate single-ingredient requests and
  keeps recipes common to the results. It retrieves recipe details to calculate
  pantry ingredient match rates and display ingredients and cooking instructions.
- **UC3:** Searches by recipe name, then retrieves the selected recipe's
  ingredients and measurements by ID. The application compares those requirements
  with pantry quantities to calculate the shopping list. Amounts that cannot be
  interpreted or compared are marked for manual confirmation.

`TheMealDbGateway` handles HTTP requests and JSON parsing behind the recipe
gateway interfaces. The API supplies recipe data; shopping-list shortages are
calculated by the application. Recipe features require an internet connection.
Searches with no matches and failed requests produce feedback in the interface.

### USDA FoodKeeper — Local Shelf-Life Dataset

**Used by:** UC4 (Track Ingredient Expiration Dates).

**Source:** [USDA FoodKeeper JSON dataset](https://www.fsis.usda.gov/shared/data/EN/foodkeeper.json)

**Bundled file:** `resources/foodkeeper.json`

`FoodKeeperDataAccessObject` reads the bundled JSON file and provides shelf-life
estimates for supported ingredients and storage conditions. It does not make a
live FoodKeeper request during normal use.

UC4 uses an explicitly recorded expiration date when available. Otherwise, it
uses the shelf-life estimate and the appropriate purchase or storage-start date
to estimate expiration. The application displays the resulting expiration
status; entries without enough information remain unknown.

FoodKeeper guidance is separate from UC3's shopping-list quantity comparison.

---

## Design Pattern: Caching Proxy

`CachingRecipeGateway` implements the same `RecipeGateway` interface as
`TheMealDbGateway` and holds a reference to that real gateway. It controls access
to recipe-detail requests: a valid cache hit returns the stored recipe; a miss
or expired entry delegates to TheMealDB. This is the GoF **Proxy** pattern,
used here as a caching proxy, in addition to the API adapter and UI observers.

`AppBuilder` injects one shared proxy into UC2 and UC3. UC2 can reuse details
already fetched for match-rate ranking when a user opens a recipe, and UC3 can
reuse those details when generating or recalculating its shopping list. Neither
interactor needs to know whether a result came from the cache or the API.

- Successful, non-null recipe details are cached by trimmed recipe ID.
- Entries expire 10 minutes after loading; accessing them does not extend expiry.
- The cache holds at most 100 entries and evicts the least recently used entry.
- Lookup synchronization prevents duplicate loads from concurrent callers. It
  also serializes misses for different IDs; requests should run in background
  tasks, just like the original network gateway.
- Exceptions propagate unchanged; failed and missing results are not cached.
- Name/ingredient searches remain live. Pantry inventory and shopping-list
  results are **not cached**: generating a list still reads current inventory.
- Cache contents last only for the current application session. This improves
  repeated requests but does not provide complete offline support.

The proxy belongs to `data_access`; the use cases still depend only on the
`RecipeGateway` interface, preserving the Clean Architecture dependency direction.

```mermaid
classDiagram
    class RecipeGateway {
        <<interface>>
        findById(recipeId)
    }
    class CachingRecipeGateway
    class TheMealDbGateway
    RecipeGateway <|.. CachingRecipeGateway
    RecipeGateway <|.. TheMealDbGateway
    CachingRecipeGateway --> RecipeGateway : delegates on cache miss
```

Offline regression checks are in `src/test/CachingRecipeGatewayTest.java`,
covering cache hits, exact expiry, LRU eviction, missing results, failure/retry,
invalid arguments, and concurrent callers. Run its `main` method in IntelliJ.

---

## Design Diagrams

### UML Class Diagram

#### UC3: Shopping List

![UC3 class diagram](docs/diagrams/uc3-class.png)

[PlantUML source](docs/diagrams/uc3-class.puml)

### Sequence Diagrams

#### UC3: Search Recipes by Name

![UC3 recipe search sequence](docs/diagrams/uc3-search-sequence.png)

[PlantUML source](docs/diagrams/uc3-search-sequence.puml)

#### UC3: Generate Shopping List and Confirm Quantity

![UC3 shopping list sequence](docs/diagrams/uc3-generate-sequence.png)

[PlantUML source](docs/diagrams/uc3-generate-sequence.puml)

---

## How to Run

### Prerequisites

- Java JDK 27
- IntelliJ IDEA (Community or Ultimate Edition)
- Git
- Internet connection for accessing TheMealDB API

### Getting Started

1. Make sure Java JDK 27, IntelliJ IDEA, and Git are installed.
2. Clone the repository using:
   ```bash
   git clone https://github.com/lydia0698/group_project.git
   ```
3. Open the cloned `group_project` folder in IntelliJ IDEA.
4. Go to **File → Project Structure → Project**.
   - Set **Project SDK** to JDK 27.
   - Set **Language level** to 27 or SDK default.
5. Under **Project Structure → Modules → Dependencies**, ensure the Module SDK is set to the Project SDK.
6. Add both JAR files under **File → Project Structure → Modules → Dependencies**:

   - `lib/json-20260814.jar`
   - `lib/flatlaf-3.6.jar`

   Select **+ → JARs or Directories**, choose both files, and click **Apply → OK**.

7. Make sure `resources/foodkeeper.json` is present in the project.
8. Open `src/Main.java` and click **Run** to launch the Smart Kitchen Assistant.

### Notes

- The application uses TheMealDB API to retrieve recipes, so an internet connection is required for recipe-related features.
- FoodKeeper data is stored locally in `resources/foodkeeper.json`.
- Pantry inventory is stored locally in
  `~/.smart-kitchen-assistant/pantry.json` and is restored when the application
  is restarted. Each computer user has a separate local pantry file.

---

## Known Limitations

### UC3: Shopping List

- Some recipe measurements are free-form text and require manual confirmation.
- Only compatible units are compared automatically. Conversions between mass and item counts, or between garlic cloves and whole bulbs, require user judgment.
- Shopping list calculations use recorded pantry quantities without excluding expired stock. Users should review expiration information separately.
- Marking an item as purchased does not add it to the pantry.
- Purchase checkmarks and manually confirmed recipe quantities are not saved between application sessions.
- Recipe searches and detail retrieval require an internet connection.

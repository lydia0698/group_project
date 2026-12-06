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

| Field | Description |
|---|---|
| **Name** | Track Ingredient Expiration Dates |
| **Primary Actor** | User |
| **Supporting Data Source** | USDA FoodKeeper |
| **Preconditions** | The application is running and the pantry contains ingredients. |
| **Trigger** | The user clicks the "Check Expiration" button. |
| **Success Outcome** | The system displays each ingredient's expiration date and status. |

**Main Success Scenario**

1. The user opens the Expiration Tracking page.
2. The user clicks **Check Expiration**.
3. The system retrieves ingredients from the pantry repository.
4. For ingredients with an explicit expiration date, the system uses that date.
5. For ingredients without an explicit expiration date, the system attempts to estimate one using FoodKeeper shelf-life data, storage condition, and the appropriate reference date.
6. The system compares expiration dates with the current date.
7. The system categorizes ingredients as **Expired**, **Expiring Soon**, **No Warning**, or **Unknown**.
8. The system displays the ingredients grouped by expiration status.

**Extensions**

- **5a.** Shelf-life information is unavailable → The ingredient is marked as Unknown.
- **5b.** A required storage or reference date is missing → The system cannot calculate an estimated expiration date.
- **7a.** An ingredient has an Unknown status → The user can manually enter an expiration date.
- **7b.** An ingredient is Expired → The user can click the trash-bin icon to delete it after confirmation.
- **7c.** The pantry is empty → The system displays a message indicating that no ingredients are available.
- **7d.** The user searches for an ingredient → The displayed results are filtered by ingredient name.

**Implementation Details**

- `TrackExpirationInteractor` performs the expiration calculations and determines statuses.
- `PantryRepository` provides access to stored pantry items.
- `ShelfLifeDataAccessInterface` abstracts shelf-life lookups.
- `FoodKeeperDataAccessObject` reads shelf-life information from the local `foodkeeper.json` resource.
- `ExpirationResult` contains the result values passed to the Presenter.
- `TrackExpirationPresenter` updates the ViewModel.
- `TrackExpirationView` displays expiration results and provides editing and deletion controls.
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

### UC4 — Track Ingredient Expiration Dates

#### UML Class Diagram

The following diagram illustrates the Clean Architecture
structure of UC4, including the View, Controller,
Interactor, Presenter, ViewModel, and data-access interfaces.

![UC4 Class Diagram](docs/diagrams/uc4-class.png)
[PlantUML source](docs/diagrams/TrackExpirationUMLClassDiagram.puml)

#### Sequence Diagram

The following sequence diagram shows how the application
checks ingredient expiration dates, retrieves pantry data,
estimates missing expiration dates using FoodKeeper,
and displays the results.

![UC4 Sequence Diagram](docs/diagrams/uc4-sequence.png)
[PlantUML source](docs/diagrams/TrackExpirationSequenceDiagram.puml)

---

## How to Run

### Prerequisites

Before running the application, make sure the following are installed:

- Java JDK 21 or later
- IntelliJ IDEA (Community or Ultimate Edition)
- Git
- Internet connection for retrieving recipes from TheMealDB API

### Getting Started

**1. Clone the repository**

Open a terminal and run:

```bash
git clone https://github.com/lydia0698/group_project.git
```

**2. Open the project in IntelliJ IDEA**

- Open IntelliJ IDEA.
- Select **File → Open**.
- Select the cloned `group_project` folder.
- Allow IntelliJ to load the project.

**3. Configure the Java SDK**

- Go to **File → Project Structure → Project**.
- Set **Project SDK** to JDK 21 or later.
- Set the language level to **SDK default**.
- Under **Modules → Dependencies**, make sure the Module SDK uses the Project SDK.

**4. Add the required libraries**

This application uses two external JAR libraries:

- `lib/json-20260814.jar` — JSON processing
- `lib/flatlaf-3.6.jar` — Swing UI styling

To configure these libraries:

1. Go to **File → Project Structure → Modules → Dependencies**.
2. Click **+ → JARs or Directories**.
3. Select both JAR files from the `lib` directory.
4. Make sure their dependency scope is **Compile**.
5. Click **Apply → OK**.

**5. Verify the FoodKeeper resource**

Make sure the following file exists:

```text
resources/foodkeeper.json
```

The application uses this local JSON file to estimate ingredient expiration dates when a user has not entered an explicit expiration date.

**6. Configure and run the application**

1. Open `src/Main.java`.
2. Click the green Run icon next to `main()`.
3. If necessary, go to **Run → Edit Configurations** and set the working directory to the root `group_project` folder.
4. Run `Main.main()`.

The Smart Kitchen Assistant desktop window should appear.

### Notes

- **Recipe API:** An internet connection is required for features that retrieve recipes from TheMealDB.
- **FoodKeeper:** Shelf-life estimates use the bundled `resources/foodkeeper.json` file. An internet connection is not required for these local lookups.
- **Pantry persistence:** Pantry inventory is saved locally to `~/.smart-kitchen-assistant/pantry.json` and restored when the application is restarted.
- **User-specific data:** Each computer user has a separate pantry data file.
- **Working directory:** When running the application from IntelliJ, use the project root directory so the FoodKeeper resource fallback path can be resolved.
- **Project libraries:** Both required JAR files are included in the repository's `lib` directory.

---

## Known Limitations

### UC3: Shopping List

- Some recipe measurements are free-form text and require manual confirmation.
- Only compatible units are compared automatically. Conversions between mass and item counts, or between garlic cloves and whole bulbs, require user judgment.
- Shopping list calculations use recorded pantry quantities without excluding expired stock. Users should review expiration information separately.
- Marking an item as purchased does not add it to the pantry.
- Purchase checkmarks and manually confirmed recipe quantities are not saved between application sessions.
- Recipe searches and detail retrieval require an internet connection.

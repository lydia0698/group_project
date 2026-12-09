# Smart Kitchen Assistant

## Team Information

### Team Members

- Yaxuan Yu
- Xinyi Lu
- Yudong Zhang
- Chong Lyu

---

## Project Description

### Domain

Smart Kitchen Assistant is a Java desktop application designed to help users manage their kitchen ingredients, plan meals, and organize grocery shopping.

You can add ingredients, update their quantities and expiration dates, and remove items you’ve used up. The app highlights ingredients that are close to expiring so you can use them first. If you have a dish in mind, you can search for a recipe by name. If you’re looking for ideas, the app uses an external recipe API to suggest meals based on what you have. Once you choose a recipe, you can generate a shopping list. The app also checks how much of each ingredient the recipe calls for and lists anything you’re missing or need more of.

The goal of Smart Kitchen Assistant is to make everyday cooking and grocery shopping easier, more organized, and more efficient.

---

## User Stories

### User Story 1: Manage Pantry Inventory

As a user, I want to add, edit, and remove ingredients from my pantry, so that I can keep track of what food I have at home.

### User Story 2: Find Recipes Based on Available Ingredients

As a user, I want to search for recipes based on the ingredients I already have, so that I can decide what to cook without buying unnecessary groceries.

### User Story 3: Generate a Shopping List

As a user, I want to generate a shopping list for a selected recipe so that I know which ingredients and quantities I still need to buy.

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
3. The user chooses an action to add, edit, or remove an ingredient.
4. The system displays the appropriate input fields or confirmation option.
5. The user enters or confirms the ingredient information.
6. The system updates the pantry inventory.
7. The system displays the updated inventory.

**Extensions**

- **5a.** The user cancels → The system returns without changes.
- **6a.** The entered information is invalid → The system displays an error message and allows the user to correct it.
- **6b.** The ingredient cannot be found → The system informs the user and leaves the inventory unchanged.

---

### Use Case 2: Find Recipes Based on Available Ingredients

| Field | Description |
|---|---|
| **Name** | Find Recipes Based on Available Ingredients |
| **Primary Actor** | User |
| **Supporting Actor** | TheMealDB API |
| **Preconditions** | The application is running, and the pantry contains at least one ingredient. |
| **Trigger** | The user selects one or more pantry ingredients and clicks Search Recipes. |
| **Success Outcome** | The system displays matching recipe cards, ranked by pantry ingredient match rate when multiple recipes are returned, and allows the user to view recipe details. |

**Main Success Scenario**

1. The user opens the recipe search interface.
2. The system loads the pantry inventory and displays distinct ingredient names as selectable options.
3. The user selects one or more ingredients and clicks Search Recipes.
4. The system validates the selection and sends a separate ingredient-search request to TheMealDB for each distinct selected ingredient, stopping early if no common recipes remain.
5. The system intersects the returned recipe IDs to retain only recipes containing all selected ingredients.
6. If multiple recipes match, the system retrieves their details, calculates the proportion of required ingredient names available in the pantry, and sorts the recipes by decreasing match rate.
7. The system displays the matching recipes as cards with recipe names and images.
8. The user selects a recipe card.
9. The system retrieves the recipe details and displays the ingredients, required measurements, and cooking instructions.

**Extensions**

- **2a.** The user refreshes the ingredient list → The system reloads the current pantry ingredients.
- **3a.** No ingredient is selected → The system asks the user to select at least one ingredient.
- **4a.** The ingredient search fails → The system displays an error message.
- **5a.** No common recipes are found → The system informs the user that no matching recipes were found.
- **6a.** Recipe details are unavailable during ranking → The system ranks those recipes last.
- **8a.** The user does not select a recipe → The system continues displaying the search results.
- **9a.** The selected recipe cannot be found or its details cannot be retrieved → The system clears the selected recipe details and displays an error message.

**Implementation Details**

- `SearchRecipesController` converts user selections into input data and calls the input boundary.
- `SearchRecipesInteractor` validates selections, intersects recipe IDs across ingredient searches, ranks results, and prepares recipe output data.
- `RecipeMatchCalculator` calculates the fraction of distinct required ingredient names present in the pantry with positive quantities. Matching ignores case and surrounding whitespace.
- `PantryRepository`, `RecipeIngredientSearchGateway`, and `RecipeGateway` abstract data access from the use case. `TheMealDbGateway` handles HTTP requests and JSON parsing.
- `SearchRecipesPresenter` maps use case output data to display data and updates `SearchRecipesViewModel` through `UiExecutor`.
- `SearchRecipesView` displays selectable ingredients, recipe cards, and recipe details. Ingredient searches use a `SwingWorker` to avoid blocking the Swing event dispatch thread.
- The interactor implements the input boundary and depends on the output boundary and data-access abstractions rather than concrete UI or API implementations, following the Clean Architecture dependency rule.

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
3. The system gets ingredients from the pantry repository.
4. The system attempts to estimate the expiration date using FoodKeeper shelf-life data, storage condition, and purchase date.
5. The system compares expiration dates with the current date.
6. The system categorizes ingredients as **Expired**, **Expiring Soon**, **No Warning**, or **Unknown**.
7. The system displays the ingredients grouped by expiration status.

**Extensions**

- **4a.** Shelf-life information is unavailable → The ingredient is marked as Unknown.
- **4b.** A required storage or reference date is missing → The system cannot calculate an estimated expiration date.
- **8a.** An ingredient has an Unknown status → The user can manually enter an expiration date.
- **8b.** An ingredient is Expired → The user can click the trash-bin icon to delete it after confirmation.
- **8c.** The pantry is empty → The system displays a message indicating that no ingredients are available.
- **8d.** The user searches for an ingredient → The displayed results are filtered by ingredient name.
  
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

The Smart Kitchen Assistant uses the following entities to represent pantry ingredients, recipes, shopping lists, and expiration information.

### PantryItem

Represents an ingredient stored in the user's pantry.

**Instance Variables:**
- `id: String` — Unique identifier for the ingredient.
- `name: String` — Name of the ingredient.
- `quantity: BigDecimal` — Amount currently available.
- `unit: String` — Unit of measurement.
- `expirationDate: LocalDate` — Expiration date, if provided.
- `storageCondition: StorageCondition` — Refrigerated or frozen storage.
- `storageStartDate: LocalDate` — Date the ingredient was placed in storage.
- `purchaseDate: LocalDate` — Date the ingredient was purchased.

**Relevant Methods:**
- `getId()`, `getName()`, `getQuantity()`, `getUnit()`, `getExpirationDate()` — Retrieve ingredient information.
- `setName()`, `setQuantity()`, `setUnit()`, `setExpirationDate()` — Update ingredient information.
- `getStorageCondition()`, `setStorageCondition()` — Retrieve or update storage conditions.
- `getStorageStartDate()`, `setStorageStartDate()` — Retrieve or update the storage start date.
- `getPurchaseDate()`, `setPurchaseDate()` — Retrieve or update the purchase date.

### Recipe

Represents a recipe containing ingredients and cooking instructions.

**Instance Variables:**
- `id: String` — Unique recipe identifier.
- `name: String` — Recipe name.
- `ingredients: List<RecipeIngredient>` — Ingredients required for the recipe.
- `instructions: String` — Cooking instructions.

**Relevant Methods:**
- `getId()` — Returns the recipe identifier.
- `getName()` — Returns the recipe name.
- `getIngredients()` — Returns the required ingredients.
- `getInstructions()` — Returns the cooking instructions.

### RecipeSummary

Stores basic recipe information used when displaying search results.

**Instance Variables:**
- `id: String` — Recipe identifier.
- `name: String` — Recipe name.
- `imageUrl: String` — URL of the recipe image.

**Relevant Methods:**
- `getId()` — Returns the recipe identifier.
- `getName()` — Returns the recipe name.
- `getImageUrl()` — Returns the recipe image URL.

### RecipeIngredient

Represents an ingredient required by a recipe.

**Instance Variables:**
- `name: String` — Ingredient name.
- `recipeAmount: String` — Original measurement provided by the recipe.

**Relevant Methods:**
- `getName()` — Returns the ingredient name.
- `getRecipeAmount()` — Returns the required measurement.

### IngredientQuantity

Represents an ingredient quantity and its unit. It also supports unit normalization and quantity comparison.

**Instance Variables:**
- `amount: BigDecimal` — Normalized numeric quantity.
- `unit: String` — Normalized measurement unit.

**Relevant Methods:**
- `getAmount()` — Returns the normalized amount.
- `getUnit()` — Returns the normalized unit.
- `canCompareTo(IngredientQuantity other)` — Checks whether two quantities use compatible units.
- `toString()` — Returns a readable quantity and unit.

### ShoppingListItem

Represents an ingredient that needs to be purchased or requires manual quantity review.

**Instance Variables:**
- `name: String` — Ingredient name.
- `requiredQuantity: IngredientQuantity` — Quantity required by the recipe.
- `availableQuantity: IngredientQuantity` — Quantity available in the pantry.
- `missingQuantity: IngredientQuantity` — Quantity that needs to be purchased.
- `recipeAmounts: List<String>` — Original recipe measurements.
- `pantryEmpty: boolean` — Whether the ingredient is missing from the pantry.
- `pantryQuantities: List<IngredientQuantity>` — Available pantry quantities used during review.
- `unitMismatch: boolean` — Whether the quantities use incompatible units.

**Relevant Methods:**
- `toBuy()` — Creates an item with a calculated missing quantity.
- `needsReview()` — Creates an item requiring manual quantity confirmation.
- `getName()`, `getRequiredQuantity()`, `getAvailableQuantity()`, `getMissingQuantity()` — Retrieve ingredient quantities.
- `getRecipeAmounts()`, `getPantryQuantities()` — Retrieve recipe and pantry measurements.
- `isPantryEmpty()` — Checks whether the ingredient is missing from the pantry.
- `hasUnitMismatch()` — Checks whether the units are incompatible.
- `requiresReview()` — Checks whether manual confirmation is needed.

### ShelfLifeEstimate

Represents an estimated shelf life used by the expiration tracking use case.

**Instance Variables:**
- `days: int` — Estimated shelf life in days.
- `dateBasis: DateBasis` — Reference date used to calculate expiration.

**Relevant Methods:**
- `getDays()` — Returns the estimated shelf life.
- `getDateBasis()` — Returns the reference date type.

**Nested Enum — DateBasis:**
- `PURCHASE_DATE` — Calculate expiration from the purchase date.
- `STORAGE_START_DATE` — Calculate expiration from the storage start date.

### StorageCondition

An enum representing the supported storage conditions for pantry ingredients.

**Enum Values:**
- `REFRIGERATION` — Ingredient is stored in a refrigerator.
- `FREEZING` — Ingredient is stored in a freezer.

This enum is used by `PantryItem` and the expiration tracking use case to select the appropriate shelf-life estimate.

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
gateway interfaces. The API supplies recipe data. Shopping-list shortages are
calculated by the application. Recipe features require an internet connection.
Searches with no matches and failed requests produce feedback in the interface.

**API Verification:** The team successfully tested TheMealDB API requests for searching recipes by ingredient, searching recipes by name, and retrieving recipe details by ID.

### USDA FoodKeeper — Local Shelf-Life Dataset

**Used by:** UC4 (Track Ingredient Expiration Dates).

**Source:** [USDA FoodKeeper JSON dataset](https://www.fsis.usda.gov/shared/data/EN/foodkeeper.json)

**Bundled file:** `resources/foodkeeper.json`

The FoodKeeper data is used in Use Case 4 (Track Ingredient Expiration Dates) to estimate expiration dates when users do not provide them manually. The program reads a local JSON file containing food storage recommendations and retrieves shelf-life information based on the ingredient name and storage condition (refrigerated or frozen). The system then calculates an estimated expiration date using the appropriate reference date and displays the ingredient's expiration status.

**Dataset Verification:** The application successfully loads the bundled USDA FoodKeeper JSON dataset and retrieves shelf-life estimates locally. No live API request is required during expiration checking.

---

## Design Patterns

Our Smart Kitchen Assistant uses several design patterns to improve code organization, maintainability, and extensibility.

### 1. Proxy Pattern — Recipe Caching

**Classes:** `RecipeGateway`, `TheMealDbGateway`, `CachingRecipeGateway`

We use the Proxy Pattern to reduce repeated API requests.

`CachingRecipeGateway` implements the same `RecipeGateway` interface as `TheMealDbGateway`.

When a recipe is requested, the proxy first checks its cache.

- **Cache hit:** Returns the cached recipe without calling the API.
- **Cache miss:** Calls `TheMealDbGateway` to retrieve the recipe and stores the result.

The cache stores up to 100 recipes. Each entry expires after 10 minutes.

This improves performance and reduces unnecessary network requests.

### 2. Observer Pattern — UI Updates

**Classes:** `TrackExpirationViewModel`, `TrackExpirationView`

We use the Observer Pattern to update the user interface when application data changes.

The `TrackExpirationViewModel` uses Java's `PropertyChangeSupport` to notify registered listeners.

When the Presenter updates expiration results, the ViewModel fires a property change event.

The View listens for these events and updates the displayed expiration information.

This allows the ViewModel to notify the View without directly controlling the UI.

### 3. Adapter Pattern — External Recipe API

**Classes:** `TheMealDbGateway`, `RecipeGateway`, `RecipeSearchGateway`, `RecipeIngredientSearchGateway`

We use an adapter-style design to connect our application to TheMealDB.

`TheMealDbGateway` communicates with the external API and converts its JSON responses into our application's entities, such as `Recipe`, `RecipeSummary`, and `RecipeIngredient`.

The use cases interact with gateway interfaces rather than handling HTTP requests or JSON directly.

This separates external API details from the business logic.

It also makes the application easier to test and allows the API implementation to be replaced without changing the use cases.

### 4. Builder Pattern — Application Setup

**Classes:** `AppBuilder`, `MainFrame`

We use a Builder-style approach to create and configure the Smart Kitchen Assistant application.

`AppBuilder` creates the components needed for each use case, including the Controllers, Presenters, Interactors, and ViewModels.

It also connects these components through their interfaces, following Clean Architecture.

Finally, it creates the `MainFrame`, adds the different use case views, and returns the completed application window.

**Benefits:**
- Keeps application setup in one place.
- Separates object creation from application functionality.
- Makes the code easier to organize and maintain.
- Simplifies the setup of dependencies between layers.

---

## Design Diagrams

### UML Class Diagram

#### UC2: Find Recipes Based on Available Ingredients

The following diagram shows the UC2 Clean Architecture structure, including the View, Controller, input and output boundaries, Interactor, Presenter, ViewModel, and recipe and pantry data-access interfaces.

![UC2 class diagram](docs/diagrams/uc2-class.svg)

[PlantUML source](docs/diagrams/uc2-class.puml)

#### UC3: Shopping List

![UC3 class diagram](docs/diagrams/uc3-class.png)

[PlantUML source](docs/diagrams/uc3-class.puml)

#### Manage Pantry: Clean Architecture

![Manage Pantry class diagram](docs/diagrams/manage-pantry-class.png)

[PlantUML source](docs/diagrams/manage-pantry-class.puml)

#### Manage Pantry: Complete Workflow

![Manage Pantry workflow diagram](docs/diagrams/manage-pantry-flow-control.png)

[PlantUML source](docs/diagrams/manage-pantry-flow-control.puml)

### Sequence Diagrams

#### UC2: Search Recipes by Pantry Ingredients

The following sequence diagram shows the main ingredient-search flow, including separate API requests, intersection of recipe IDs, ranking by match rate, and presentation of search results.

![UC2 recipe search sequence](docs/diagrams/uc2-sequence.svg)

[PlantUML source](docs/diagrams/uc2-sequence.puml)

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

### UC2: Recipe Search

- Recipe searches and detail retrieval require an internet connection and depend on TheMealDB availability and coverage.
- Multiple-ingredient searches only return recipes containing all selected ingredients; they do not return partial matches for the selected ingredients.
- Match rates compare ingredient names with positive pantry quantities, not the exact quantities required by a recipe. Expiration status is not considered in the ranking.
- Differences in ingredient naming, spelling, or synonyms may affect matching.
- Ranking multiple results requires additional API requests for recipe details, which may increase search time. Recipes with unavailable details are ranked last.

### UC3: Shopping List

- Some recipe measurements are free-form text and require manual confirmation.
- Only compatible units are compared automatically. Conversions between mass and item counts, or between garlic cloves and whole bulbs, require user judgment.
- Shopping list calculations use recorded pantry quantities without excluding expired stock. Users should review expiration information separately.
- Marking an item as purchased does not add it to the pantry.
- Purchase checkmarks and manually confirmed recipe quantities are not saved between application sessions.
- Recipe searches and detail retrieval require an internet connection.

### UC4: Track Expiration Dates

- Expiration date estimates depend on USDA FoodKeeper data. Ingredients not found in the dataset may have an Unknown status.
- Only refrigerated and frozen storage conditions are supported for automatic expiration date estimation.
- Ingredient name differences or missing storage information may prevent the system from finding an estimate.
- Estimated expiration dates are approximate. Actual freshness depends on storage conditions and food handling.
- Expiration statuses are calculated when users click **Check Expiration**. The system does not provide automatic expiration notifications.

package use_case.generate_shopping_list;

import entity.IngredientQuantity;
import entity.PantryItem;
import entity.Recipe;
import entity.RecipeIngredient;
import entity.ShoppingListItem;
import use_case.pantry.PantryRepository;
import use_case.recipe.RecipeGateway;
import use_case.track_expiration.ShelfLifeDataAccessInterface;
import use_case.track_expiration.ShelfLifeEstimate;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class GenerateShoppingListInteractor
        implements GenerateShoppingListInputBoundary {

    private final PantryRepository pantryRepository;
    private final RecipeGateway recipeGateway;
    private final GenerateShoppingListOutputBoundary presenter;
    private final ShelfLifeDataAccessInterface shelfLifeDataAccess;
    private final Clock clock;
    private final RecipeAmountParser amountParser =
            new RecipeAmountParser();

    // Compatibility constructor: checks stored expiration dates only.
    public GenerateShoppingListInteractor(
            PantryRepository pantryRepository,
            RecipeGateway recipeGateway,
            GenerateShoppingListOutputBoundary presenter) {

        this(
                pantryRepository,
                recipeGateway,
                presenter,
                null,
                Clock.systemDefaultZone());
    }

    public GenerateShoppingListInteractor(
            PantryRepository pantryRepository,
            RecipeGateway recipeGateway,
            GenerateShoppingListOutputBoundary presenter,
            ShelfLifeDataAccessInterface shelfLifeDataAccess) {

        this(
                pantryRepository,
                recipeGateway,
                presenter,
                Objects.requireNonNull(shelfLifeDataAccess),
                Clock.systemDefaultZone());
    }

    public GenerateShoppingListInteractor(
            PantryRepository pantryRepository,
            RecipeGateway recipeGateway,
            GenerateShoppingListOutputBoundary presenter,
            ShelfLifeDataAccessInterface shelfLifeDataAccess,
            Clock clock) {

        this.pantryRepository = pantryRepository;
        this.recipeGateway = recipeGateway;
        this.presenter = presenter;
        this.shelfLifeDataAccess = shelfLifeDataAccess;
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public void execute(GenerateShoppingListInputData inputData) {
        if (inputData == null || inputData.getRecipeId() == null
                || inputData.getRecipeId().isBlank()) {
            presenter.presentError("Please select a recipe.");
            return;
        }

        Recipe recipe;

        try {
            recipe = recipeGateway.findById(
                    inputData.getRecipeId().trim());
        } catch (IllegalStateException exception) {
            presenter.presentError(
                    "Unable to load the recipe. Please try again.");
            return;
        }

        if (recipe == null) {
            presenter.presentError("Recipe not found.");
            return;
        }

        Map<String, List<RecipeIngredient>> requiredByName =
                groupIngredients(recipe);

        if (requiredByName.isEmpty()) {
            presenter.presentError(
                    "Ingredient information is unavailable.");
            return;
        }

        Map<String, String> confirmedAmounts = new LinkedHashMap<>();

        for (Map.Entry<String, String> confirmation
                : inputData.getConfirmedAmounts().entrySet()) {

            String key = normalizeName(confirmation.getKey());
            String amount = confirmation.getValue().trim();

            if (!requiredByName.containsKey(key)) {
                presenter.presentError(
                        "The confirmed ingredient is not part of this recipe.");
                return;
            }

            if (amountParser.parse(amount).isEmpty()) {
                presenter.presentError(
                        "Enter a positive quantity with a supported unit for "
                                + confirmation.getKey() + ".");
                return;
            }

            if (confirmedAmounts.putIfAbsent(key, amount) != null) {
                presenter.presentError(
                        "Confirm each ingredient only once.");
                return;
            }
        }

        Map<String, List<IngredientQuantity>> stockByName =
                readPantry();

        List<ShoppingListItem> items = new ArrayList<>();

        for (Map.Entry<String, List<RecipeIngredient>> entry
                : requiredByName.entrySet()) {

            List<IngredientQuantity> stock =
                    stockByName.getOrDefault(
                            entry.getKey(), List.of());

            calculateItem(
                    entry.getValue(),
                    stock,
                    confirmedAmounts.get(entry.getKey()))
                    .ifPresent(items::add);
        }

        presenter.presentSuccess(
                new GenerateShoppingListOutputData(
                        recipe.getName(), items));
    }

    private Map<String, List<RecipeIngredient>> groupIngredients(
            Recipe recipe) {

        Map<String, List<RecipeIngredient>> groups =
                new LinkedHashMap<>();

        for (RecipeIngredient ingredient : recipe.getIngredients()) {
            String name = ingredient.getName();

            if (name != null && !name.isBlank()) {
                groups.computeIfAbsent(
                        normalizeName(name),
                        key -> new ArrayList<>()
                ).add(ingredient);
            }
        }

        return groups;
    }

    private Map<String, List<IngredientQuantity>> readPantry() {
        Map<String, List<IngredientQuantity>> stock =
                new LinkedHashMap<>();

        LocalDate today = LocalDate.now(clock);

        for (PantryItem item : pantryRepository.findAll()) {
            if (item.getQuantity().signum() <= 0) {
                continue;
            }

            LocalDate expirationDate =
                    resolveExpirationDate(item);

            if (expirationDate != null
                    && expirationDate.isBefore(today)) {
                continue;
            }

            IngredientQuantity quantity =
                    new IngredientQuantity(
                            item.getQuantity(),
                            item.getUnit());

            stock.computeIfAbsent(
                    normalizeName(item.getName()),
                    key -> new ArrayList<>()
            ).add(quantity);
        }

        return stock;
    }

    private LocalDate resolveExpirationDate(PantryItem item) {
        // An entered expiration date takes priority.
        if (item.getExpirationDate() != null) {
            return item.getExpirationDate();
        }

        if (shelfLifeDataAccess == null
                || item.getStorageCondition() == null) {
            return null;
        }

        Optional<ShelfLifeEstimate> estimate =
                shelfLifeDataAccess.getShelfLifeEstimate(
                        item.getName(),
                        item.getStorageCondition());

        if (estimate.isEmpty()) {
            return null;
        }

        ShelfLifeEstimate shelfLife = estimate.get();

        LocalDate referenceDate =
                shelfLife.getDateBasis()
                        == ShelfLifeEstimate.DateBasis.PURCHASE_DATE
                        ? item.getPurchaseDate()
                        : item.getStorageStartDate();

        return referenceDate == null
                ? null
                : referenceDate.plusDays(shelfLife.getDays());
    }

    private Optional<ShoppingListItem> calculateItem(
            List<RecipeIngredient> ingredients,
            List<IngredientQuantity> stock,
            String confirmedAmount) {

        if (confirmedAmount == null) {
            return calculateItem(ingredients, stock);
        }

        // The confirmation replaces the total requirement for this ingredient.
        RecipeIngredient confirmed = new RecipeIngredient(
                ingredients.get(0).getName(),
                confirmedAmount);

        return calculateItem(List.of(confirmed), stock);
    }

    private Optional<ShoppingListItem> calculateItem(
            List<RecipeIngredient> ingredients,
            List<IngredientQuantity> stock) {

        String name = ingredients.get(0).getName().trim();

        List<String> recipeAmounts = ingredients.stream()
                .map(ingredient ->
                        ingredient.getRecipeAmount() == null
                                ? "" : ingredient.getRecipeAmount())
                .toList();

        IngredientQuantity required = null;

        for (RecipeIngredient ingredient : ingredients) {
            Optional<IngredientQuantity> parsed =
                    amountParser.parse(
                            ingredient.getRecipeAmount());

            if (parsed.isEmpty()) {
                return Optional.of(
                        ShoppingListItem.needsReview(
                                name, recipeAmounts, stock, false));
            }

            IngredientQuantity quantity = parsed.get();

            if (required == null) {
                required = quantity;
            } else if (required.canCompareTo(quantity)) {
                required = new IngredientQuantity(
                        required.getAmount().add(
                                quantity.getAmount()),
                        required.getUnit());
            } else {
                return Optional.of(
                        ShoppingListItem.needsReview(
                                name, recipeAmounts, stock, true));
            }
        }

        BigDecimal available = BigDecimal.ZERO;
        boolean hasOtherUnits = false;

        for (IngredientQuantity quantity : stock) {
            if (required.canCompareTo(quantity)) {
                available = available.add(quantity.getAmount());
            } else {
                hasOtherUnits = true;
            }
        }

        BigDecimal missing =
                required.getAmount().subtract(available);

        // Ignore extremely small differences caused by fraction rounding.
        BigDecimal roundingTolerance = required.getAmount()
                .scaleByPowerOfTen(-30);

        if (missing.signum() <= 0
                || missing.compareTo(roundingTolerance) <= 0) {
            return Optional.empty();
        }

        if (hasOtherUnits) {
            return Optional.of(
                    ShoppingListItem.needsReview(
                            name, recipeAmounts, stock, true));
        }

        IngredientQuantity missingQuantity =
                new IngredientQuantity(
                        missing, required.getUnit());

        IngredientQuantity availableQuantity =
                new IngredientQuantity(
                        available, required.getUnit());

        return Optional.of(
                ShoppingListItem.toBuy(
                        name,
                        required,
                        availableQuantity,
                        missingQuantity));
    }

    private String normalizeName(String name) {
        String normalized = name.trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ");

        int lastSpace = normalized.lastIndexOf(' ');
        String lastWord = normalized.substring(lastSpace + 1);

        String singular = switch (lastWord) {
            case "tomatoes" -> "tomato";
            case "potatoes" -> "potato";
            case "onions" -> "onion";
            case "carrots" -> "carrot";
            case "eggs" -> "egg";
            case "lemons" -> "lemon";
            case "limes" -> "lime";
            case "mushrooms" -> "mushroom";
            case "peppers" -> "pepper";
            case "cucumbers" -> "cucumber";
            case "cloves" -> "clove";
            case "breasts" -> "breast";
            case "thighs" -> "thigh";
            case "leaves" -> "leaf";
            default -> lastWord;
        };

        return normalized.substring(0, lastSpace + 1)
                + singular;
    }
}

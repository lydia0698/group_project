package use_case.generate_shopping_list;

import entity.IngredientQuantity;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.math.MathContext;

public class RecipeAmountParser {

    private static final Set<String> SUPPORTED_UNITS = Set.of(
            "g", "ml", "pcs", "cup", "tsp", "clove");

    private static final Pattern AMOUNT_PATTERN = Pattern.compile(
            "^(\\d+\\s+\\d+/\\d+|\\d+/\\d+|\\d+(?:\\.\\d+)?|\\.\\d+)"
                    + "\\s*([a-z]+)?(.*)$");

    private static final String PREPARATION =
            "(?:(?:finely|roughly|thinly|thickly|freshly|coarsely)\\s+)?"
                    + "(?:chopped|minced|sliced|diced|grated|crushed|peeled|"
                    + "dried|ground|shredded|cubed|halved|quartered|"
                    + "beaten|mashed|torn|trimmed|hot|boiling|raw|boneless|skinless)";

    private static final Pattern PREPARATION_PATTERN = Pattern.compile(
            PREPARATION
                    + "(?:(?:\\s*,\\s*(?:and\\s+)?|\\s+and\\s+|\\s+)"
                    + PREPARATION + ")*");

    private static final Pattern PREPARATION_BEFORE_UNIT =
            Pattern.compile(
                    "^(\\d+\\s+\\d+/\\d+|\\d+/\\d+|\\d+(?:\\.\\d+)?|\\.\\d+)"
                            + "\\s+(" + PREPARATION
                            + ")\\s+([a-z]+)(.*)$");

    public Optional<IngredientQuantity> parse(String recipeAmount) {
        if (recipeAmount == null || recipeAmount.isBlank()) {
            return Optional.empty();
        }

        String text = normalize(recipeAmount);
        Matcher matcher = AMOUNT_PATTERN.matcher(text);

        if (!matcher.matches()) {
            return Optional.empty();
        }

        String amountText = matcher.group(1);
        String unit = matcher.group(2);
        String preparation = matcher.group(3).trim();

        // Handle formats such as "5 chopped cloves".
        Matcher beforeUnit =
                PREPARATION_BEFORE_UNIT.matcher(text);

        if (beforeUnit.matches()) {
            amountText = beforeUnit.group(1);
            unit = beforeUnit.group(3);

            preparation = (
                    beforeUnit.group(2)
                            + " "
                            + beforeUnit.group(4)
            ).trim();
        }

        if (preparation.startsWith(",")) {
            preparation = preparation.substring(1).trim();

            if (preparation.isEmpty()) {
                return Optional.empty();
            }
        }

        if (unit == null) {
            // Preserve support for a plain whole-number piece count.
            if (!amountText.matches("\\d+")
                    || !preparation.isEmpty()) {
                return Optional.empty();
            }

            unit = "pcs";
        }

        // Standardise alternative spoon abbreviations.
        unit = switch (unit) {
            case "tblsp", "tbls", "tbsps" -> "tbsp";
            case "tsps" -> "tsp";
            default -> unit;
        };

        // Unknown descriptions still require user confirmation.
        if (!preparation.isEmpty()
                && !PREPARATION_PATTERN
                .matcher(preparation)
                .matches()) {

            return Optional.empty();
        }

        try {
            BigDecimal amount = parseAmount(amountText);

            if (amount.signum() <= 0) {
                return Optional.empty();
            }

            IngredientQuantity quantity =
                    new IngredientQuantity(amount, unit);

            return SUPPORTED_UNITS.contains(quantity.getUnit())
                    ? Optional.of(quantity)
                    : Optional.empty();

        } catch (IllegalArgumentException | ArithmeticException exception) {
            return Optional.empty();
        }
    }

    private String normalize(String text) {
        return text.toLowerCase(Locale.ROOT)
                .replace('\u00a0', ' ')
                .replace("½", " 1/2")
                .replace("¼", " 1/4")
                .replace("¾", " 3/4")
                .replaceAll("\\s*/\\s*", "/")
                .replaceAll("\\s+", " ")
                .trim()
                .replaceFirst(
                        "^(\\d+)\\s+and\\s+(\\d+/\\d+)(?=\\s|[a-z])",
                        "$1 $2");
    }

    private BigDecimal parseAmount(String amountText) {
        String[] parts = amountText.split("\\s+");
        String number = parts[parts.length - 1];

        BigDecimal amount;

        if (number.contains("/")) {
            String[] fraction = number.split("/");

            // Calculate fractions with 34 significant digits.
            amount = new BigDecimal(fraction[0])
                    .divide(
                            new BigDecimal(fraction[1]),
                            MathContext.DECIMAL128);
        } else {
            amount = new BigDecimal(number);
        }

        if (parts.length == 2) {
            amount = amount.add(new BigDecimal(parts[0]));
        }

        return amount;
    }
}

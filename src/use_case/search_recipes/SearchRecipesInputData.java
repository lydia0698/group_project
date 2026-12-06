package use_case.search_recipes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record SearchRecipesInputData(List<String> ingredients) {

    public SearchRecipesInputData {
        if (ingredients != null) {
            ingredients = Collections.unmodifiableList(
                    new ArrayList<>(ingredients));
        }
    }
}

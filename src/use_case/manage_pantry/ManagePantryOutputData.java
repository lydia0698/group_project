
package use_case.manage_pantry;

import java.util.List;

public class ManagePantryOutputData {

    private final String message;
    private final List<ManagePantryItemOutputData> items;

    public ManagePantryOutputData(
            String message,
            List<ManagePantryItemOutputData> items) {
        this.message = message;
        this.items = List.copyOf(items);
    }

    public String getMessage() {
        return message;
    }

    public List<ManagePantryItemOutputData> getItems() {
        return items;
    }
}

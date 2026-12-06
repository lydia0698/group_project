package use_case.manage_pantry;

import entity.PantryItem;
import entity.StorageCondition;
import use_case.pantry.PantryRepository;

import java.util.List;
import java.time.LocalDate;

public class ManagePantryInteractor implements ManagePantryInputBoundary {

    private final PantryRepository repository;
    private final ManagePantryOutputBoundary presenter;

    public ManagePantryInteractor(
            PantryRepository repository,
            ManagePantryOutputBoundary presenter) {
        this.repository = repository;
        this.presenter = presenter;
    }

    @Override
    public void addItem(ManagePantryInputData inputData) {
        try {
            if (repository.findById(inputData.getId()) != null) {
                presenter.presentError("Item ID already exists");
                return;
            }

            PantryItem item = new PantryItem(
                    inputData.getId(),
                    inputData.getName(),
                    inputData.getQuantity(),
                    inputData.getUnit(),
                    inputData.getExpirationDate()
            );

            item.setStorageCondition(
                    parseStorageCondition(inputData.getStorageCondition()));

            item.setPurchaseDate(
                    inputData.getPurchaseDate());

            item.setStorageStartDate(
                    inputData.getStorageStartDate());

            repository.save(item);
            presentInventory("Item added successfully");

        } catch (IllegalArgumentException e) {
            presenter.presentError(e.getMessage());
        }
    }

    @Override
    public void updateItem(ManagePantryInputData inputData) {
        try {
            PantryItem existing =
                    repository.findById(inputData.getId());

            if (existing == null) {
                presenter.presentError("Item not found");
                return;
            }

            LocalDate expirationDate = inputData.getExpirationDate();

            if (expirationDate == null) {
                expirationDate = existing.getExpirationDate();
            }

            PantryItem updated = new PantryItem(
                    existing.getId(),
                    inputData.getName(),
                    inputData.getQuantity(),
                    inputData.getUnit(),
                    expirationDate
            );

            if (inputData.getStorageCondition() != null
                    && inputData.getPurchaseDate() != null) {

                // Apply newly entered pantry information.
                updated.setStorageCondition(
                        parseStorageCondition(inputData.getStorageCondition()));

                updated.setPurchaseDate(
                        inputData.getPurchaseDate());

                updated.setStorageStartDate(
                        inputData.getStorageStartDate());

            } else {

                // Preserve storage information for older callers.
                updated.setStorageCondition(
                        existing.getStorageCondition());

                updated.setPurchaseDate(
                        existing.getPurchaseDate());

                updated.setStorageStartDate(
                        existing.getStorageStartDate());
            }

            repository.save(updated);
            presentInventory("Item updated successfully");

        } catch (IllegalArgumentException e) {
            presenter.presentError(e.getMessage());
        }
    }

    @Override
    public void removeItem(String itemId) {
        if (repository.findById(itemId) == null) {
            presenter.presentError("Item not found");
            return;
        }

        repository.deleteById(itemId);
        presentInventory("Item removed successfully");
    }

    @Override
    public void listItems() {
        presentInventory("Current pantry inventory");
    }

    private void presentInventory(String message) {
        List<ManagePantryItemOutputData> items = repository.findAll().stream()
                .map(this::toOutputData)
                .toList();

        ManagePantryOutputData outputData =
                new ManagePantryOutputData(message, items);

        presenter.presentSuccess(outputData);
    }

    private StorageCondition parseStorageCondition(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return StorageCondition.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Unsupported storage condition: " + value,
                    exception);
        }
    }

    private ManagePantryItemOutputData toOutputData(PantryItem item) {
        return new ManagePantryItemOutputData(
                item.getId(),
                item.getName(),
                item.getQuantity(),
                item.getUnit(),
                item.getExpirationDate(),
                item.getStorageCondition() == null
                        ? null
                        : item.getStorageCondition().name(),
                item.getPurchaseDate(),
                item.getStorageStartDate());
    }
}

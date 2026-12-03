package data_access;

import entity.PantryItem;
import entity.StorageCondition;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.pantry.PantryRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Pantry repository persisted as JSON in the current user's data directory. */
public class JsonPantryRepository implements PantryRepository {

    private static final int FORMAT_VERSION = 1;
    private static final String DATA_DIRECTORY = ".smart-kitchen-assistant";
    private static final String FILE_NAME = "pantry.json";

    private final Path pantryFile;
    private final Map<String, PantryItem> items = new LinkedHashMap<>();

    public JsonPantryRepository() {
        this(defaultFile());
    }

    /** Allows tests or alternate launchers to supply an isolated data file. */
    public JsonPantryRepository(Path pantryFile) {
        this.pantryFile = Objects.requireNonNull(
                pantryFile, "Pantry file is required").toAbsolutePath();
        load();
    }

    @Override
    public synchronized List<PantryItem> findAll() {
        return new ArrayList<>(items.values());
    }

    @Override
    public synchronized PantryItem findById(String id) {
        return items.get(id);
    }

    @Override
    public synchronized void save(PantryItem item) {
        Objects.requireNonNull(item, "Pantry item is required");
        Map<String, PantryItem> updated = new LinkedHashMap<>(items);
        updated.put(item.getId(), item);
        persist(updated);
        replaceItems(updated);
    }

    @Override
    public synchronized void deleteById(String id) {
        if (!items.containsKey(id)) {
            return;
        }
        Map<String, PantryItem> updated = new LinkedHashMap<>(items);
        updated.remove(id);
        persist(updated);
        replaceItems(updated);
    }

    private static Path defaultFile() {
        return Path.of(
                System.getProperty("user.home"),
                DATA_DIRECTORY,
                FILE_NAME);
    }

    private void load() {
        if (!Files.exists(pantryFile)) {
            return;
        }

        try {
            String json = Files.readString(
                    pantryFile, StandardCharsets.UTF_8);
            JSONObject root = new JSONObject(json);
            int version = root.optInt("version", FORMAT_VERSION);
            if (version != FORMAT_VERSION) {
                throw new IllegalStateException(
                        "Unsupported pantry data version: " + version);
            }

            JSONArray storedItems = root.getJSONArray("items");
            for (int index = 0; index < storedItems.length(); index++) {
                PantryItem item = fromJson(storedItems.getJSONObject(index));
                if (items.put(item.getId(), item) != null) {
                    throw new IllegalStateException(
                            "Duplicate pantry item ID in " + pantryFile);
                }
            }
        } catch (IOException | RuntimeException exception) {
            items.clear();
            throw new IllegalStateException(
                    "Unable to load pantry data from " + pantryFile,
                    exception);
        }
    }

    private void persist(Map<String, PantryItem> itemsToWrite) {
        JSONObject root = new JSONObject();
        root.put("version", FORMAT_VERSION);

        JSONArray storedItems = new JSONArray();
        for (PantryItem item : itemsToWrite.values()) {
            storedItems.put(toJson(item));
        }
        root.put("items", storedItems);

        Path parent = pantryFile.getParent();
        Path temporaryFile = parent.resolve(FILE_NAME + ".tmp");

        try {
            Files.createDirectories(parent);
            Files.writeString(
                    temporaryFile,
                    root.toString(2),
                    StandardCharsets.UTF_8);
            moveIntoPlace(temporaryFile);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to save pantry data to " + pantryFile,
                    exception);
        }
    }

    private void moveIntoPlace(Path temporaryFile) throws IOException {
        try {
            Files.move(
                    temporaryFile,
                    pantryFile,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(
                    temporaryFile,
                    pantryFile,
                    StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void replaceItems(Map<String, PantryItem> replacement) {
        items.clear();
        items.putAll(replacement);
    }

    private static JSONObject toJson(PantryItem item) {
        JSONObject json = new JSONObject();
        json.put("id", item.getId());
        json.put("name", item.getName());
        json.put("quantity", item.getQuantity().toPlainString());
        json.put("unit", item.getUnit());
        putNullable(json, "expirationDate", item.getExpirationDate());
        putNullable(json, "storageCondition", item.getStorageCondition());
        putNullable(json, "storageStartDate", item.getStorageStartDate());
        putNullable(json, "purchaseDate", item.getPurchaseDate());
        return json;
    }

    private static PantryItem fromJson(JSONObject json) {
        PantryItem item = new PantryItem(
                json.getString("id"),
                json.getString("name"),
                new BigDecimal(json.getString("quantity")),
                json.getString("unit"),
                readDate(json, "expirationDate"));

        String storageCondition = readNullableString(
                json, "storageCondition");
        if (storageCondition != null) {
            item.setStorageCondition(
                    StorageCondition.valueOf(storageCondition));
        }
        item.setStorageStartDate(readDate(json, "storageStartDate"));
        item.setPurchaseDate(readDate(json, "purchaseDate"));
        return item;
    }

    private static void putNullable(JSONObject json,
                                    String key,
                                    Object value) {
        json.put(key, value == null ? JSONObject.NULL : value.toString());
    }

    private static LocalDate readDate(JSONObject json, String key) {
        String value = readNullableString(json, key);
        return value == null ? null : LocalDate.parse(value);
    }

    private static String readNullableString(JSONObject json, String key) {
        if (!json.has(key) || json.isNull(key)) {
            return null;
        }
        return json.getString(key);
    }
}

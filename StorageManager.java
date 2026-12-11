import java.io.*;
import java.util.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

// Reads and writes inventory data, exports readable CSV files, and imports CSV files.
public class StorageManager {

    // Location used to save and load inventory data.
    private final Path saveFilePath;

    // Sets the file used for saved inventory.
    public StorageManager(String filename) {
        this.saveFilePath = Paths.get(filename);
    }

    // Holds categories, items, and checkout history for saving.
    public static class InventoryLists implements Serializable {

        private static final long serialVersionUID = 1L;

        // All category names in the inventory.
        private Set<String> categories;
        // Items indexed by their IDs.
        private Map<String, InventoryItems> items;
        // All checkout records, including completed returns.
        private List<CheckoutRecord> checkouthistory;

        // Creates a saved inventory data bundle.
        public InventoryLists(Set<String> categories,
                Map<String, InventoryItems> items, List<CheckoutRecord> checkouthistory) {
            this.categories = categories;
            this.items = items;
            this.checkouthistory = checkouthistory;
        }

        // Returns the saved categories.
        public Set<String> getcategories() {
            return this.categories;
        }

        // Returns the saved items by ID.
        public Map<String, InventoryItems> getitems() {
            return this.items;
        }

        // Returns all saved checkout records.
        public List<CheckoutRecord> getcheckouthistory() {
            return this.checkouthistory;
        }

    }

    // Reads item rows from a CSV file.
    public InventoryLists importCSV(Path csvPath) {
        try {
            Map<String, InventoryItems> CSVimported = new HashMap<>();
            Set<String> CSVcategories = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
            // Stop early when the user gives a path that does not exist.
            if (!Files.exists(csvPath)) {
                throw new IllegalArgumentException("Files not found");
            }
            // Read the file as text; row zero is the column header.
            List<String> lines = Files.readAllLines(csvPath);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                // Ignore blank lines in the file.
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {

                    // Each data row must contain ID, name, category, and quantity.
                    String[] columns = line.split(",", -1);
                    if (columns.length != 4) {
                        throw new IllegalArgumentException("Invalid number of rows");

                    }

                    String itemID = columns[0].trim();
                    String itemName = columns[1].trim();
                    String category = columns[2].trim();
                    long quantity = Long.parseLong(columns[3].trim());

                    InventoryItems entry = new InventoryItems(itemID, itemName, category, quantity);

                    CSVimported.put(itemID, entry);
                    CSVcategories.add(category);

                } catch (IllegalArgumentException e) {
                    // Skip malformed rows and continue reading the rest of the file.
                    System.out.println("invalid csv input");
                    continue;
                }
            }
            return new InventoryLists(CSVcategories, CSVimported, new ArrayList<>());
        } catch (IOException e) {
            throw new RuntimeException("Can't read CSV: " + e.getMessage(), e);
        }
    }

    // Saves inventory data and refreshes the readable CSV exports.
    public void savedata(InventoryLists data) throws IOException {
        // Create the parent folder when the save path includes one.
        Path parent = saveFilePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);

        }
        // Write the complete inventory object and close the file afterward.
        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(Files.newOutputStream(saveFilePath)))) {
            out.writeObject(data);

        }
        writeReadableExports(data);
    }

    private void writeReadableExports(InventoryLists data) throws IOException {
        ensureChangeLog();

        List<String[]> categoryRows = new ArrayList<>();
        for (String category : data.getcategories()) {
            categoryRows.add(new String[] { category });
        }
        writeCsv(saveFilePath.resolveSibling("inventory-categories.csv"),
                new String[] { "category" }, categoryRows);

        List<InventoryItems> sortedItems = new ArrayList<>(data.getitems().values());
        sortedItems.sort(Comparator.comparing(InventoryItems::getitemid));
        List<String[]> itemRows = new ArrayList<>();
        for (InventoryItems item : sortedItems) {
            itemRows.add(new String[] {
                    item.getitemid(),
                    item.getitemname(),
                    item.getcategory(),
                    Long.toString(item.getonhandquantity()),
                    Long.toString(item.gettotalquantity())
            });
        }
        writeCsv(saveFilePath.resolveSibling("inventory-items.csv"),
                new String[] { "item_id", "item_name", "category", "on_hand_quantity", "total_quantity" },
                itemRows);

        List<String[]> checkoutRows = new ArrayList<>();
        for (CheckoutRecord record : data.getcheckouthistory()) {
            checkoutRows.add(new String[] {
                    record.getcheckoutid(),
                    record.getitemid(),
                    record.getitemname(),
                    record.getborrowername(),
                    record.getcheckoutdate().toString(),
                    Long.toString(record.getquantitycheckedout()),
                    record.returndate() == null ? "" : record.returndate().toString(),
                    Long.toString(record.getquantityreturned()),
                    Boolean.toString(record.isreturned())
            });
        }
        writeCsv(saveFilePath.resolveSibling("checkout-history.csv"),
                new String[] { "checkout_id", "item_id", "item_name", "borrower", "checkout_date",
                        "quantity_checked_out", "return_date", "quantity_returned", "returned" },
                checkoutRows);
    }

    public void logInventoryChange(String action, String itemId, String itemName,
            String category, String quantity, String reference, String details) throws IOException {
        Path changeLogPath = saveFilePath.resolveSibling("inventory-changes.csv");
        ensureChangeLog();
        try (BufferedWriter writer = Files.newBufferedWriter(changeLogPath, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            writeCsvRow(writer, new String[] {
                    LocalDateTime.now().toString(), action, itemId, itemName,
                    category, quantity, reference, details
            });
        }
    }

    private void ensureChangeLog() throws IOException {
        Path changeLogPath = saveFilePath.resolveSibling("inventory-changes.csv");
        if (!Files.exists(changeLogPath) || Files.size(changeLogPath) == 0) {
            try (BufferedWriter writer = Files.newBufferedWriter(changeLogPath, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                writeCsvRow(writer, new String[] {
                        "timestamp", "action", "item_id", "item_name", "category",
                        "quantity", "reference", "details"
                });
            }
        }
    }

    private void writeCsv(Path path, String[] headers, List<String[]> rows) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writeCsvRow(writer, headers);
            for (String[] row : rows) {
                writeCsvRow(writer, row);
            }
        }
    }

    private void writeCsvRow(BufferedWriter writer, String[] values) throws IOException {
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                writer.write(',');
            }
            writer.write('"');
            writer.write((values[i] == null ? "" : values[i]).replace("\"", "\"\""));
            writer.write('"');
        }
        writer.newLine();
    }

    // Loads saved inventory data or creates an empty inventory.
    public InventoryLists loaddata() {
        InventoryLists inventory;
        if (!Files.exists(saveFilePath)) {
            inventory = new InventoryLists(new TreeSet<>(String.CASE_INSENSITIVE_ORDER),
                    new HashMap<>(), new ArrayList<>());
        } else {
            try (ObjectInputStream input = new ObjectInputStream(
                    Files.newInputStream(saveFilePath))) {
                Object data = input.readObject();

                if (!(data instanceof InventoryLists)) {
                    throw new IOException("Unexpected inventory data format");
                }

                inventory = (InventoryLists) data;
            } catch (IOException | ClassNotFoundException e) {
                throw new RuntimeException("Can't load file: " + e.getMessage(), e);
            }

        }
        try {
            writeReadableExports(inventory);
        } catch (IOException e) {
            throw new RuntimeException("Unable to write CSV exports", e);
        }
        return inventory;

    }
}
import java.util.Map;
import java.time.LocalDateTime;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.List;
import java.util.ArrayList;
import java.util.UUID;

// Applies inventory actions and saves changes.
public class InventoryServices {
    // Handles file operations for this service.
    private final StorageManager storage;
    // Category names currently available for items.
    private Set<String> categories;
    // Items currently in the inventory, indexed by item ID.
    private Map<String, InventoryItems> items;
    // Checkout records used for returns and checkout history.
    private List<CheckoutRecord> checkouthistory;

    // Writes the current inventory state to storage.
    private void save(Set<String> categories,
            Map<String, InventoryItems> items,
            List<CheckoutRecord> checkouthistory) {
        // Bundle the current collections into one object for storage.
        StorageManager.InventoryLists inventorylists = new StorageManager.InventoryLists(categories,
                items, checkouthistory);

        try {
            storage.savedata(inventorylists);
        } catch (IOException e) {
            // Turn file write failures into a clear application error.
            throw new RuntimeException("Unable to save inventory", e);
        }
    }

    private void logChange(String action, String itemId, String itemName,
            String category, String quantity, String reference, String details) {
        try {
            storage.logInventoryChange(action, itemId, itemName, category,
                    quantity, reference, details);
        } catch (IOException e) {
            throw new RuntimeException("Unable to record inventory change", e);
        }
    }

    // Loads the saved inventory when the service starts.
    public InventoryServices(StorageManager storage) {
        this.storage = storage;

        // Restore all inventory collections from the saved data file.
        StorageManager.InventoryLists dataloaded = storage.loaddata();
        this.categories = dataloaded.getcategories();
        this.items = dataloaded.getitems();
        this.checkouthistory = dataloaded.getcheckouthistory();
    }

    // Adds a category if it does not already exist.
    public void addcategory(String categoryname) {
        // Add only category names that are not already stored.
        if (!categories.contains(categoryname)) {
            this.categories.add(categoryname);
            System.out.println(categoryname + " added.");
            save(categories, items, checkouthistory);
            logChange("CATEGORY_ADDED", "", "", categoryname, "", "", "");
        } else {
            System.out.println("Category already exists");
        }
    }

    // Adds a new item when its ID and category are valid.
    public void additem(String itemID, String itemname,
            String Category, long quantity) {
        // Report duplicate IDs or categories that have not been added.
        if (items.containsKey(itemID)) {
            System.out.println("Item key already exists");
        } else if (!categories.contains(Category)) {
            System.out.println("Category doesn't exist");
        }
        // Store and save the item only when its ID and category are valid.
        if (!items.containsKey(itemID) && categories.contains(Category)) {
            items.put(itemID, new InventoryItems(itemID, itemname, Category, quantity));
            save(categories, items, checkouthistory);
            logChange("ITEM_ADDED", itemID, itemname, Category,
                    Long.toString(quantity), "", "");
        }
    }

    // Imports CSV items, merges them into inventory, and saves the result.
    public void importcsv(String filename) {
        // Remove extra spaces and optional quotes around a pasted file path.
        String cleanedFilename = filename.trim();
        if (cleanedFilename.startsWith("\"") && cleanedFilename.endsWith("\"")) {
            cleanedFilename = cleanedFilename.substring(1, cleanedFilename.length() - 1);
        }
        StorageManager.InventoryLists imported = storage.importCSV(Paths.get(cleanedFilename));
        List<String> importedCategories = new ArrayList<>();
        for (String category : imported.getcategories()) {
            if (categories.add(category)) {
                importedCategories.add(category);
            }
        }
        List<InventoryItems> importedItems = new ArrayList<>(imported.getitems().values());
        items.putAll(imported.getitems());
        save(categories, items, checkouthistory);
        for (String category : importedCategories) {
            logChange("CATEGORY_IMPORTED", "", "", category, "", cleanedFilename, "");
        }
        for (InventoryItems item : importedItems) {
            logChange("ITEM_IMPORTED", item.getitemid(), item.getitemname(),
                    item.getcategory(), Long.toString(item.getonhandquantity()),
                    cleanedFilename, "");
        }
    }

    // Reduces available stock and saves the checkout change.
    public String checkedoutitem(String itemid, String borrowername,
            int quantity, LocalDateTime date) {
        InventoryItems item = items.get(itemid);
        // Make sure the item exists and enough units are available.
        if (item == null) {
            throw new IllegalArgumentException("Item not found");
        }
        if (quantity <= 0 || quantity > item.getonhandquantity()) {
            throw new IllegalArgumentException("Invalid quantity or not enough stock");
        }

        // Give this checkout a unique ID so the user can return it later.
        String checkoutId = UUID.randomUUID().toString();
        CheckoutRecord record = new CheckoutRecord(checkoutId, item.getitemid(),
                item.getitemname(), borrowername, quantity, date);
        // Update available stock, record the checkout, and save both changes.
        item.onhandborrowed(quantity);
        checkouthistory.add(record);
        save(categories, items, checkouthistory);
        logChange("ITEM_CHECKED_OUT", item.getitemid(), item.getitemname(), item.getcategory(),
                Integer.toString(quantity), checkoutId, "borrower=" + borrowername);
        return checkoutId;
    }

    // Updates a checkout record and restores returned stock.
    public void returneditem(
            String checkoutId,
            int quantityReturned,
            LocalDateTime returnDate) {
        // Find the record by the ID shown when the item was checked out.
        for (CheckoutRecord record : checkouthistory) {
            if (record.getcheckoutid().equals(checkoutId)) {
                // Update the record and restore the matching item's stock.
                InventoryItems item = items.get(record.getitemid());
                String category = item == null ? "" : item.getcategory();
                record.recordofreturn(quantityReturned, returnDate);
                save(categories, items, checkouthistory);

                if (item != null) {
                    item.returnborrowed(quantityReturned);
                    save(categories, items, checkouthistory);
                }
                logChange("ITEM_RETURNED", record.getitemid(), record.getitemname(), category,
                        Integer.toString(quantityReturned), checkoutId,
                        "borrower=" + record.getborrowername());
                return;
            }
        }
        throw new IllegalArgumentException("Checkout record not found");
    }

    // Removes an item and saves the updated inventory.
    public void removeItem(String itemId) {
        InventoryItems removedItem = items.remove(itemId);
        save(categories, items, checkouthistory);
        if (removedItem != null) {
            logChange("ITEM_REMOVED", removedItem.getitemid(), removedItem.getitemname(),
                    removedItem.getcategory(), Long.toString(removedItem.gettotalquantity()), "", "");
        }
    }

    // Returns all inventory items.
    public List<InventoryItems> getAllItems() {
        return new ArrayList<>(items.values());
    }

    // Returns all inventory categories.
    public Set<String> getCategories() {
        return categories;
    }

    // Returns checkouts that still have items outstanding.
    public List<CheckoutRecord> getActiveCheckouts() {
        List<CheckoutRecord> active = new ArrayList<>();

        for (CheckoutRecord record : checkouthistory) {
            if (!record.isreturned()) {
                active.add(record);
            }
        }

        return active;
    }

    // Returns the full checkout history.
    public List<CheckoutRecord> getAllCheckouts() {
        return new ArrayList<>(checkouthistory);
    }

    // Adds stock to an existing item and saves the change.
    public void restockItem(String itemId, long amount) {
        InventoryItems item = items.get(itemId);

        if (item == null) {
            throw new IllegalArgumentException("Item not found");
        }

        item.Addquantity(amount);
        save(categories, items, checkouthistory);
        logChange("STOCK_ADDED", item.getitemid(), item.getitemname(), item.getcategory(),
                Long.toString(amount), "", "");
    }

    // Removes stock from an existing item and saves the change.
    public void removeStock(String itemId, long amount) {
        InventoryItems item = items.get(itemId);

        if (item == null) {
            throw new IllegalArgumentException("Item not found");
        }

        item.Minusquantity(amount);
        save(categories, items, checkouthistory);
        logChange("STOCK_REMOVED", item.getitemid(), item.getitemname(), item.getcategory(),
                Long.toString(amount), "", "");
    }

}

import java.util.InputMismatchException;
import java.util.Scanner;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.time.LocalDateTime;

// Shows the inventory menu and reads the user's choices.
public class UserMenu {
    // Sends user requests to the inventory service.
    private final InventoryServices service;
    // Reads choices and details typed in the console.
    private final Scanner scanner;

    // Connects the menu to the inventory service.
    public UserMenu(InventoryServices service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    // Controls whether the main menu should continue running.
    private boolean MenuOn = true;

    // Keeps showing choices until the user exits.
    public void Menu() {
        while (MenuOn) {
            System.out.println("Menu");
            System.out.println("\t1. Manage items");
            System.out.println("\t2. Manage Categories");
            System.out.println("\t3. Check out items");
            System.out.println("\t4. View whole inventory");
            System.out.println("\t5. Return item");
            System.out.println("\t6. View checkouts");
            System.out.println("\t7. Manage Stock");
            System.out.println("\t8. Import CSV file");
            System.out.println("\t9. Exit");

            System.out.println("Choose an option by its digit");
            try {
                // Read a full line and convert it to a menu number.
                int Userinput = Integer.parseInt(scanner.nextLine().trim());
                // Run the method for the selected menu option.
                switch (Userinput) {
                    case 1:
                        ItemManager();
                        break;
                    case 2:
                        CategoryManager();
                        break;
                    case 3:
                        Checkout();
                        break;
                    case 4:
                        ViewInventory();
                        break;
                    case 5:
                        Return();
                        break;
                    case 6:
                        ViewCheckouts();
                        break;
                    case 7:
                        StockManager();
                        break;
                    case 8:
                        handleImportCsv();
                        break;
                    case 9:
                        MenuOn = false;
                        System.out.println("Goodbye");
                        break;
                }
            } catch (InputMismatchException e) {
                // Clear invalid scanner input so the next menu prompt can be read.
                System.out.println("Invalid user input");
                scanner.nextLine();
            } catch (NumberFormatException e) {
                // Ask for another menu choice when the input is not a number.
                System.out.println("Invalid numeric value");
                continue;
            }

        }
    }

    // Adds, removes, or displays inventory items.
    public void ItemManager() {
        System.out.println("1. Add an item");
        System.out.println("2. Remove an item");
        System.out.println("3. View items");
        System.out.println("4. Return to Menu");
        System.out.println("Choose an option by its digit");

        // Read and validate the item submenu choice.
        int iteminput;
        try {
            iteminput = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid numeric value");
            return;
        }

        switch (iteminput) {
            case 1:
                System.out.println("Enter new Item ID: ");
                String itemId = scanner.nextLine().trim();

                System.out.println("Enter Item Name: ");
                String itemName = scanner.nextLine().trim();

                System.out.println("Enter Category: ");
                String category = scanner.nextLine().trim();

                System.out.println("Enter Initial Quantity: ");
                try {
                    // Read the starting stock as a whole number.
                    long quantity = Long.parseLong(scanner.nextLine().trim());

                    if (quantity < 0) {
                        System.out.println("Quantity cannot be negative.");
                        break;
                    }

                    service.additem(itemId, itemName, category, quantity);
                    System.out.println("Item '" + itemName + "' added.");
                } catch (NumberFormatException e) {
                    System.out.println("Invalid quantity");
                }
                break;

            case 2:
                System.out.println("Enter Item ID to remove: ");
                itemId = scanner.nextLine().trim();
                service.removeItem(itemId);
                System.out.println("Item '" + itemId + "' removed from catalog.");
                break;

            case 3:
                List<InventoryItems> items = service.getAllItems();
                if (items.isEmpty()) {
                    System.out.println("No items in inventory.");
                } else {
                    for (InventoryItems item : items) {
                        System.out.println(item);
                    }
                }
                break;

            case 4:
                break;

            default:
                System.out.println("Invalid input");
        }
    }

    // Adds or displays inventory categories.
    public void CategoryManager() {
        System.out.println("1. Add New Category");
        System.out.println("2. View All Categories");
        System.out.println("3. Return to Menu");
        System.out.println("Choose an option: ");
        // Read and validate the category submenu choice.
        int categoryinput;
        try {
            categoryinput = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid numeric value. Returning to menu.");
            return;
        }

        switch (categoryinput) {
            case 1:
                System.out.println("Enter new Category name: ");
                String category = scanner.nextLine();
                service.addcategory(category);
                System.out.println("Category '" + category + "' added.");
                break;

            case 2:
                Set<String> categories = service.getCategories();
                if (categories.isEmpty()) {
                    System.out.println("No categories created yet.");
                } else {
                    for (String categoryName : categories) {
                        System.out.println("- " + categoryName);
                    }
                }
                break;
            case 3:
                break;

            default:
                System.out.println("Invalid sub-option.");
        }
    }

    // Displays active checkouts or the full checkout history.
    private void ViewCheckouts() {
        System.out.println("1. View Active Checkouts (Unreturned)");
        System.out.println("2. View Full Checkout History");
        System.out.println("Choose an option: ");
        // Read and validate which checkout list to show.
        int checkoutinput;
        try {
            checkoutinput = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid numeric value. Returning to menu.");
            return;
        }

        List<CheckoutRecord> records;
        if (checkoutinput == 1) {
            records = service.getActiveCheckouts();
        } else if (checkoutinput == 2) {
            records = service.getAllCheckouts();
        } else {
            System.out.println("Invalid input");
            return;
        }

        if (records.isEmpty()) {
            System.out.println("No checkout records found.");
        } else {
            for (CheckoutRecord record : records) {
                System.out.println(record);
            }
        }
    }

    // Reads a CSV path and asks the service to import it.
    private void handleImportCsv() {
        System.out.println("Enter CSV full file path (Ex.C:\\Users\\Alex\\Documents\\budget.csv: ");
        // Accept a full or relative path to a CSV file.
        String filePath = scanner.nextLine();
        service.importcsv(filePath);
        System.out.println("CSV import completed.");
        return;
    }

    // Reads checkout details and records the checkout.
    private void Checkout() {
        System.out.println("Enter Item ID to check out: ");
        String itemId = scanner.nextLine().trim();
        System.out.println("Enter Borrower Name: ");
        String borrowerName = scanner.nextLine().trim();
        System.out.println("Enter quantity borrowed: ");
        // Read the number of units requested for checkout.
        int quantity = Integer.parseInt(scanner.nextLine().trim());

        String checkoutId = service.checkedoutitem(itemId, borrowerName, quantity, LocalDateTime.now());
        System.out.println("Checkout recorded for " + borrowerName + ". Checkout ID: " + checkoutId);
    }

    // Reads a checkout ID and records returned items.
    private void Return() {
        System.out.println("Enter Checkout ID: ");
        String checkoutId = scanner.nextLine().trim();
        // Ask how many units from this checkout are being returned.
        int quantityReturned = promptInt("Enter Quantity being returned: ");

        service.returneditem(checkoutId, quantityReturned, LocalDateTime.now());
        System.out.println("Return recorded for Checkout ID '" + checkoutId + "'.");
    }

    // Displays all items currently in inventory.
    private void ViewInventory() {
        List<InventoryItems> items = service.getAllItems();
        if (items.isEmpty()) {
            System.out.println("No items in inventory.");
        } else {
            for (InventoryItems item : items) {
                System.out.println(item);
            }
        }
    }

    // Adds or removes stock for a selected item.
    private void StockManager() {
        System.out.println("1. Add Stock (New Shipment)");
        System.out.println("2. Remove Stock (Damaged / Retired)");
        int stockinput = promptInt("Choose an option: ");

        System.out.println("Enter Item ID: ");
        String itemId = scanner.nextLine().trim();
        long amount = promptLong("Enter Quantity: ");

        // Apply the chosen stock change to the selected item.
        switch (stockinput) {
            case 1:
                service.restockItem(itemId, amount);
                System.out.println("Added " + amount + " units to '" + itemId + "'.");
                break;

            case 2:
                service.removeStock(itemId, amount);
                System.out.println("Removed " + amount + " units from '" + itemId + "'.");
                break;

            default:
                System.out.println("Invalid sub-option.");
        }
    }

    // Reads an integer from the user.
    private int promptInt(String prompt) {
        System.out.println(prompt);
        // Return a sentinel value if the text is not an integer.
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid integer.");
            return -1;
        }
    }

    // Reads a whole-number quantity from the user.
    private long promptLong(String prompt) {
        System.out.println(prompt);
        // Return a sentinel value if the text is not a whole-number quantity.
        try {
            return Long.parseLong(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid quantity.");
            return -1;
        }
    }
}
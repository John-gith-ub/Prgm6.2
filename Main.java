// Starts the inventory program.
public class Main {

    // Loads saved data and opens the menu.
    public static void main(String[] args) {
        // Store inventory data in a file in the program's working directory.
        StorageManager storage = new StorageManager("inventory.dat");
        // Give the data service access to saved inventory.
        InventoryServices service = new InventoryServices(storage);
        // Connect the user menu to the inventory service.
        UserMenu menu = new UserMenu(service);
        // Start accepting menu choices.
        menu.Menu();
    }
}
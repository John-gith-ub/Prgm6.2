import java.io.Serializable;

// Stores an inventory item's details and stock counts.
public class InventoryItems implements Serializable {

    // Keeps the saved object format compatible between program runs.
    private static final long serialVersionUID = 1L;

    // Identifies this item and cannot be changed after creation.
    private final String ItemId;
    // Stores the item's display name.
    private String ItemName;
    // Stores the item's category name.
    private String Category;
    // Counts units currently available to borrow or remove.
    private long OnHandQuantity;
    // Counts all units owned, including borrowed units.
    private long TotalQuantity;

    // Creates an item and sets its starting stock.
    public InventoryItems(String itemId, String itemName,
            String category, long initialQuantity) {
        // Reject missing details and quantities below zero.
        if (initialQuantity < 0 || itemId == null ||
                itemId.isEmpty() || itemName == null ||
                itemName.isEmpty() || category == null || category.isEmpty()) {
            throw new IllegalArgumentException("Initial quantity cannot be negative");
        }
        this.ItemId = itemId;
        this.ItemName = itemName;
        this.Category = category;
        this.OnHandQuantity = initialQuantity;
        this.TotalQuantity = initialQuantity;
    }

    // Returns this item's ID.
    public String getitemid() {
        return ItemId;
    }

    // Returns this item's name.
    public String getitemname() {
        return ItemName;
    }

    // Changes this item's name.
    public void setitemname(String itemname) {
        this.ItemName = itemname;
    }

    // Returns this item's category.
    public String getcategory() {
        return Category;
    }

    // Changes this item's category.
    public void setcategory(String category) {
        this.Category = category;
    }

    // Returns the number of items currently available.
    public long getonhandquantity() {
        return OnHandQuantity;
    }

    // Returns the total number of items owned.
    public long gettotalquantity() {
        return TotalQuantity;
    }

    // Adds new stock to the available and total counts.
    public void Addquantity(long additionalquantity) {
        // Added stock cannot be negative.
        if (additionalquantity < 0) {
            throw new IllegalArgumentException("Invalid quantity add");
        }
        TotalQuantity += additionalquantity;
        OnHandQuantity += additionalquantity;
    }

    // Removes stock from the available and total counts.
    public void Minusquantity(long subtractedquantity) {
        // Do not remove borrowed stock or reduce the total below zero.
        if (TotalQuantity - subtractedquantity < 0 || subtractedquantity > OnHandQuantity
                || subtractedquantity < 0) {
            throw new IllegalArgumentException("invalid total quantity subtraction");

        }
        TotalQuantity -= subtractedquantity;
        OnHandQuantity -= subtractedquantity;
    }

    // Reduces available stock when items are borrowed.
    public void onhandborrowed(long borroweditems) {
        // Borrowing is allowed only for a positive amount that is available.
        if (borroweditems > 0 && borroweditems <= OnHandQuantity) {
            OnHandQuantity -= borroweditems;
        }
    }

    // Adds returned items back to available stock.
    public void returnborrowed(long returnitems) {
        // A return cannot exceed the number of units currently borrowed.
        if (returnitems > 0 && OnHandQuantity
                + returnitems <= TotalQuantity) {
            OnHandQuantity += returnitems;
        }
    }

    // Returns a readable summary of this item.
    @Override
    public String toString() {
        return "ItemId: " + ItemId + ", ItemName: " + ItemName + ", Category: "
                + Category + ", OnHandQuantity: " + OnHandQuantity + ", TotalQuantity: "
                + TotalQuantity;
    }
}

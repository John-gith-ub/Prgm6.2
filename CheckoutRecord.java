import java.io.Serializable;
import java.time.LocalDateTime;

// Stores the details and return progress for one checkout.
public class CheckoutRecord implements Serializable {

    // Keeps saved checkout records compatible between program runs.
    private static final long serialVersionUID = 1L;

    // Unique identifier used to find this checkout when items are returned.
    private String checkoutID;
    // Identifies the item that was borrowed.
    private String itemId;
    // Keeps the item's name as it was when checked out.
    private String itemName;
    // Name of the person who borrowed the item.
    private String BorrowerName;
    // Date and time when the item was borrowed.
    private LocalDateTime checkoutDate;
    // Original number of units borrowed.
    private int quantitycheckedout;
    // Date and time of the latest return, or null before any return.
    private LocalDateTime returnDate;
    // Total number of units returned so far.
    private int quantityreturned;

    // Creates a checkout record with no items returned yet.
    public CheckoutRecord(String checkoutID, String itemId, String itemName,
            String BorrowerName, int quantitycheckedout, LocalDateTime checkoutDate) {
        // Reject incomplete checkout details and invalid quantities.
        if (checkoutID == null || checkoutID.isEmpty() ||
                itemId == null || itemId.isEmpty() || itemName == null ||
                itemName.isEmpty() || quantitycheckedout <= 0 ||
                checkoutDate == null
                || BorrowerName == null || BorrowerName.isEmpty()) {
            throw new IllegalArgumentException("Invalid checkout record parameters");
        }
        this.checkoutID = checkoutID;
        this.itemId = itemId;
        this.itemName = itemName;
        this.BorrowerName = BorrowerName;
        this.quantitycheckedout = quantitycheckedout;
        this.checkoutDate = checkoutDate;
        this.returnDate = null;
        this.quantityreturned = 0;
    }

    // Returns the identifier used to look up this checkout.
    public String getcheckoutid() {
        return checkoutID;
    }

    // Returns the ID of the borrowed item.
    public String getitemid() {
        return itemId;
    }

    // Returns the saved name of the borrowed item.
    public String getitemname() {
        return itemName;
    }

    // Returns the borrower's name.
    public String getborrowername() {
        return BorrowerName;
    }

    // Returns when the checkout was created.
    public LocalDateTime getcheckoutdate() {
        return checkoutDate;
    }

    // Returns how many units were originally borrowed.
    public long getquantitycheckedout() {
        return quantitycheckedout;
    }

    // Returns the latest return date, or null if nothing was returned.
    public LocalDateTime returndate() {
        return returnDate;
    }

    // Returns how many units have been returned so far.
    public long getquantityreturned() {
        return quantityreturned;
    }

    // Returns whether all checked-out items have been returned.
    public Boolean isreturned() {
        return this.quantityreturned == this.quantitycheckedout;

    }

    // Records returned items and the date of the return.
    public void recordofreturn(int quantitybeingreturned, LocalDateTime returndate) {
        // Reject invalid returns or a return that exceeds the outstanding amount.
        if (quantitybeingreturned <= 0 || returndate == null
                || this.quantityreturned + quantitybeingreturned > quantitycheckedout) {
            throw new IllegalArgumentException("Invalid return");
        } else {
            this.quantityreturned += quantitybeingreturned;
            this.returnDate = returndate;
        }
        return;
    }

    // Formats the checkout details for display in the menu.
    @Override
    public String toString() {
        return "ItemId: " + this.itemId + ", ItemName: " + this.itemName + ", CheckoutID: "
                + this.checkoutID + ", Borrowername: " + this.BorrowerName + ",CheckoutDate: "
                + this.checkoutDate + "quantitycheckedout: " + this.quantitycheckedout + ", returnDate: "
                + this.returnDate + ", quantityreturned: " + this.quantityreturned;
    }
}

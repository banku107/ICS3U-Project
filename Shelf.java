/* Javis
ICS3U
Shelf class: holds one item type up to 100 stock and stores the price it was bought for
*/
public class Shelf {
    // item ID constants so every class uses the same numbers
    public static final int APPLE = 0;
    public static final int TOMATO = 1;
    public static final int MILK = 2;
    public static final int HANKS_GIVING_TURKEY = 3;
    public static final int EGGS = 4;
    public static final int POTATO = 5;
    public static final int BREAD = 6;
    public static final int BANANA = 7;
    public static final int BROCCOLI = 8;
    public static final int BUTTER = 9;
    public static final int CARROT = 10;
    public static final int CEREAL = 11;
    public static final int CHEESE = 12;
    public static final int FISH = 13;
    public static final int JAM = 14;
    public static final int ORANGE_JUICE = 15;
    public static final int NUM_ITEMS = 16;
    public static final int BLANK = -1;

    public static final int MAX_SHELVES = 16;
    public static final int MAX_STOCK_PER_SHELF = 100;
    public static final int SLOTS_SHOWN = 20;
    public static final int FIRST_SHELF_PRICE = 100;
    public static final int SHELF_PRICE_STEP = 50;

    // shared counters for shelf IDs and how many shelves were bought
    private static int totalShelves = 0;
    private static int shelvesBought = 0;

    private int id;
    private int itemType;
    private int numStock;
    private int boughtPrice;

    // constructor for buying a new empty shelf
    public Shelf() {
        totalShelves++;
        id = totalShelves;
        itemType = BLANK;
        numStock = 0;
        boughtPrice = getNextShelfPrice();
        shelvesBought++; // each bought shelf makes the next one cost more
    }

    // overloaded constructor for the 3 starter shelves ($0 refund)
    public Shelf(int boughtPrice) {
        totalShelves++;
        id = totalShelves;
        itemType = BLANK;
        numStock = 0;
        this.boughtPrice = boughtPrice;
    }

    public int getShelfId() {
        return id;
    }

    public int getItemType() {
        return itemType;
    }

    public static int getMaxShelves() {
        return MAX_SHELVES;
    }

    public int getNumStock() {
        return numStock;
    }

    // how many empty spots are left on this shelf
    public int getRoom() {
        return MAX_STOCK_PER_SHELF - numStock;
    }

    // refund price saved when the shelf was bought
    public int getBOUGHT_PRICE() {
        return boughtPrice;
    }

    // first bought shelf is $100 and goes up $50 each time
    public static int getNextShelfPrice() {
        return FIRST_SHELF_PRICE + (shelvesBought * SHELF_PRICE_STEP);
    }

    // turns item ID into its name
    public static String getItemStr(int i) {
        switch (i) {
            case APPLE: return "Apple";
            case TOMATO: return "Tomato";
            case MILK: return "Milk";
            case HANKS_GIVING_TURKEY: return "Hanks Giving Turkey";
            case EGGS: return "Eggs";
            case POTATO: return "Potato";
            case BREAD: return "Bread";
            case BANANA: return "Banana";
            case BROCCOLI: return "Broccoli";
            case BUTTER: return "Butter";
            case CARROT: return "Carrot";
            case CEREAL: return "Cereal";
            case CHEESE: return "Cheese";
            case FISH: return "Fish";
            case JAM: return "Jam";
            case ORANGE_JUICE: return "Orange Juice";
            case BLANK: return "Nothing";
            default: return "Unknown";
        }
    }

    // sets which item this shelf holds (BLANK or 0 to 15)
    public void setItemType(int iType) {
        if (iType == BLANK) {
            itemType = BLANK;
            numStock = 0;
        } else if (iType >= 0 && iType < NUM_ITEMS) {
            itemType = iType;
        }
    }

    // keeps stock between 0 and MAX_STOCK_PER_SHELF
    public void setNumStock(int nStock) {
        if (itemType == BLANK || nStock < 0) {
            numStock = 0;
        } else if (nStock > MAX_STOCK_PER_SHELF) {
            numStock = MAX_STOCK_PER_SHELF;
        } else {
            numStock = nStock;
        }
    }

    // prints the shelf with [X] for stocked spots and [ ] for empty spots
    @Override
    public String toString() {
        String slots = "";
        int perSlot = MAX_STOCK_PER_SHELF / SLOTS_SHOWN;
        int filled = (int) Math.ceil(numStock / (double) perSlot);
        for (int i = 0; i < SLOTS_SHOWN; i++) {
            if (i < filled) {
                slots += "[X]";
            } else {
                slots += "[ ]";
            }
        }
        return "Shelf " + id + " (" + getItemStr(itemType) + ") : "
                + slots + " (" + numStock + "/" + MAX_STOCK_PER_SHELF + ")";
    }
}

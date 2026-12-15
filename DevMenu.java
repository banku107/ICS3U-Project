import javax.swing.JOptionPane;

public class DevMenu {

    public static final String SECRET_CODE = "SUSSYMODE";
    public static final int CHEAT_MONEY = 10000;
    public static final int CHEAT_STOCK = 20;
    public static final double MAX_STARS = 5.0;
    public static final int MAX_CLEAN = 100;

    public static final String[] BUTTONS = {"+$10000", "Job application", "Max stars", "Clean store", "Fill backroom", "Close"};
    public static final int CLOSE = 5;

    // true if what they typed is the secret code, caps dont matter
    public static boolean isCode(String text) {
        return text.trim().equalsIgnoreCase(SECRET_CODE);
    }

    // shows the menu with a button for each cheat, keeps coming back until they close it
    public static void open(Supermarket store) {
        String lastThing = "Extra sussy mode activated, welcome back Shiv";
        int choice = showMenu(store, lastThing);

        // -1 is what you get when they press the X
        while (choice != CLOSE && choice != -1) {
            lastThing = useCheat(store, choice);
            choice = showMenu(store, lastThing);
        }
    }

    // the popup itself, returns the number of the button they clicked
    private static int showMenu(Supermarket store, String lastThing) {
        String text = "Bank: $" + String.format("%.2f", store.getBankAccount()) + "\n";
        text += "Stars: " + store.getStarRating() + "\n";
        text += "Cleanliness: " + store.getCleanliness() + "/" + MAX_CLEAN + "\n";
        text += "Mail: " + store.getMailbox().length + "\n\n";
        text += lastThing;

        return JOptionPane.showOptionDialog(null, text, "Drippy Sussy Haxxx", JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, BUTTONS, BUTTONS[CLOSE]);
    }

    // does the cheat for that button and returns a message saying what happened
    public static String useCheat(Supermarket store, int choice) {
        if (choice == 0) {
            store.setBankAccount(store.getBankAccount() + CHEAT_MONEY);
            return "Added $" + CHEAT_MONEY;
        }
        else if (choice == 1) {
            Employee applicant = store.randomApplicant();
            store.addLetter(new Letter(store, applicant));
            return applicant.getName() + " sent a job application";
        }
        else if (choice == 2) {
            store.setStarRating(MAX_STARS);
            return "Star rating maxed";
        }
        else if (choice == 3) {
            store.changeCleanliness(MAX_CLEAN);
            return "Store is spotless";
        }
        else if (choice == 4) {
            // 20 of every item goes in the backroom
            for (int i = 0; i < Shelf.NUM_ITEMS; i++) {
                store.addStock(i, CHEAT_STOCK);
            }
            return "Added " + CHEAT_STOCK + " of every item to the backroom";
        }
        return "Nothing happened";
    }
}

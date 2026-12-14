import java.util.Scanner;

public class Main{
    // win is when they pay off debt
    // lose is when their debt reaches 100k or above

    static Supermarket store;// player's store
    static Scanner input = new Scanner(System.in); // one scanner for the whole game
    public static void main(String[] args){
        System.out.println("");
        System.out.println("WELCOME TO SUPERMARKET TYCOON");
        System.out.println("");
        System.out.println("You just inherited a supermarket... and $50,000 of debt.");
        System.out.println("Pay it off before it reaches $100,000. Good luck!");
        System.out.println();

        // ask for name of store. If just enter is pressed, give it default name
        System.out.println("What is the name of your store?");
        String name = input.nextLine();
        if(name.equals("")){
            name = "My SuperMarket";

        }
        //create store(sets up debt, shelves, money and first cashier)
        store = new Supermarket(name);

        System.out.println();
        System.out.println("Tip: your shelves start empty. Pick items to stock them up!");
        System.out.println("buy stock from the BulkMart and then open the store with new merch");


        //main gameplay loop
        boolean playing = true;

        while(playing){
            printMainMenu();
            int choice = readInt("Choose an option", 0, 10);


            //send the player whatever choice they picked
            switch(choice){
                case 1:
                    store.openStore();

                    // check if game is over every day

                    if(store.isGameOver()){
                        System.out.println();
                        System.out.println(" GAME OVER ");
                        System.out.println("Your debt reached $"+Math.abs(store.getDebt())+ ". The loan sharks are here!" );
                        System.out.println("You lasted " + Supermarket.getDay() + " days");
                        playing = false;

                    }else if(store.isDebtFree()){
                        System.out.println();
                        System.out.println("YOU WIN!");
                        System.out.println("You paid off all your debt in "+ Supermarket.getDay() + " days");
                        playing = false;

                    }
                        break;
                case 2: 
                        // show everything about the store at one
                        System.out.println();
                        store.showStats();
                        System.out.println();
                        store.showInventory();
                        System.out.println();
                        store.printShelves(store.getShelves());
                        break;
                        
                case 3:
                        //stock buy menu
                        store.buyStock();
                        break;
                case 4:
                        // stock sell menu from stock buyer(lower price sell)
                        store.sellStock();
                        break;
                case 5:
                        shelfMenu();
                        break;
                case 6:
                        priceMenu();
                        break;
                case 7:
                        employeeMenu();
                        break;
                case 8:
                        mailboxMenu();
                        break;
                case 9:
                        store.getInsurance().insuranceMenu();
                        break;
                case 10:
                        if(payDebtMenu()){
                            System.out.println();
                            System.out.println("YOU WIN!");
                            System.out.println("You paid off all your debt in "+ Supermarket.getDay() + " days");
                            playing = false;
                        }
                        break;
                case 0:
                        // quit the game
                        playing = false;
                        break;
            }
        }
        System.out.println();
        System.out.println("Thanks for playing");
        
        
        //check 
    }
    public static void  printMainMenu(){
        System.out.println();
        //top : Store name, day, money and rating

        System.out.println(" " +  store.getName() + " Day: "+ Supermarket.getDay() + " $ "+money(store.getBankAccount()) + " " +store.getStarRating() + " stars");
        System.out.println("1. Open the store to play the next day");
        System.out.println("2. View stats and inventory");
        System.out.println("3. Buy Stock");
        System.out.println("4. Sell stock to mart (lower rates)");
        System.out.println("5. Manage shelves");
        System.out.println("6. Set prices");
        System.out.println("7. Employee management");
        System.out.println("8. Check mail (" + store.getMailbox().length + ")");
        System.out.println("9. Insurance");
        System.out.println("10. Pay toward debt ($" + money(Math.abs(store.getDebt())) + " owed)");
        System.out.println("0. Quit");
    }


    // ask for whole number betwen max and min
    //keep asking until user will type 
    public static int readInt(String prompt, int min, int max){
        while(true){
            System.out.println(prompt);
            String line = input.nextLine(); // read whole line and avoid nextInt and nextLine skipping
            try{
                //parse input into ints
                // catch will get any exceptions
                int num = Integer.parseInt(line.trim());
                if(num>=min && num<=max){
                    return num;
                }



            }catch(Exception e ){
                // typed something that isn't a number
                //error message prints again and method goes again
            }
            System.out.println("Please enter valid number from "+min+" to "+max);
        }
    }

    // polymorphism readInt for double
    public static double readDouble(String prompt, double min, double max){
        while(true){
            System.out.println(prompt);
            String line = input.nextLine();
            try{
                double num = Double.parseDouble(line.trim());
                if(num>=min && num<=max){
                    return num;
                }
            }catch(Exception e){
                // typed something that isn't a number
                //error message prints again and method goes again
            }
            System.out.println("Please enter number from "+min+" to "+max);

        }

        //turns double into money string with 2 decimals like 12.5 to "12.50"
       

    }
    public static String money(double amount){
            return String.format("%.2f", amount);// learnt from google on how to turn decimal into string fast
            
        }

    //prints list of items(1= apple etc)
    //item ID will start at 0 so we add 1 to make sure menu starts at 1
    public static void printItemList(){
        for(int i = 0; i<Shelf.NUM_ITEMS;i++){
            System.out.println((i+1) + ". " + Shelf.getItemStr(i));
        }
    }

    //shows shelves and lets player pick one and returns null if they can cancel.
    public static Shelf chooseShelf(String prompt){
        Shelf[] shelves = store.getShelves();
        store.printShelves(shelves);
        int num = readInt(prompt + " (0 to cancel)", 0, shelves.length);
        if(num == 0){
            return null;
        }
        return shelves[num-1];
    }
    //lets player set up fill empty buy and sell their shelves
    public static void shelfMenu(){
        boolean inMenu = true;
        while(inMenu){
            System.out.println();
            System.out.println("SHELF MANAGEMENT");
            store.printShelves(store.getShelves());
            System.out.println();
            System.out.println("1. Set items in shelf");
            System.out.println("2. Fill shelf with stock from backroom");
            System.out.println("3. Fill all shelves with stock from backroom");
            System.out.println("4. Empty shelf and return stock to backroom");
            System.out.println("5. Buy new shelf ($"+Shelf.getNextShelfPrice()+")");// price will go up each time
            System.out.println("6. Sell shelf");
            System.out.println("0. Back");
            int choice = readInt("Choose an option", 0, 6);

            switch(choice){
                
                case 1:
                    setShelfItem();
                    break;
                case 2:
                    fillOneShelf();
                    break;
                case 3:
                    store.stockAllShelves();
                    break;
                case 4:
                    //empty a shelf so everything goes into inventory
                    Shelf shelf = chooseShelf("Which shelf?");
                    if (shelf !=null){
                        store.emptyShelf(shelf);
                        System.out.println("Shelf is emptied so everything goes back to the backroom");

                    }
                    break;
                case 5:
                    buyShelf();
                    break;
                case 6:
                    sellShelf();
                    break;
                default:
                    inMenu = false;
                

            }
        }
    }
    public static void setShelfItem(){
        Shelf shelf = chooseShelf("Which shelf?");
        if (shelf == null) {
            return; // cancelled
        }
        printItemList();
        // Subtract 1 so the menu number matches the item ID (1 -> 0 = apple)
        int item = readInt("What should this shelf hold? (0 to cancel): ", 0, Shelf.NUM_ITEMS) - 1;
        if (item < 0) {
            return; // they picked 0, so item is -1 (cancelled)
        }
        store.emptyShelf(shelf); // old items go back to the backroom first so nothing is lost
        shelf.setItemType(item);
        System.out.println("This shelf now holds " + Shelf.getItemStr(item) + ".");

        // If we already have that item in the backroom, put it on the shelf right away
        int moved = store.fillShelf(shelf, shelf.getRoom());
        if (moved > 0) {
            System.out.println("Moved " + moved + " from the backroom onto it.");
        }
    }

    // Fills one shelf as much as possible from the backroom
    public static void fillOneShelf() {
        Shelf shelf = chooseShelf("Which shelf?");
        if (shelf == null) {
            return;
        }
        // A blank shelf doesn't know what item to hold yet
        if (shelf.getItemType() == Shelf.BLANK) {
            System.out.println("Set an item for this shelf first.");
            return;
        }
        int moved = store.fillShelf(shelf, shelf.getRoom()); // getRoom = how many more fit
        System.out.println("Moved " + moved + " " + Shelf.getItemStr(shelf.getItemType()) + " onto the shelf.");
    }

    // Buys a new empty shelf if the player has room and enough money
    public static void buyShelf() {
        int price = Shelf.getNextShelfPrice();

        if (store.getShelves().length >= Shelf.getMaxShelves()) {
            System.out.println("You already have the max of " + Shelf.getMaxShelves() + " shelves.");
        } else if (store.getBankAccount() < price) {
            System.out.println("You can't afford a new shelf.");
        } else {
            // Take the money, then add the shelf
            store.setBankAccount(store.getBankAccount() - price);
            store.addShelf();
            System.out.println("Bought a new shelf for $" + price + ".");
        }
    }

    // Sells a shelf and refunds what the player paid for it
    public static void sellShelf() {
        // Don't let them sell their last shelf, or they can't sell anything
        if (store.getShelves().length <= 1) {
            System.out.println("You need at least one shelf!");
            return;
        }
        Shelf shelf = chooseShelf("Which shelf do you want to sell?");
        if (shelf == null) {
            return;
        }
        store.emptyShelf(shelf); // save the items first
        store.setBankAccount(store.getBankAccount() + shelf.getBOUGHT_PRICE()); // refund
        store.deleteShelf(shelf);
        System.out.println("Shelf sold for $" + shelf.getBOUGHT_PRICE() + ". Its items went to the backroom.");
    }

    // ---------------- PRICE MENU ----------------
    // Lets the player change how much each item sells for
    public static void priceMenu() {
        boolean inMenu = true;

        while (inMenu) {
            System.out.println();
            System.out.println(" PRICES ");
            // Show your price next to the market price and what BulkMart charges you
            for (int i = 0; i < Shelf.NUM_ITEMS; i++) {
                System.out.println((i + 1) + ". " + Shelf.getItemStr(i)
                        + " | your price $" + money(Supermarket.getPrice(i))
                        + " | market $" + money(Supermarket.getMarketPrice(i))
                        + " | BulkMart cost $" + money(Supermarket.getSupplierPrice(i)));
            }
            System.out.println("Cheaper than market = customers buy more. More expensive = they buy less.");

            int item = readInt("Which price do you want to change? (0 to go back): ", 0, Shelf.NUM_ITEMS) - 1;
            if (item < 0) {
                inMenu = false; // they picked 0
            } else {
                // Minimum price is 1 cent so nothing can be free or negative
                double newPrice = readDouble("New price for " + Shelf.getItemStr(item) + ": $", 0.01, 1000);
                Supermarket.setPrice(item, newPrice);
                System.out.println(Shelf.getItemStr(item) + " now sells for $" + money(Supermarket.getPrice(item)) + ".");
            }
        }
    }

    // ---------------- EMPLOYEE MENU ----------------

    // Lists every employee and lets the player pick one. Returns null if they cancel.
    public static Employee chooseEmployee(String prompt) {
        Employee[] all = store.getAllEmployees(); // every employee in one normal array
        if (all.length == 0) {
            System.out.println("You have no employees.");
            return null;
        }
        for (int i = 0; i < all.length; i++) {
            System.out.println((i + 1) + ". " + all[i].shortInfo());
        }
        int number = readInt(prompt + " (0 to cancel): ", 0, all.length);
        if (number == 0) {
            return null;
        }
        return all[number - 1];
    }

    // Lets the player view, give raises to, and fire employees
    // (New employees are hired from job applications in the mailbox)
    public static void employeeMenu() {
        boolean inMenu = true;

        while (inMenu) {
            System.out.println();
            System.out.println(" EMPLOYEES ");
            if (store.getNumEmployeesHired() == 0) {
                System.out.println("You have no employees. Check your mailbox for job applications!");
            }
            // Show how many of each type we have (cashiers, restockers, janitors, security)
            for (int type = 0; type < Employee.NUM_TYPES; type++) {
                System.out.println(Employee.getTypeStr(type) + "s: " + store.getEmployeesOfType(type).length);
            }
            System.out.println("Your cashiers can serve " + store.getCashierCapacity() + " customers a day.");
            System.out.println();
            System.out.println("1. View an employee");
            System.out.println("2. Give a raise (+1 level, +$" + Employee.WAGE_PER_LEVEL + "/day wage)");
            System.out.println("3. Fire an employee");
            System.out.println("0. Back");
            int choice = readInt("Choose an option: ", 0, 3);

            if (choice == 0) {
                inMenu = false;
            } else {
                // All 3 options need an employee, so pick one first
                Employee e = chooseEmployee("Which employee?");
                if (e != null) {
                    if (choice == 1) {
                        // View: print their resume (uses Employee's toString)
                        System.out.println();
                        System.out.println(e);
                        System.out.println("Hired on day: " + e.getDayHired());
                    } else if (choice == 2) {
                        // Raise: levelUp returns false if they're already level 10
                        if (e.levelUp()) {
                            System.out.println(e.getName() + " is now level " + e.getLevel() + " and earns $" + e.getWage() + "/day.");
                        } else {
                            System.out.println(e.getName() + " is already max level!");
                        }
                    } else if (choice == 3) {
                        // Fire: removes them from the store's employee array
                        store.deleteEmployee(e);
                        System.out.println(e.getName() + " has been fired.");
                    }
                }
            }
        }
    }

   
    public static boolean payDebtMenu() {
        System.out.println();
        System.out.println(" PAY DEBT ");
        System.out.println("Bank balance: $" + money(store.getBankAccount()));
        System.out.println("Debt owed: $" + money(Math.abs(store.getDebt())));
        int max = (int) Math.min(store.getBankAccount(), Math.ceil(Math.abs(store.getDebt())));
        if (max <= 0) {
            System.out.println("You don't have any money to pay with.");
            return false;
        }
        int amount = readInt("How much do you want to pay? (0 to cancel, max " + max + "): ", 0, max);
        double paid = store.payDebt(amount);
        if (paid > 0) {
            System.out.println("You paid $" + money(paid) + ". You now owe $" + money(Math.abs(store.getDebt())) + ".");
        }
        return store.isDebtFree();
    }

    // Shows all the letters (job applications, complaints, loan shark reminders)
    public static void mailboxMenu() {
        boolean inMenu = true;

        while (inMenu) {
            // Get the mailbox again every loop, because reading a letter can delete it
            Letter[] mail = store.getMailbox();
            System.out.println();
            System.out.println(" MAILBOX ");

            if (mail.length == 0) {
                System.out.println("Your mailbox is empty.");
                inMenu = false;
            } else {
                // List every letter's title
                for (int i = 0; i < mail.length; i++) {
                    System.out.println((i + 1) + ". " + mail[i].getTitle());
                }
                int number = readInt("Which letter do you want to read? (0 to go back): ", 0, mail.length);

                if (number == 0) {
                    inMenu = false;
                } else {
                    readLetter(mail[number - 1]);
                }
            }
        }
    }

    // Prints a letter, then lets the player hire the applicant or throw the letter away
    public static void readLetter(Letter letter) {
        System.out.println();
        System.out.println(letter.getMessage());
        System.out.println();

        if (letter.getType() == Letter.JOB_APPLICATION) {
            // Job application: the letter holds the person who applied
            Employee applicant = letter.getApplicant();
            System.out.println("1. Hire " + applicant.getName() + "   2. Reject   0. Keep for later");
            int choice = readInt("Choose: ", 0, 2);
            if (choice == 1) {
                store.hireEmployee(applicant); // adds them to the right row of the employee array
                store.deleteLetter(letter);
                System.out.println("You hired " + applicant.shortInfo() + "!");
            } else if (choice == 2) {
                store.deleteLetter(letter);
                System.out.println("Application thrown in the trash.");
            }
            // choice 0: do nothing, the letter stays in the mailbox
        } else {
            // Any other letter (complaint or loan reminder) can just be thrown away
            int choice = readInt("1. Throw it away   0. Keep it: ", 0, 1);
            if (choice == 1) {
                store.deleteLetter(letter);
            }
        }
    }
    }





// other methods to be added
// readDouble(prompt, min, max)
// money(amount)
//printItemlist()
// chooseShelf(prompt)
// shelfmenu()
//setshelfitem()
//buyShelf()
//sellShelf()
//pricemenu()
//chooseemployee(prompt)
//employeemenu()
//mailboxMenu()
//readLetter()


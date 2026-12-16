/* Javis
This class holds store data such as
your name, bank account, debt, star rating, cleanliness, shelves,
backroom shelf, prices, hired employees, and Mailbox

Methods in this file:
buyStock, sellStock, hireEmployee, deleteEmployee, openStore (runs day cycle), stockAllShelves
*/
public class Supermarket {
    // market prices and BulkMart supplier prices (index 0 to 15 matches Shelf constants)
    private static final double[] MARKET_PRICES = {2.99, 1.99, 4.99, 9.99, 5.99, 2.99, 4.99,
            1.99, 2.99, 6.99, 2.49, 5.99, 7.99, 8.99, 4.49, 4.99};
    private static final double[] SUPPLIER_PRICES = {1.0, 0.75, 2.0, 4.0, 2.25, 1.0, 2.0,
            0.75, 1.0, 2.75, 1.0, 2.25, 3.0, 3.5, 1.75, 2.0};
    // main store constants
    public static final int CUSTOMERS_PER_CASHIER_LEVEL = 25;
    public static final int CUSTOMERS_PER_STAR = 20;
    public static final int BASE_CUSTOMERS = 20;
    public static final int RANDOM_CUSTOMERS = 15;
    public static final int ITEMS_PER_STAMINA = 5;
    public static final double SELL_BACK_RATE = 0.75;
    public static final int MESS_DIRT = 2;
    public static final int CLEAN_PER_STAMINA = 5;
    public static final int DIRTY_LEVEL = 50;
    public static final double DIRTY_STAR_PENALTY = 0.02;
    public static final double HAPPY_STAR_BONUS = 0.04;
    public static final double NO_CASHIER_STAR_PENALTY = 0.01;
    public static final double FIT_STAR_PENALTY = 0.01;
    public static final int SHELF_MAINTENANCE = 10;
    public static final int LOAN_INTEREST = 300;
    public static final int GAME_OVER_DEBT = -100000;
    public static final int MAX_CASHIERS = 3;
    public static final double START_MONEY = 1500.0;
    public static final double START_DEBT = -50000.0;
    public static final int START_SHELVES = 3;
    public static final double QUEST_CHANCE = 0.25;
    public static final int DEBT_LETTER_DAYS = 3;
    // names for random job applicants
    private static final String[] APPLICANT_NAMES = {
            "Jeff", "Nimansh", "Xi", "Avik", "Amy", "James", "Cornelius",
            "Hubert", "Javis", "Arush", "Shiv", "Liam", "Yifan Peng",
            "Jordan", "Marika", "Chris"};
    // shared day counter and prices set by the player
    private static int day = 0;
    private static double[] itemPrices = new double[Shelf.NUM_ITEMS];

    // store data fields
    private String name;
    private double bankAccount;
    private double debt; // negative means money owed (negative 50000 = $50,000 debt)
    private double starRating; // 1.0 to 5.0
    private int cleanliness; // 0 to 100
    private double dailyIncome;
    private double dailyCosts;
    private int turnedAway;
    private int messesToday;
    private int fitsToday;

    private int[] backroomStock;
    private Shelf[] shelves;
    private Employee[][] employeesHired; // rows: 0=Cashier, 1=Restocker, 2=Janitor, 3=Security
    private Letter[] mailbox;

    // extra classes from teammates
    private Insurance insurance;
    private Achievement[] achievements;
    private Quest activeQuest;

    // sets up the store on day 0 with starting stats, 3 empty shelves, 1 cashier, and 1 job app
    public Supermarket(String name) {
        day = 0;
        for (int i = 0; i < Shelf.NUM_ITEMS; i++) {
            itemPrices[i] = MARKET_PRICES[i];
        }

        this.name = name;
        bankAccount = START_MONEY;
        debt = START_DEBT;
        starRating = 3.0;
        cleanliness = 100;
        dailyIncome = 0.0;
        dailyCosts = 0.0;

        backroomStock = new int[Shelf.NUM_ITEMS];
        // start with 3 inherited empty shelves ($0 refund)
        shelves = new Shelf[START_SHELVES];
        for (int i = 0; i < shelves.length; i++) {
            shelves[i] = new Shelf(0);
        }

        employeesHired = new Employee[Employee.NUM_TYPES][0];
        mailbox = new Letter[0];

        insurance = new Insurance();
        achievements = Achievement.createAll();
        activeQuest = null;

        // hire 1 starter level 1 cashier so customers can check out on day 1
        String starterName = APPLICANT_NAMES[(int) (Math.random() * APPLICANT_NAMES.length)];
        hireEmployee(new Employee(starterName, Employee.CASHIER, 1));
        addLetter(new Letter(this, randomApplicant()));
    }

    // getters and setters
    public String getName() {
        return name;
    }

    public double getBankAccount() {
        return bankAccount;
    }

    public void setBankAccount(double bankAccount) {
        this.bankAccount = bankAccount;
    }

    public static int getDay() {
        return day;
    }

    public double getDebt() {
        return debt;
    }

    public void setDebt(double debt) {
        this.debt = debt;
    }

    public Shelf[] getShelves() {
        return shelves;
    }

    public Letter[] getMailbox() {
        return mailbox;
    }

    public double getStarRating() {
        return Math.round(starRating * 10.0) / 10.0;
    }

    // keeps star rating between 1.0 and 5.0
    public void setStarRating(double rating) {
        if (rating < 1.0) {
            starRating = 1.0;
        } else if (rating > 5.0) {
            starRating = 5.0;
        } else {
            starRating = rating;
        }
    }

    public int getCleanliness() {
        return cleanliness;
    }

    // changes cleanliness and keeps it between 0 and 100
    public void changeCleanliness(int amount) {
        cleanliness += amount;
        if (cleanliness < 0) {
            cleanliness = 0;
        } else if (cleanliness > 100) {
            cleanliness = 100;
        }
    }

    public double getDailyIncome() {
        return dailyIncome;
    }

    public double getDailyCosts() {
        return dailyCosts;
    }

    public Insurance getInsurance() {
        return insurance;
    }

    public Achievement[] getAchievements() {
        return achievements;
    }

    public Quest getActiveQuest() {
        return activeQuest;
    }

    // adds money earned today to income and bank account
    public void addIncome(double amount) {
        if (amount > 0) {
            dailyIncome += amount;
            bankAccount += amount;
        }
    }

    // adds money spent today to costs and takes it from bank account
    public void addCost(double amount) {
        if (amount > 0) {
            dailyCosts += amount;
            bankAccount -= amount;
        }
    }

    public double payDebt(double amount) {
        if (amount > bankAccount) {
            amount = bankAccount;
        }
        if (amount > Math.abs(debt)) {
            amount = Math.abs(debt);
        }
        if (amount <= 0 || debt >= 0) {
            return 0;
        }
        bankAccount -= amount;
        debt += amount;
        return amount;
    }

    public boolean isGameOver() {
        return debt <= GAME_OVER_DEBT;
    }

    public boolean isDebtFree() {
        return debt >= 0;
    }

    // static item price getters and setter
    public static double getPrice(int iType) {
        if (iType >= 0 && iType < Shelf.NUM_ITEMS) {
            return itemPrices[iType];
        }
        return 0.0;
    }

    public static void setPrice(int iType, double price) {
        if (iType >= 0 && iType < Shelf.NUM_ITEMS && price > 0) {
            itemPrices[iType] = price;
        }
    }

    public static double getMarketPrice(int iType) {
        if (iType >= 0 && iType < MARKET_PRICES.length) {
            return MARKET_PRICES[iType];
        }
        return 0.0;
    }

    public static double getSupplierPrice(int iType) {
        if (iType >= 0 && iType < SUPPLIER_PRICES.length) {
            return SUPPLIER_PRICES[iType];
        }
        return 0.0;
    }

    // adds an employee to their row in the 2D array by making a row 1 bigger
    public void hireEmployee(Employee employee) {
        int row = employee.getEmployeeType();
        Employee[] oldRow = employeesHired[row];
        Employee[] newRow = new Employee[oldRow.length + 1];

        for (int i = 0; i < oldRow.length; i++) {
            newRow[i] = oldRow[i];
        }
        newRow[oldRow.length] = employee;
        employeesHired[row] = newRow;
        employee.setDayHired(day);
    }

    // fires an employee by making a new row 1 smaller without them
    public void deleteEmployee(Employee e) {
        int row = e.getEmployeeType();
        Employee[] oldRow = employeesHired[row];

        int found = -1;
        for (int i = 0; i < oldRow.length; i++) {
            if (oldRow[i] == e) {
                found = i;
                break;
            }
        }
        if (found == -1) {
            return;
        }

        Employee[] newRow = new Employee[oldRow.length - 1];
        int pos = 0;
        for (int i = 0; i < oldRow.length; i++) {
            if (i != found) {
                newRow[pos] = oldRow[i];
                pos++;
            }
        }
        employeesHired[row] = newRow;
    }

    public Employee[] getEmployeesOfType(int type) {
        return employeesHired[type];
    }

    public boolean canHire(Employee e) {
        if (e.getEmployeeType() == Employee.CASHIER && employeesHired[Employee.CASHIER].length >= MAX_CASHIERS) {
            return false;
        }
        return true;
    }

    public int getNumEmployeesHired() {
        int total = 0;
        for (int row = 0; row < employeesHired.length; row++) {
            total += employeesHired[row].length;
        }
        return total;
    }

    // puts all employees from the 2D array into one 1D array for the menu
    public Employee[] getAllEmployees() {
        Employee[] all = new Employee[getNumEmployeesHired()];
        int idx = 0;
        for (int row = 0; row < employeesHired.length; row++) {
            for (int col = 0; col < employeesHired[row].length; col++) {
                all[idx] = employeesHired[row][col];
                idx++;
            }
        }
        return all;
    }

    // picks a random employee of one type or null if empty
    public Employee getRandomEmployee(int type) {
        Employee[] group = employeesHired[type];
        if (group.length == 0) {
            return null;
        }
        return group[(int) (Math.random() * group.length)];
    }

    // each cashier serves level * 25 customers a day
    public int getCashierCapacity() {
        int capacity = 0;
        Employee[] cashiers = employeesHired[Employee.CASHIER];
        for (int i = 0; i < cashiers.length; i++) {
            capacity += cashiers[i].getLevel() * CUSTOMERS_PER_CASHIER_LEVEL;
        }
        return capacity;
    }

    // makes a random job applicant (level 1 to 3)
    public Employee randomApplicant() {
        String applicantName = APPLICANT_NAMES[(int) (Math.random() * APPLICANT_NAMES.length)];
        int type = (int) (Math.random() * Employee.NUM_TYPES);
        int level = (int) (Math.random() * 3) + 1;
        return new Employee(applicantName, type, level);
    }

    // uses Letter's array methods to add and delete mail
    public void addLetter(Letter l) {
        mailbox = Letter.addLetter(mailbox, l);
    }

    public void deleteLetter(Letter l) {
        for (int i = 0; i < mailbox.length; i++) {
            if (mailbox[i] == l) {
                mailbox = Letter.removeLetter(mailbox, i);
                return;
            }
        }
    }

    // backroom stock methods
    public int getStock(int iType) {
        if (iType >= 0 && iType < Shelf.NUM_ITEMS) {
            return backroomStock[iType];
        }
        return 0;
    }

    public void addStock(int iType, int amount) {
        if (iType >= 0 && iType < Shelf.NUM_ITEMS) {
            backroomStock[iType] += amount;
            if (backroomStock[iType] < 0) {
                backroomStock[iType] = 0;
            }
        }
    }

    // moves items from backroom onto a shelf without going over space or stock
    public int fillShelf(Shelf s, int amount) {
        if (amount <= 0 || s.getItemType() == Shelf.BLANK) {
            return 0;
        }
        int type = s.getItemType();
        int moved = amount;
        if (moved > s.getRoom()) {
            moved = s.getRoom();
        }
        if (moved > getStock(type)) {
            moved = getStock(type);
        }
        if (moved > 0) {
            addStock(type, -moved);
            s.setNumStock(s.getNumStock() + moved);
        }
        return moved;
    }

    // moves everything on a shelf back to the backroom
    public void emptyShelf(Shelf s) {
        if (s.getItemType() != Shelf.BLANK && s.getNumStock() > 0) {
            addStock(s.getItemType(), s.getNumStock());
            s.setNumStock(0);
        }
    }

    // fills every shelf that has an item set
    public void stockAllShelves() {
        int totalMoved = 0;
        for (int i = 0; i < shelves.length; i++) {
            if (shelves[i].getItemType() != Shelf.BLANK && shelves[i].getRoom() > 0) {
                int moved = fillShelf(shelves[i], shelves[i].getRoom());
                if (moved > 0) {
                    totalMoved += moved;
                    System.out.println("Stocked " + moved + " " + Shelf.getItemStr(shelves[i].getItemType())
                            + " onto Shelf " + shelves[i].getShelfId() + ".");
                }
            }
        }
        if (totalMoved == 0) {
            System.out.println("No items were moved onto shelves.");
        }
    }

    // adds a new bought shelf to the shelves array
    public void addShelf() {
        if (shelves.length >= Shelf.MAX_SHELVES) {
            return;
        }
        Shelf[] bigger = new Shelf[shelves.length + 1];
        for (int i = 0; i < shelves.length; i++) {
            bigger[i] = shelves[i];
        }
        bigger[shelves.length] = new Shelf();
        shelves = bigger;
    }

    // removes a sold shelf from the shelves array
    public void deleteShelf(Shelf s) {
        int found = -1;
        for (int i = 0; i < shelves.length; i++) {
            if (shelves[i] == s) {
                found = i;
                break;
            }
        }
        if (found == -1) {
            return;
        }
        Shelf[] smaller = new Shelf[shelves.length - 1];
        int pos = 0;
        for (int i = 0; i < shelves.length; i++) {
            if (i != found) {
                smaller[pos] = shelves[i];
                pos++;
            }
        }
        shelves = smaller;
    }

    // buys stock from BulkMart (returns false if you cant afford it)
    public boolean buyStock(int iType, int amount) {
        if (iType < 0 || iType >= Shelf.NUM_ITEMS || amount <= 0) {
            return false;
        }
        double cost = getSupplierPrice(iType) * amount;
        if (bankAccount < cost) {
            return false;
        }
        addCost(cost);
        addStock(iType, amount);
        return true;
    }

    // sells backroom stock back to BulkMart for 75% of supplier price
    public boolean sellStock(int iType, int amount) {
        if (iType < 0 || iType >= Shelf.NUM_ITEMS || amount <= 0 || getStock(iType) < amount) {
            return false;
        }
        addStock(iType, -amount);
        addIncome(getSupplierPrice(iType) * SELL_BACK_RATE * amount);
        return true;
    }

    // console menu for buying stock from BulkMart
    public void buyStock() {
        boolean shopping = true;
        while (shopping) {
            System.out.println();
            System.out.println("BULKMART BUY MENU");
            System.out.println("Bank balance: $" + Main.money(bankAccount));
            for (int i = 0; i < Shelf.NUM_ITEMS; i++) {
                System.out.println((i + 1) + ". " + Shelf.getItemStr(i)
                        + " ($" + Main.money(getSupplierPrice(i))
                        + ") Backroom: " + backroomStock[i]);
            }

            int choice = Main.readInt("Which item do you want to buy? (0 to cancel): ", 0, Shelf.NUM_ITEMS);
            if (choice == 0) {
                shopping = false;
            } else {
                int item = choice - 1;
                int qty = Main.readInt("How many " + Shelf.getItemStr(item) + "? (0 to cancel): ", 0, 10000);
                if (qty > 0) {
                    if (buyStock(item, qty)) {
                        System.out.println("Bought " + qty + " " + Shelf.getItemStr(item) + ".");
                    } else {
                        System.out.println("You cannot afford that.");
                    }
                }
            }
        }
    }

    // console menu for selling backroom stock at 75% value
    public void sellStock() {
        boolean selling = true;
        while (selling) {
            System.out.println();
            System.out.println("BULKMART SELL MENU (75% refund)");
            System.out.println("Bank balance: $" + Main.money(bankAccount));
            for (int i = 0; i < Shelf.NUM_ITEMS; i++) {
                System.out.println((i + 1) + ". " + Shelf.getItemStr(i)
                        + " ($" + Main.money(getSupplierPrice(i) * SELL_BACK_RATE)
                        + ") Backroom: " + backroomStock[i]);
            }

            int choice = Main.readInt("Which item do you want to sell? (0 to cancel): ", 0, Shelf.NUM_ITEMS);
            if (choice == 0) {
                selling = false;
            } else {
                int item = choice - 1;
                int have = getStock(item);
                if (have == 0) {
                    System.out.println("You have no " + Shelf.getItemStr(item) + " in the backroom.");
                } else {
                    int qty = Main.readInt("How many to sell? (0 to cancel, max " + have + "): ", 0, have);
                    if (qty > 0 && sellStock(item, qty)) {
                        System.out.println("Sold " + qty + " " + Shelf.getItemStr(item) + ".");
                    }
                }
            }
        }
    }

    // makes today's customers (dirty store under 50 scares half away)
    public Customer[] generateCustomers() {
        int count = (int) (starRating * CUSTOMERS_PER_STAR) + BASE_CUSTOMERS + (int) (Math.random() * RANDOM_CUSTOMERS);
        if (cleanliness < DIRTY_LEVEL) {
            count = count / 2;
            if (count < 1) {
                count = 1;
            }
            System.out.println("Your store is dirty (" + cleanliness + "/100). Half of today's customers left.");
        }

        Customer[] customers = new Customer[count];
        for (int i = 0; i < customers.length; i++) {
            customers[i] = new Customer(Customer.randomType(starRating));
        }
        return customers;
    }

    // one customer shops through every shelf; if no cashier they leave without buying
    public void customerShops(Customer c, boolean hasCashier) {
        if (!hasCashier) {
            turnedAway++;
            setStarRating(starRating - NO_CASHIER_STAR_PENALTY);
            return;
        }
        double total = 0.0;
        for (int i = 0; i < shelves.length; i++) {
            if (shelves[i].getItemType() != Shelf.BLANK && shelves[i].getNumStock() > 0) {
                total += c.buyItems(shelves[i]);
            }
        }
        addIncome(total);
        if (total > 0) {
            setStarRating(starRating + HAPPY_STAR_BONUS);
        }
    }

    // checks if customer made a mess or threw a fit and calls janitor or security
    public void handleTrouble(Customer c) {
        if (c.makeMess()) {
            Employee janitor = getRandomEmployee(Employee.JANITOR);
            if (janitor == null || !c.interact(janitor)) {
                changeCleanliness(-MESS_DIRT);
                messesToday++;
                if (messesToday == 1) {
                    addLetter(new Letter(this, c));
                }
            }
        }
        if (c.throwsFit()) {
            Employee guard = getRandomEmployee(Employee.SECURITY);
            if (guard == null || !c.interact(guard)) {
                setStarRating(starRating - FIT_STAR_PENALTY);
                fitsToday++;
                if (fitsToday == 1) {
                    addLetter(new Letter(this, c));
                }
            }
        }
    }

    // restockers refill shelves from backroom, 1 stamina per 5 items
    public void restockWithStockers() {
        Employee[] stockers = employeesHired[Employee.RESTOCKER];
        for (int i = 0; i < stockers.length; i++) {
            Employee stocker = stockers[i];
            for (int j = 0; j < shelves.length; j++) {
                if (stocker.getStamina() <= 0) {
                    break;
                }
                if (shelves[j].getItemType() != Shelf.BLANK && shelves[j].getRoom() > 0) {
                    int moved = fillShelf(shelves[j], stocker.getStamina() * ITEMS_PER_STAMINA);
                    if (moved > 0) {
                        // round up so a part of a load still costs 1 stamina
                        stocker.useStamina((int) Math.ceil(moved / (double) ITEMS_PER_STAMINA));
                    }
                }
            }
        }
    }

    public void janitorsClean() {
        Employee[] janitors = employeesHired[Employee.JANITOR];
        if (janitors.length == 0) {
            return;
        }
        int before = cleanliness;
        for (int i = 0; i < janitors.length; i++) {
            int dirt = 100 - cleanliness;
            if (dirt <= 0) {
                break;
            }
            int work = (int) Math.ceil(dirt / (double) CLEAN_PER_STAMINA);
            if (work > janitors[i].getStamina()) {
                work = janitors[i].getStamina();
            }
            janitors[i].useStamina(work);
            changeCleanliness(work * CLEAN_PER_STAMINA);
        }
        if (cleanliness > before) {
            System.out.println("Your janitors cleaned up the store. Cleanliness is now " + cleanliness + "/100.");
        }
    }

    // pays employee wages, shelf maintenance ($10 each), and daily loan interest ($300)
    public void payBills() {
        int wages = 0;
        Employee[] all = getAllEmployees();
        for (int i = 0; i < all.length; i++) {
            wages += all[i].getWage();
        }
        int maintenance = shelves.length * SHELF_MAINTENANCE;
        double interest = 0.0;
        if (debt < 0) {
            interest = LOAN_INTEREST;
        }

        addCost(wages + maintenance + interest);
        System.out.println();
        System.out.println("Daily bills:");
        System.out.println("Wages: $" + wages);
        System.out.println("Shelf maintenance: $" + maintenance);
        System.out.println("Loan interest: $" + Main.money(interest));
        // if bank goes negative add the shortage to debt
        if (bankAccount < 0) {
            double shortage = Math.abs(bankAccount);
            debt += bankAccount;
            bankAccount = 0.0;
            System.out.println("Not enough money for bills! $" + Main.money(shortage) + " added to your debt.");
        }
    }

    // runs one full day cycle at the store
    public void openStore() {
        // 1. next day, reset daily money and staff stamina
        day++;
        dailyIncome = 0.0;
        dailyCosts = 0.0;
        for (int row = 0; row < employeesHired.length; row++) {
            for (int col = 0; col < employeesHired[row].length; col++) {
                employeesHired[row][col].resetStamina();
            }
        }
        System.out.println();
        System.out.println("DAY " + day + ": " + name + " IS OPEN");

        // 2. stock all shelves before customers come in
        stockAllShelves();

        // 3. generate customers and check cashier capacity
        Customer[] customers = generateCustomers();
        int capacity = getCashierCapacity();
        int served = 0;
        turnedAway = 0;
        messesToday = 0;
        fitsToday = 0;
        System.out.println(customers.length + " customers visited today (cashier capacity: " + capacity + ").");

        // 4. each customer shops, causes trouble, and restockers refill
        for (int i = 0; i < customers.length; i++) {
            boolean hasCashier = served < capacity;
            customerShops(customers[i], hasCashier);
            if (hasCashier) {
                served++;
            }
            handleTrouble(customers[i]);
            restockWithStockers();
        }
        if (turnedAway > 0) {
            System.out.println(turnedAway + " customers had no cashier, put everything back, and left. Hire more cashiers!");
        }
        if (messesToday > 0) {
            System.out.println("Customers made " + messesToday + " messes. Cleanliness is now " + cleanliness + "/100.");
        }
        if (fitsToday > 0) {
            System.out.println("Customers threw " + fitsToday + " fits.");
        }
        janitorsClean();
        if (cleanliness < DIRTY_LEVEL) {
            setStarRating(starRating - (DIRTY_LEVEL - cleanliness) * DIRTY_STAR_PENALTY);
            System.out.println("Your store is dirty and customers noticed. Hire janitors to clean it!");
        }
        System.out.println("Star rating is now " + getStarRating() + ".");

        // 5. pay bills and run insurance, crime, achievements, and quests
        payBills();
        insurance.payPremium(this);
        insurance.dailyCrimeCheck(this);
        Achievement.checkAll(achievements, this);

        if (activeQuest != null && activeQuest.isActive()) {
            activeQuest.checkProgress(this);
        } else if (Math.random() < QUEST_CHANCE) {
            activeQuest = Quest.randomQuest(this);
            addLetter(activeQuest.makeLetter(this));
            System.out.println("A new quest arrived in your mailbox!");
        }

        // 6. print day summary and send new mail
        printDaySummary();
        addLetter(new Letter(this, randomApplicant()));
        if (debt < 0 && day % DEBT_LETTER_DAYS == 0) {
            addLetter(new Letter(this));
        }
    }

    // display methods for Main and openStore
    public void showStats() {
        System.out.println(name + " (Day " + day + ")");
        System.out.println("Bank balance: $" + Main.money(bankAccount));
        System.out.println("Debt owed: $" + Main.money(Math.abs(debt)));
        System.out.println("Star rating: " + getStarRating() + "/5.0");
        System.out.println("Cleanliness: " + cleanliness + "/100");
        System.out.println("Employees: " + getNumEmployeesHired());
        System.out.println("Shelves: " + shelves.length + "/" + Shelf.MAX_SHELVES);
    }

    public void showInventory() {
        System.out.println("BACKROOM INVENTORY");
        System.out.println("Bank balance: $" + Main.money(bankAccount));
        for (int i = 0; i < Shelf.NUM_ITEMS; i++) {
            System.out.println(Shelf.getItemStr(i) + ": " + backroomStock[i]);
        }
    }

    public void printShelves(Shelf[] s) {
        for (int i = 0; i < s.length; i++) {
            System.out.println((i + 1) + ". " + s[i]);
        }
    }

    public void printDaySummary() {
        System.out.println();
        System.out.println("DAY " + day + " SUMMARY");
        System.out.println("Income: $" + Main.money(dailyIncome));
        System.out.println("Costs: $" + Main.money(dailyCosts));
        System.out.println("Profit: $" + Main.money(dailyIncome - dailyCosts));
        System.out.println();
        showStats();
    }
}

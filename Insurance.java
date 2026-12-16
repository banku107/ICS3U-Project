public class Insurance {
    // handles crime in the store and the insurance that covers it

    // kinds of crime:
    // robbery: random person steals some money and security guards make it less likely
    // employee theft: employee with criminal record steals some of your money and gets fired

    // if you are insured then you get the money back and some bonus
    // daily payments goes up after every claim. claiming is optional

    public static final int STARTING_PREMIUM = 40; // cost per day to be insured
    public static final double PREMIUM_INCREASE = 1.5; // premium goes up 50% after each claim
    public static final double PAYOUT_BONUS = 0.2; // insurance pays back 20% extra than losses
    public static final double ROBBERY_CHANCE = 0.05; // 5% chance of robbery each day
    public static final double SEC_PROT = 0.01; // each guard lowers chance of robbery by 1%
    public static final double EMP_THEFT_CHANCE = 0.1; // 10% chance for criminal employee to steal
    public static final double ROBBERY_PERCENT = 0.2; // robber takes 20% to 40% of the bank
    public static final int MIN_THEFT = 50;
    public static final int MAX_THEFT = 200;

    private boolean insured;
    private int preem;
    private int claims;

    public Insurance() {
        insured = false;
        preem = STARTING_PREMIUM;
        claims = 0;
    }

    // charge the daily premium. if player can't afford it, the insurance will get cancelled
    public void payPremium(Supermarket store) {
        if (!insured) {
            return;
        }
        if (store.getBankAccount() >= preem) {
            store.addCost(preem);
            System.out.println("Insurance payment today: $" + preem);
        } else {
            insured = false;
            System.out.println("You couldn't afford your insurance bro-(COUGH)-ke(COUGH). Looks like it's cancelled :/");
        }
    }

    // runs at end of every day and checks for robber or employee thief

    public void dailyCrimeCheck(Supermarket store) {
        checkForRobbery(store);
        checkEmployeeTheft(store);
    }

    // robber can break in and steal 20-40% of bank account

    public void checkForRobbery(Supermarket store) {
        // every guard makes robbery less likely

        int guards = store.getEmployeesOfType(Employee.SECURITY).length;
        double chance = ROBBERY_CHANCE - guards * SEC_PROT;

        if (Math.random() < chance && store.getBankAccount() > 0) {
            double percent = ROBBERY_PERCENT + Math.random() * ROBBERY_PERCENT;
            int stolen = (int) (store.getBankAccount() * percent);
            store.setBankAccount(store.getBankAccount() - stolen);
            System.out.println();
            System.out.println("YOUR STORE GOT ROBBED!! BROOOO!!! THE ROBBER TOOK $" + stolen + "!");
            String body = "Last night a sussy bwoi broke into your store and stole $" + stolen + ".\n"
                    + "You should hire more guards to keep your store safe";
            store.addLetter(new Letter(store, "ROBBERY REPORT", "Police Department", body));
            fileClaim(store, stolen); // claim your insurance
        }
    }

    // employees with criminal record might steal stuff from the register
    // if they steal then they get caught and fired
    public void checkEmployeeTheft(Supermarket store) {
        Employee[] all = store.getAllEmployees();

        for (int i = 0; i < all.length; i++) {
            Employee e = all[i];
            if (e.hasCriminalRecord() && Math.random() < EMP_THEFT_CHANCE) {
                int stolen = MIN_THEFT + (int) (Math.random() * (MAX_THEFT - MIN_THEFT + 1));
                // can't steal more than what the store has
                if (stolen > store.getBankAccount()) {
                    stolen = (int) store.getBankAccount();
                }
                store.setBankAccount(store.getBankAccount() - stolen);
                store.deleteEmployee(e);

                System.out.println();
                System.out.println(e.getName() + " the " + e.getTypeStr() + " was caught stealing $" + stolen + ". They got fired on the spot!!");
                String body = "Your " + e.getTypeStr() + " " + e.getName() + " got caught on camera taking $" + stolen + " from the register.\nThey got fired... Maybe check those criminal records next time";
                store.addLetter(new Letter(store, "THEFT REPORT", "Store Security Cameras", body));
                fileClaim(store, stolen);
            }
        }
    }

    // if ur insured then you get paid back and bonus, if not too bad
    public void fileClaim(Supermarket store, int amountLost) {
        if (amountLost <= 0) {
            return;
        }
        if (!insured) {
            System.out.println("You aren't insured so that money is gone for good...");
            return;
        }
        int payout = (int) (amountLost * (1 + PAYOUT_BONUS));
        store.setBankAccount(store.getBankAccount() + payout);
        claims++;
        preem = (int) (preem * PREMIUM_INCREASE);

        System.out.println("Your insurance paid you $" + payout + " for the loss");
        System.out.println("Your insurance payment went up to $" + preem + "/day");
        String body = "We've paid you $" + payout + " for the loss of $" + amountLost + ".\n"
                + "Because you made a claim, your daily payment is now $" + preem + ".";
        store.addLetter(new Letter(store, "INSURANCE PAYOUT", "Wakanda Insurance", body));
    }

    // print the insurance info and lets the player buy or cancel it

    public void insuranceMenu() {
        System.out.println();
        System.out.println(" WAKANDA INSURANCE ");
        if (insured) {
            System.out.println("You are insured. Daily payment: $" + preem + ". Claims made: " + claims);
            int choice = Main.readInt("1. Cancel insurance     0. Back:", 0, 1);
            if (choice == 1) {
                insured = false;
                System.out.println("Your insurance has now been cancelled");
            }
        } else {
            System.out.println("You are not insured at the moment");
            System.out.println("For $" + preem + "/day, if you get robbed we pay back what got stolen plus " + (int) (PAYOUT_BONUS * 100) + "% extra.");
            System.out.println("(Each claim will raise your premium by " + (int) ((PREMIUM_INCREASE - 1) * 100) + "%.)");
            int choice = Main.readInt("1.Buy insurance    0.Back: ", 0, 1);
            if (choice == 1) {
                insured = true;
                System.out.println("You are now insured!");
            }
        }
    }

    public boolean isInsured() {
        return insured;
    }

    public int getPremium() {
        return preem;
    }

    public void setInsured(boolean insured) {
        this.insured = insured;
    }
}

public class Quest {
    public static final int MONEY = 0; // have at least this much money in the bank
    public static final int STARS = 1; // reach this star rating
    public static final int HIRE = 2; // have at least this many employees
    public static final int SHELVES = 3; // have at least this many shelves
    public static final int NUM_TYPES = 4;

    // people who send the quests
    private static final String[] NPC = {"David", "Liam", "Javis", "Arush", "Shiv", "Brian", "James", "Avik"};

    private int type;
    private double target;
    private int deadlineDay;
    private int reward;
    private String giver;
    private boolean completed;
    private boolean failed;

    public Quest(int t, double ta, int dlD, int r, String g) {
        this.type = t;
        this.target = ta;
        this.deadlineDay = dlD;
        this.reward = r;
        this.giver = g;
        completed = false;
        failed = false;
    }

    // make random quest that is little harder than where store currently is progressed till
    // so it is always possible but will take more work
    public static Quest randomQuest(Supermarket store) {
        int type = (int) (Math.random() * NUM_TYPES);
        String giver = NPC[(int) (Math.random() * NPC.length)];
        int days = 3 + (int) (Math.random() * 5); // give anywhere from 3 to 7 days to finish the quest
        int deadline = Supermarket.getDay() + days;
        int reward = 200 + (int) (Math.random() * 7) * 100; // reward from 200 to 800
        double target;

        if (type == MONEY) {
            // 500 to 1500 more than they have at the moment and is rounded to nearest 100
            target = Math.round((store.getBankAccount() + 500 + Math.random() * 1000) / 100) * 100;
        } else if (type == STARS) {
            target = store.getStarRating() + 0.5; // half a star better than now
            if (target > 5) {
                target = 5;
            }
        } else if (type == HIRE) {
            target = store.getNumEmployeesHired() + 1 + (int) (Math.random() * 2); // 1 or 2 more
        } else {
            target = store.getShelves().length + 1;
            // cant ask for more shelves than max so it will ask for money instead
            if (target > Shelf.getMaxShelves()) {
                type = MONEY;
                target = Math.round((store.getBankAccount() + 1000) / 100) * 100;
            }
        }

        return new Quest(type, target, deadline, reward, giver);
    }

    // will describe goal in words
    public String getGoal() {
        if (type == MONEY) {
            return "Have $" + (int) target + " in your account";
        } else if (type == STARS) {
            return "Reach " + target + " stars";
        } else if (type == HIRE) {
            return "Have " + (int) target + " employees";
        } else {
            return "Have " + (int) target + " shelves";
        }
    }

    // check if goal has been reached
    public boolean isGoalReached(Supermarket store) {
        if (type == MONEY) {
            return store.getBankAccount() >= target;
        } else if (type == STARS) {
            return store.getStarRating() >= target;
        } else if (type == HIRE) {
            return store.getNumEmployeesHired() >= target;
        } else {
            return store.getShelves().length >= target;
        }
    }

    // runs at the end of every day
    // pays reward if goal is reached or fails if deadline has passed
    public void checkProgress(Supermarket store) {
        if (completed || failed) {
            return; // quest is already over so there is nothing to do
        }
        if (isGoalReached(store)) {
            completed = true;
            store.setBankAccount(store.getBankAccount() + reward);
            System.out.println("QUEST COMPLETE!" + giver + " is happy with your work and paid you $" + reward + "!");
        } else if (Supermarket.getDay() >= deadlineDay) {
            failed = true;
            System.out.println("Quest failed :( You didn't finish the request on time and now " + giver + " is sad D:");
        }
    }

    // quest is active if it hasn't been completed or failed yet
    public boolean isActive() {
        return !completed && !failed;
    }

    // letter NPC will send to player
    public Letter makeLetter(Supermarket store) {
        String body = "I have a favor to ask. \n" + getGoal() + " by day " + deadlineDay + ".\n"
                + "If you can pull this off, I will pay you $" + reward + ".";
        return new Letter(store, "QUEST", giver, body);
    }

    public int getDaysLeft() {
        return deadlineDay - Supermarket.getDay();
    }

    public int getReward() {
        return reward;
    }

    @Override
    public String toString() {
        return giver + ": " + getGoal() + " by day " + deadlineDay
                + " (" + getDaysLeft() + " days left, reward $" + reward + ")";
    }
}

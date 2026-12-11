public class Employee extends Person {

    private static int numEmployees = 0;

    public static final int CASHIER = 0;
    public static final int RESTOCKER = 1;
    public static final int JANITOR = 2;
    public static final int SECURITY = 3;
    public static final int NUM_TYPES = 4;

    public static final int BASE_WAGE = 20;
    public static final int WAGE_PER_LEVEL = 10;
    public static final int STAMINA_PER_LEVEL = 10;
    public static final int MAX_LEVEL = 10;
    public static final int MIN_AGE = 16;
    public static final int MAX_AGE = 65;

    private int type;
    private int level;
    private int stamina;
    private int dayHired;

    // name type and level get passed in, age and cleanliness are random
    public Employee(String name, int type, int level) {
        super();
        setName(name);
        setCleanliness((int) (Math.random() * MAX_CLEANLINESS) + 1);
        setAge((int) (Math.random() * (MAX_AGE - MIN_AGE + 1)) + MIN_AGE);

        // if the type isnt a real one they become a cashier
        if (type < 0 || type >= NUM_TYPES) {
            type = CASHIER;
        }
        this.type = type;

        this.level = 1;
        setLevel(level);
        stamina = getMaxStamina();
        dayHired = 0;
        numEmployees++;
    }

    public void setDayHired(int dayHired) {
        this.dayHired = dayHired;
    }

    public int getDayHired() {
        return dayHired;
    }

    public int getLevel() {
        return level;
    }

    // static so its shared, counts every employee ever made
    public static int getNumEmployees() {
        return numEmployees;
    }

    // lvl has to be 1-10 or else nothing changes
    public void setLevel(int l) {
        if (l >= 1 && l <= MAX_LEVEL) {
            level = l;
        }
        // if the lvl went down they cant keep more stamina then the new max
        if (stamina > getMaxStamina()) {
            stamina = getMaxStamina();
        }
    }

    // give raise, stops at lvl 10
    public void levelUp() {
        if (level < MAX_LEVEL) {
            level++;
        }
    }

    public int getEmployeeType() {
        return type;
    }

    // pay per day. lvl 1 is 30, goes up 10 every lvl
    public int getWage() {
        return BASE_WAGE + WAGE_PER_LEVEL * level;
    }

    public int getMaxStamina() {
        return STAMINA_PER_LEVEL * level;
    }

    public int getStamina() {
        return stamina;
    }

    // working uses up stamina, cant go under 0
    public void useStamina(int amount) {
        stamina -= amount;
        if (stamina < 0) {
            stamina = 0;
        }
    }

    // full again for the next day
    public void resetStamina() {
        stamina = getMaxStamina();
    }

    // turns the type number into the word
    public String getTypeStr() {
        if (type == CASHIER) {
            return "cashier";
        }
        else if (type == RESTOCKER) {
            return "restocker";
        }
        else if (type == JANITOR) {
            return "janitor";
        }
        else if (type == SECURITY) {
            return "security";
        }
        return "unknown";
    }

    // person info first then new job stuff added on
    @Override
    public String toString() {
        return super.toString() + ", " + getTypeStr() + ", level " + level + ", wage $" + getWage() + ", stamina " + stamina + "/" + getMaxStamina();
    }
}

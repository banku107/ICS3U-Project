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
    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 10;
    public static final int MIN_AGE = 16;
    public static final int MAX_AGE = 65;
    public static final int CRIMINAL_ODDS = 5;

    private int type;
    private int level;
    private int stamina;
    private int dayHired;
    private boolean criminalRecord;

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

        this.level = MIN_LEVEL;
        setLevel(level);
        stamina = getMaxStamina();
        dayHired = 0;

        // 1 in 5 employees has a criminal record
        int recordRoll = (int) (Math.random() * CRIMINAL_ODDS);
        if (recordRoll == 0) {
            criminalRecord = true;
        }
        else {
            criminalRecord = false;
        }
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

    public static int getNumEmployees() {
        return numEmployees;
    }

    // lvl has to be 1-10 or else nothing changes
    public void setLevel(int l) {
        if (l >= MIN_LEVEL && l <= MAX_LEVEL) {
            level = l;
        }
        // if the lvl went down they cant keep more stamina then the new max
        if (stamina > getMaxStamina()) {
            stamina = getMaxStamina();
        }
    }

    // true if they got the raise, false if they were already max lvl
    public boolean levelUp() {
        if (level >= MAX_LEVEL) {
            return false;
        }
        level++;
        return true;
    }

    public boolean hasCriminalRecord() {
        return criminalRecord;
    }

    public int getEmployeeType() {
        return type;
    }

    public int getWage() {
        return BASE_WAGE + WAGE_PER_LEVEL * level;
    }

    public int getMaxStamina() {
        return STAMINA_PER_LEVEL * level;
    }

    public int getStamina() {
        return stamina;
    }

    public void useStamina(int amount) {
        stamina -= amount;
        if (stamina < 0) {
            stamina = 0;
        }
    }

    public void resetStamina() {
        stamina = getMaxStamina();
    }

    public String getTypeStr() {
        return getTypeStr(type);
    }

    // same thing but you give it the type number, so it works without a employee
    public static String getTypeStr(int type) {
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

    // quick version for the menus so it doesnt print the whole resume
    public String shortInfo() {
        return getName() + " the " + getTypeStr() + ", lvl " + level;
    }

    @Override
    public String toString() {
        String info = super.toString() + ", " + getTypeStr() + ", level " + level;
        info += ", wage $" + getWage() + ", stamina " + stamina + "/" + getMaxStamina();
        if (criminalRecord) {
            info += ", has a criminal record";
        }
        return info;
    }
}

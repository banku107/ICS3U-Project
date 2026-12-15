public class Customer extends Person{

    private int consumerism;
    private int irritability;
    private int type;

    public static final int AVERAGE_JOE = 0;
    public static final int KAREN = 1;
    public static final int HOBO = 2;
    public static final int TROUBLEMAKER = 3;
    public static final int MILLIONAIRE = 4;

    public static final int MAX_AGE = 100;
    public static final int GOOD_CHANCE_PER_STAR = 15;
    public static final int MILLIONAIRE_ODDS = 5;
    public static final int NUM_BAD_TYPES = 3;
    public static final int BASE_SUCCESS = 50;
    public static final int SUCCESS_PER_LEVEL = 5;
    public static final int STAMINA_PER_JOB = 1;
    public static final int TROUBLE_ROLL = 30;
    public static final int CONSUMERISM_PER_ITEM = 2;

    public Customer (int t) {

        super();
        type = t;

        switch (t) {
            case KAREN:
                setName("Karen");
                consumerism = 4;
                irritability = 8;
                setCleanliness(6);
                break;

            case HOBO:
                setName("Hobo");
                consumerism = 0;
                irritability = 1;
                setCleanliness(2);
                break;

            case TROUBLEMAKER:
                setName("Troublemaker");
                consumerism = 2;
                irritability = 6;
                setCleanliness(0);
                break;

            case MILLIONAIRE:
                setName("Millionaire");
                consumerism = 10;
                irritability = 1;
                setCleanliness(10);
                break;

            // anything else is average joe
            default:
                type = AVERAGE_JOE;
                setName("Average Joe");
                consumerism = 5;
                irritability = 2;
                setCleanliness(7);
                break;
        }

        setAge((int) (Math.random() * MAX_AGE) + 1);
    }

    // picks a random customer type, more stars = more good customers
    public static int randomType(double starRating) {
        int goodChance = (int) (starRating * GOOD_CHANCE_PER_STAR);
        int roll = (int) (Math.random() * 100);

        if (roll < goodChance) {
            // 1 in 5 good ones is a millionaire
            if ((int) (Math.random() * MILLIONAIRE_ODDS) == 0) {
                return MILLIONAIRE;
            }
            return AVERAGE_JOE;
        }

        int bad = (int) (Math.random() * NUM_BAD_TYPES);
        if (bad == 0) {
            return KAREN;
        }
        else if (bad == 1) {
            return HOBO;
        }
        return TROUBLEMAKER;
    }

    // customer takes stuff off one shelf, returns how much money they owe for it
    // cheaper then market price = they buy more, more expensive = they buy less
    public double buyItems(Shelf s) {
        int item = s.getItemType();
        if (item == Shelf.BLANK) {
            return 0;
        }

        double price = Supermarket.getPrice(item);
        double market = Supermarket.getMarketPrice(item);

        // ratio is over 1 when im cheaper then market. its multiplied twice so price matters more
        double ratio = market / price;
        int amount = (int) (consumerism * ratio * ratio / CONSUMERISM_PER_ITEM);

        // cant buy more then whats on the shelf
        if (amount > s.getNumStock()) {
            amount = s.getNumStock();
        }

        s.setNumStock(s.getNumStock() - amount);
        return amount * price;
    }

    // dirtier customer = more chance of mess, true means they made a mess
    // rolls out of 30 now, out of 10 was way too many messes in one day
    public boolean makeMess() {
        int roll = (int) (Math.random() * TROUBLE_ROLL);
        return roll < MAX_CLEANLINESS - getCleanliness();
    }

    public boolean throwsFit() {
        int roll = (int) (Math.random() * TROUBLE_ROLL);
        return roll < irritability;
    }

    // janitor or security trys to deal with the customer, true if it worked
    public boolean interact(Employee e) {
        if (e.getStamina() <= 0) {
            return false;
        }
        e.useStamina(STAMINA_PER_JOB);

        int chance = BASE_SUCCESS + SUCCESS_PER_LEVEL * e.getLevel();
        int roll = (int) (Math.random() * 100);
        return roll < chance;
    }

    public int getType() {
        return type;
    }

    public int getConsumerism() {
        return consumerism;
    }

    public void setConsumerism(int c) {
        consumerism = c;
    }

    public int getIrritability() {
        return irritability;
    }

    public void setIrritability(int i) {
        irritability = i;
    }
}

public  class Quest {
    public static final int MONEY = 0; // should have atleast this much money in the bank
    public static final int STARS = 1; // should have atleast 1 star
    public static final int HIRE = 2; //  should have atleast 2 employees
    public static final int SHELVES = 3; // should have atleast 3 shelves
    public static final int NUM_TYPES = 4;

    //people who send the quests
    private static final String[] NPC = {"David", "Liam",  "Javis", "Arush", "Shiv", "Brian", "James", "Avik"};
    
    private int type;
    private double target;
    private int deadlineDay;
    private int reward;
    private String giver;
    private boolean completed;
    private boolean failed;

    public Quest(int t, double ta, int dlD, int r, String g){
        this.type = t;
        this.target = ta;
        this.deadlineDay = dlD;
        this.reward = r;
        this.giver = g;
        completed = false;
        failed = false;

    }

    // make random quest that is little harder than where store currently is progressed till
    // so always is possible but wil take more work
    public static int Quest randomQuest(Supermarket store){
        int type = (int)(Math.random() *NUM_TYPES);
        String giver = NPC[(int)(Math.random()*NPC.length)];
        int days = 3 + (int)(Math.random()*5); // give anywhere from 3 to 5 days to finish the quest
        int deadline = Supermarket.getDay()+days;
        int reward = 200+(int)(Math.random()*7)*100; // reward from 200 to 800
        double target;
    }


    
}

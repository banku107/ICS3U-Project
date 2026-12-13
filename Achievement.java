public class Achievement {
        public static final int FIRST_PROFIT = 0; //  ID for each achievement
        public static final int RICH = 1;
        public static final int FIVE_STARS = 2;
        public static final int BIG_TEAM = 3;
        public static final int SURVIVOR = 4;
        public static final int DEBT_DESTROYER = 5;
        public static final int SHELF_MAXXED = 6;

        private int id;
        private String name;
        private String description;
        private int reward;
        private boolean unlocked;


        public Achievement(int id,String n, String desc, int r){
            this.id = id;
            this.name = n;
            this.description = desc;
            this.reward = r;
            unlocked = false; //everything starts locked


        }

        //makes every achievement in game and returns them as elements in array
        public static Achievement[] createAll(){
            Achievement[] list = new Achievement[7];
            list[0] = new Achievement(FIRST_PROFIT, "Making money", "Make a profit in a single day", 100);
            list[1] = new Achievement(RICH, "Big Bank", "Have $10,000 in your bank account", 1000);
            list[2] = new Achievement
        }

}

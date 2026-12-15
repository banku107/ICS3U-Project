public class Achievement {
        public static final int FORWARDS_EVER = 0; //  ID for each achievement
        public static final int RICH = 1;
        public static final int JFS = 2; // just for stars
        public static final int BIG_TEAM = 3; // for hiring max employees
        public static final int SURVIVOR = 4; // for surviving for a whole month with the store
        public static final int DEBT_DESTROYER = 5; // paying off 10k in debt
        public static final int SHELF_MAXXER = 6; // have 10 shelves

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
            list[0] = new Achievement(FORWARDS_EVER, "Making money", "Make a profit in a single day", 100);
            list[1] = new Achievement(RICH, "Big Bank", "Have $10,000 in your bank account", 1000);
            list[2] = new Achievement(JFS, "Five Star Service", "Reach 5 star rating", 750);
            list[3] = new Achievement(BIG_TEAM, "Big Team", "Have 10 employees at once", 400);
            list[4] = new Achievement(SURVIVOR, "Survivor", "Keep store open for 30 days", 600);
            list[5] = new Achievement(DEBT_DESTROYER, "Chipping away", "Pay off $10,000 of debt", 1000);
            list[6] = new Achievement(SHELF_MAXXER, "Shelf Empire","Own 10 shelves", 500);
            return list;
        }

        //check if store reached achievement goal
        public boolean isReached(Supermarket store){
            switch(id){
                case FORWARDS_EVER:
                    return store.getDailyIncome()>store.getDailyCosts();
                case RICH:
                    return store.getBankAccount()>=10000;
                case JFS:
                    return store.getStarRating()>=5;
                case BIG_TEAM:
                    return store.getNumEmployeesHired()>=10;
                case SURVIVOR:
                    return Supermarket.getDay()>=30;
                case DEBT_DESTROYER:
                    return store.getDebt()>=-40000;
                case SHELF_MAXXER:
                    return store.getShelves().length>=10;
                default:
                    return false;
            }
        }

        //goes through every achievement and unlocks the new ones
        //gives reward, prints message and retuns how many achievements how much goes unlocked today
        public static int checkAll(Achievement[] list, Supermarket store){
            int newOnes = 0;
            for(int i = 0;i<list.length;i++){
                //only check those that haven't been unlocked yet
                if(!list[i].unlocked && list[i].isReached(store)){
                    list[i].unlocked = true;
                    store.setBankAccount(store.getBankAccount()+list[i].reward);
                    System.out.println("ACHIEVEMENT UNLOCKED! "+list[i].name+" ($"+list[i].reward+")");
                    newOnes++;
                }
                
            }

            return newOnes;
        }

        //prints every achievement and whether it has been unlocked yet
        public static void printAll(Achievement[] list){
            int count = 0;
            for (int i = 0; i<list.length;i++){
                if(list[i].unlocked){
                    count++;
                }
            }
            System.out.println("ACHIEVEMENTS ("+count +"/"+list.length+")");
            // print every achievement, [X] if unlocked
            for (int i = 0; i<list.length;i++){
                System.out.println(list[i]);
            }

        }

        public String getName(){
            return name;

        }

        public int getReward(){
            return reward;
        }

        public boolean isUnlocked(){
            return unlocked;
        }

        //a line for the menu like "[X] JFS - Have 10000 in your bank account"

        @Override
        public String toString(){
            String box = "[ ]";
            if(unlocked){
                box = "[X]";

            }
            return box + " " + name + "-" + description + " ($"+reward+")";
            
        }

}

public class Insurance {
    //handles crime in the store and the insurance that covers it
    

    //kinds of crime:
    //robbery: random person steals some money and security guards make it less likely
    // employee theft: employee with criminal record steals some of your money and gets fired

    //if you are insured then you get the money back and some bonus
    //daily payments goes up after every claim. claiming is optional

    public static final int STARTING_PREMIUM = 40; // cost per day to be insured
    public static final double PREMIUM_INCREASE = 1.5; // premium goes up 50% after each
    public static final double PAYOUT_BONUS = 0.2; // insurance pays back 20% extra than losses
    public static final double ROBBERY_CHANCE = 0.05; // 5% chance of robbery each day
    public static final double SEC_PROT = 0.01; // each guard lowers chance of robbery by 1%
    public static final double EMP_THEFT_CHANCE = 0.1; // 10% chance for criminal employee to steal

    private boolean insured;
    private int preem;
    private int claims;

    public Insurance(){
        insured = false;
        preem = STARTING_PREMIUM;
        claims = 0;

    }

    //charge the daily premium. if player can't afford it, the insurance will get cancelled
    public void payPremium(Supermarket store){
        if(!insured){
            return;
        }
        if(store.getBankAccount()>=premium){
            store.getBankAccount(sot.)
        }
    }
    
}

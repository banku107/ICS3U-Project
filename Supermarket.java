public class Supermarket{
 /* Holds store data:
    
Name, 
bank account, 
debt
star rating,
 cleanliness, 
shelves, 
backroom shelf 
Prices
Hired employees

Methods: 
buyStock
sellStock
hireEmployee
fireEmployee
openStore (runs day cycle)
stockShelves

Objects: 
store


*/

public Supermarket (int day, String name, double bankAccount, double debt, double storeRating){

    this.day = day;
    this.name = name;
    this.bankAccount = bankAccount;
    this.debt = debt;
    this.storeRating = storeRating;
    
}
private double storeRating = 3.0; // Your supermarket starts at a 3 star rating (1-5 rating system)


//constants
public static final double EGGS_STORE_PRICE = 7.99;
public static final double CARROT_STORE_PRICE = 3.99;
//conditions for the day system
public static final int LOSS_DEBT_CONDITION = -100000;

//names for potential job application/employees
private static final String[] APPLICANTS_NAMES = {"Arush", "Javis", "Liam", "Shiv", "Joe", "Jeff", "Robert"};
//open store, start of day cycle.

//rough skeleton
public void openStore(){


    System.out.println("Opened, it is currently:" + getDay())
}
//setters:
public static void setDay(int day) {
}
//getters:
public static int getDay(){
    return 
}
private boolean isGameOver(){
    if debt == LOSS_DEBT_CONDITION{
        return true;
    }
    else{
        return false;
    }
}
}
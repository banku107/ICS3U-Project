import java.util.Scanner;

public class Main{
    // win is when they pay off debt
    // lose is when their debt reaches 100k or above

    static Supermarket store;// player's store
    Scanner console = new Scanner(System.in);
    public static void main(String[] args){
        System.out.println("=====================================");
        System.out.println("     WELCOME TO SUPERMARKET TYCOON");
        System.out.println("=====================================");
        System.out.println("You just inherited a supermarket... and $50,000 of debt.");
        System.out.println("Pay it off before it reaches $100,000. Good luck!");
        System.out.println();

        // ask for name of store. If just enter is pressed, give it default name
        System.out.println("What is the name of your store?");
        String name = input.nextLine();
        if(name.equals("")){
            name = "Aura-Mart";

        }
        //create store(sets up debt, shelves, money and first cashier)
        store = new Supermarket(name);

        System.out.println();
        System.out.println("Tip: your shelves start empty. Pick items to stock them up!");
        System.out.println("buy stock from the BulkMart and then open the store with new merch");


        //main gameplay loop
        boolean playing = true;

        while(playing){
            printMainMenu();
        }
        
        
        //check 
    }
    public static void  printMainMenu(){
        System.out.println();
        //top : Store name, day, money and rating

        System.out.println("===== " +  store.getName() + " Day: "+ Supermarket.getDay() + " $ "+money(store.getBankAccount()) + " " +store.getStarRating() + " starts =====");
        System.out.println("1. Open the store to play the next day");
        System.out.println("2. View stats and inventory");
        System.out.println("3. Buy Stock");
        System.out.println("4. Seel stock to mart(lower rates)");
        System.out.println("5. Manage shelves");
        System.out.println("6. Set prices");
        System.out.println("7. Employee management");
        System.out.println("8. Check mail (" + store.getMailBox().length + ")");
        System.out.println("0. Quit");
    }
}


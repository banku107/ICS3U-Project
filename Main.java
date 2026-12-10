import java.util.Scanner;

public class Main{
    // win is when they pay off debt
    // lose is when their debt reaches 100k or above

    static Supermarket store;// player's store
    Scanner console = new Scanner(System.in);
    public static void main(String[] args){
        System.out.println("");
        System.out.println("WELCOME TO SUPERMARKET TYCOON");
        System.out.println("");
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
            int choice = readInt("Choose an option", 0, 8);


            //send the player whatever choice they picked
            switch(choice){
                case 1:
                    store.openStore();

                    // check if game is over every day

                    if(store.isGameOver()){
                        System.out.println();
                        System.out.println(" GAME OVER ");
                        System.out.println("Your debt reached $"+Math.abs(store.getDebt())+ ". The loan sharks are here!" );
                        System.out.println("You lasted " + Supermarket.getDay() + " days");

                    }else if(store.isDebtFree()){
                        System.out.println();
                        System.out.println("YOU WIN!");
                        System.out.println("You paid off all your debt in "+ Supermarket.getDay() + " days");
                        playing = false;

                    }
                        break;
                case 2: 
                        // show everything about the store at one
                        System.out.println();
                        store.showStats();
                        System.out.println();
                        store.showInventory();
                        System.out.println();
                        store.printShelves(store.getShelves());
                        break;
                        
                case 3:
                        //stock buy menu
                        store.buyStock();
                        break;
                case 4:
                        // stock sell menu from stock buyer(lower price sell)
                        store.sellStock();
                        break;
                case 5:
                        shelfMenu();
                        break;
                case 6:
                        priceMenu();
                        break;
                case 7:
                        employeeMenu();
                        break;
                case 8:
                        mailboxMenu();
                        break;
                    
;

                        
            }
            System.out.println();
            System.out.println("Thanks for playing"); 
            



        }
        
        
        //check 
    }
    public static void  printMainMenu(){
        System.out.println();
        //top : Store name, day, money and rating

        System.out.println(" " +  store.getName() + " Day: "+ Supermarket.getDay() + " $ "+money(store.getBankAccount()) + " " +store.getStarRating() + " stars");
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


    // ask for whole number betwen max and min
    //keep asking until user will type 
    public static int readInt(String prompt, int min, int max){
        while(true){
            System.out.println(prompt);
            String line = input.nextLine(); // read whole line and avoid nextInt and nextLine skipping
            try{
                //parse input into ints
                // catch will get any exceptions
                int num = Integer.parseInt(line.trim());
                if(num>=min && num<=max){
                    return num;
                }



            }catch(Exception e ){
                // typed something that isn't a number
                //error message prints again and method goes again
            }
            System.out.println("Please enter valid number from "+min+" to "+max);
        }
    }
}


// other methods to be added
// readDouble(prompt, min, max)
// money(amount)
//printItemlist()
// chooseShelf(prompt)
// shelfmenu()
//setshelfitem()
//buyShelf()
//sellShelf()
//pricemenu()
//chooseemployee(prompt)
//employeemenu()
//mailboxMenu()
//readLetter()


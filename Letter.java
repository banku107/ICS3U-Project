import java.util.Random;

//Mailbox contains job applications, loan shark reminders, and complaints
//The mailbox is a Letter[] array so use addLetter/removeLetter
//Example for integration of the code: mailBox = Letter.addLetter(mailBox, new Letter(this));

//Class Letter
public class Letter {

    public static final int LOAN_SHARK = 0;
    public static final int COMPLAINT = 1;
    public static final int JOB_APPLICATION = 2;
    public static final int NOTICE = 3; // robbery/theft reports, insurance payouts and quests

    private static final Random RNG = new Random();

    //Reminders for debt dialogue
    private static final String[] LOAN_DIALOGUE = {
            "It's the loan shark.\nI see that you are behind on debt.\nEnjoy your knees while they are still intact!",
            "I know you can't wait to hear from me.\nHave you ever felt your knees bend backwards 90 degrees?.\nYou may just experience that soon.\n Have a great day!",
            "Guess who's here, that's right, it's the loan shark.\n here is a friendly reminder to pay your debt!"
    };

    // Customer Complaints
    private static final String[] COMPLAINT_DIALOGUE = {
            "Man, your security sucks, they said that they are from Dagestan and they are going to beat me up or something like that",
            "YO FRIDGES TOO COLD MAN! HAD ME SHIVERN.\nUR LIGHTS TOO BRIGHT AND UR HEATER TOO HOT.\nMAN ALSO UR SECURITY IS STEALING MY STAMPS.",
            "Your store is nasty, too much garbage on the floor.\nI saw the janitor walk out of the bathroom without washing his hands\nEw."
    };

    // job applications, each row lines up with the Employee type numbers
    private static final String[][] WORKER_DIALOGUE = {
            { // cashier
                    "I have extensive knowledge behind managing money for billion dollar companies.\nPrevious work experience: McDonald's Cashier",
                    "I am a young student, and I get good grades.\nReport Card:\nMath:18%\nEnglish:25%\nScience:2%\nHistory:99%%"
            },
            { // restocker
                    "I really need a job I need some cash.\nI work hard and I don't complain.",
                    "I have extensive knowledge behind managing inventory for billion dollar companies.\nCriminal record: Shoplifting from Walmart"
            },
            { // janitor
                    "I used to clean up after my kids everyday, they always made a mess.\nWell now that they have gone to College, they don't gaf abt me\nI don't have much to do, so I'll just work to pass the time.",
                    "I have extensive knowledge behind cleaning various stains from my surroundings.\nCriminal record: Serial Killer"
            },
            { // security
                    "Brother I from Dagestan.\nI wrestle bear when I four years old\nBradar I submit bad customer round one"
            }
    };

    
    private final int type;
    private String title;
    private String sender;
    private String message;
    private boolean opened;
    private Employee applicant; // only for job applications
    private boolean hired;

    // Shows current debt
    public Letter(Supermarket s) {
        type = LOAN_SHARK;
        title = "FRIENDLY REMINDER";
        sender = "The Loan Sharks";
        message = build(s, pick(LOAN_DIALOGUE) + "\n\nAmount owed: $" + String.format("%,.2f", Math.abs(s.getDebt())), "Sincerely,");
    }

    // customer complaint, written by the customer
    public Letter(Supermarket s, Customer c) {
        type = COMPLAINT;
        title = "CUSTOMER COMPLAINT";
        sender = c.getName();
        message = build(s, pick(COMPLAINT_DIALOGUE), "From,");
    }

    // job application, the employee is the person applying
    public Letter(Supermarket s, Employee e) {
        type = JOB_APPLICATION;
        title = "JOB APPLICATION";
        sender = e.getName();
        applicant = e;
        message = build(s, "I'm applying for the " + e.getTypeStr() + " position.\n"
                + pick(WORKER_DIALOGUE[e.getEmployeeType()]) + "\n\nMy resume:\n" + e, "Thanks,");
    }

    // general letter for robbery/theft reports, insurance payouts and quests
    public Letter(Supermarket s, String title, String sender, String body) {
        type = NOTICE;
        this.title = title;
        this.sender = sender;
        message = build(s, body, "From,");
    }

    // every letter gets the same date, greeting and sign off
    private String build(Supermarket s, String body, String signOff) {
        return "DATE: Day " + Supermarket.getDay() + "\n\nAddressed to " + s.getName() + ",\n\n" + body + "\n\n" + signOff + "\n" + sender;
    }

    // gives back the whole letter to print and marks it as read
    public String read() {
        opened = true;
        return "==== " + title + " ====\n" + message;
    }

    // hires the applicant. gives back the Employee for the store to add,
    // or null if this isnt a job application or they were already hired
    public Employee accept() {
        if (type != JOB_APPLICATION || hired) {
            return null;
        }
        hired = true;
        applicant.setDayHired(Supermarket.getDay());
        return applicant;
    }

    //Getters
    public int getType() {
        return type;
    }
    
    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public boolean isRead() {
        return opened;
    }

    public Employee getApplicant() {
        return applicant;
    }

    // one line for the mailbox list, like "[NEW] JOB APPLICATION from Arush"
    @Override
    public String toString() {
        if (opened) {
            return "      " + title + " from " + sender;
        }
        return "[NEW] " + title + " from " + sender;
    }

    // gives back a new mailbox with the letter added to the end
    public static Letter[] addLetter(Letter[] mailbox, Letter newLetter) {
        Letter[] bigger = new Letter[mailbox.length + 1];
        for (int i = 0; i < mailbox.length; i++) {
            bigger[i] = mailbox[i];
        }
        bigger[mailbox.length] = newLetter;
        return bigger;
    }

    // gives back a new mailbox without the letter at index
    public static Letter[] removeLetter(Letter[] mailbox, int index) {
        if (index < 0 || index >= mailbox.length) {
            return mailbox;
        }
        Letter[] smaller = new Letter[mailbox.length - 1];
        for (int i = 0; i < smaller.length; i++) {
            if (i < index) {
                smaller[i] = mailbox[i];
            }
            else {
                smaller[i] = mailbox[i + 1];
            }
        }
        return smaller;
    }

    // random message from a list
    private static String pick(String[] list) {
        return list[RNG.nextInt(list.length)];
    }
}

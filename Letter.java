import java.util.Random;

// a letter in the store's mailbox. 3 kinds: loan shark reminders, customer complaints and job applications.
// the mailbox is a Letter[] in Supermarket. arrays cant change size, so use addLetter/removeLetter:
//     mailBox = Letter.addLetter(mailBox, new Letter(this));
// you can add more messages to the dialogue arrays, a random one gets picked

public class Letter {

    public static final int LOAN_SHARK = 0;
    public static final int COMPLAINT = 1;
    public static final int JOB_APPLICATION = 2;

    private static final Random RNG = new Random();

    // silly reminders
    private static final String[] LOAN_DIALOGUE = {
            "Hello, its the loan shark.\nSeems like you are real behind on debt.\nEnjoy your knees while they are still intact.",
            "Loan shark here. I know you can't wait to hear from me.\nHave you ever felt your knees bend backwards 90 degrees?\nIt does not feel great.\nAnyways have a great day.",
            "Loan shark here, here is a friendly reminder to pay your debt!\nWant to hear a joke?\nWhat do you call a guy who doesn't pay his debts' knees?"
    };

    // custner cinmopants
    private static final String[] COMPLAINT_DIALOGUE = {
            "Man, your security gave me wedgie after I said his mustache sucks\nYou will hear from my lawyers soon",
            "YO FRIDGES TOO COLD MAN! HAD ME SHIVERN.\nUR LIGHTS TOO BRIGHT AND UR HEATER TOO HOT.\nMAN ALSO UR SECURITY GAVE ME A FAT WEDGIE.",
            "Your store is nasty, too much garbage on the floor.\nI saw the janitor picking his butt and then touching some apples.\nEw."
    };

    // job applications, each row lines up with the Employee type numbers (CASHIER = 0, RESTOCKER = 1 ...)
    private static final String[][] WORKER_DIALOGUE = {
            { // cashier
                    "I have extensive knowledge behind managing money for billion dollar companies.\nPrevious work experience: McDonald's Cashier",
                    "I am a young student, and I get good grades.\nReport Card:\nMath:51%\nEnglish:25%\nScience:2%\nHistory:-98%"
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

    // loan shark letter, tells you how much debt you have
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

    // every letter gets the same date, greeting and sign off
    private String build(Supermarket s, String body, String signOff) {
        return "DATE: Day " + Supermarket.getDay() + "\n\nDear " + s.getName() + ",\n\n" + body + "\n\n" + signOff + "\n" + sender;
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

    // random message from a list, any spot can get picked
    private static String pick(String[] list) {
        return list[RNG.nextInt(list.length)];
    }
}

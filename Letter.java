import java.util.Random;
//the letter class is basically just a buncha dialogue. Just copy paste this guy, you can add more messages if you want.

public class Letter {
private String message;
private String receiver;
private Employee applicant;
private String title;
private final int type;
private static final String[] LOAN_DIALOGUE = { //silly reminders
"Hello, its the loan shark.\nSeems like you are real behind on debt.

\nEnjoy your knees while they are still intact.",

"Loan shark here. I know you can't wait to hear from me.\nHave you
ever felt you knees bend backwards 90°?\nIt does not feel great.\nAnyways have
a great day.",

"Loan shark here, here is a friendly reminder to pay your debt!\n
Want to hear a joke?\nWhat do you call a guy who doesn't pay his debts' knees?
\n" };
private static final String[] COMPLAINT_DIALOGUE = { //custner cinmopants
"Man, your security gave me wedgie after I said his mustache

sucks\nYou will hear from my lawyers soon",

"YO FRIDGES TOO COLD MAN! HAD ME SHIVERN.\n UR LIGHTS TOO BRIGHT AND

UR HEATER TOO HOT.\n MAN ALSO UR SECURITY GAVE ME A FAT WEDGIE.",

"Your store is nasty, too much garbage on the floor.\nI saw the

janitor picking his butt and then touching some apples.\new."};
private static final String[][] WORKER_DIALOGUE = { // job applications
{
"I have extensive knowledge behind managing money for
billion dollar companies.\nPrevious work experience: McDonald's Cashier", //
cashier

"I am a young student, and I get good grades.\nReport Card:

\nMath:51%\nEnglish:25%\nScience:2%\nHistory:-98%"},

{
"I really need a job I need some cash.\nI work hard and I

don't complain.", //restocker

"I have extensive knowledge behind managing inventory for
billion dollar companies.\nCriminal record: Shoplifting from Walmart"},

{
"I used to clean up after my kids everyday, they always made
a mess.\nWell now that they have gone to College, they don't gaf abt me\nI
don't have much to do, so I'll just work to pass the time.",

"I have extensive knowledge behind cleaning various stains

from my surroundings.\nCriminal record: Serial Killer" },// clearner

{
"Brother I from Dagestan.\nI wrestle bear when I four years

old\nBradar I submit bad customer round one",};

public Letter(Supermarket s) {
type = 1;
title = "FRIENDLY REMINDER";
receiver = s.getName();

message = "DATE: Day " + Supermarket.getDay() + "\n\nDear " + receiver +
",\n\n" + pick(LOAN_DIALOGUE) + "\nAmount owed: $" + Math.abs(s.getDebt()) +
"\n\nSincerely,\nThe Loan Sharks";
}
public Letter(Supermarket s, Customer c) {
type = 1;
title = "CUSTOMER COMPLAINT ";
receiver = s.getName();
message = "DATE: Day " + Supermarket.getDay() + "\n\nDear " + receiver +
",\n\n" + pick(COMPLAINT_DIALOGUE) + "\n\nFrom,\n" + c.getName();
}
public Letter(Supermarket s, Employee e) {
type = 2;
title = "JOB APPLICATION";
receiver = s.getName();
applicant = e;
message = "DATE: Day " + Supermarket.getDay() + "\n\nDear " + receiver +
",\n\n" + "I'm applying for the " + e.getTypeStr() + " position.\n" +
pick(WORKER_DIALOGUE[e.getEmployeeType()]) + "\n\nMy resume:\n" + e +
"\n\nThanks,\n" + e.getName();
}
public String getTitle() {
return title;
}
public int getType() {
return type;
}
private String pick(String[] l) {
Random r = new Random();
return l[ r.nextInt(l.length-1)+1];
}
public String getMessage() {
return message;
}
public Employee getApplicant() {
return applicant;
}
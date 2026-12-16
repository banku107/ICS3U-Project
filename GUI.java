import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.File;

public class GUI extends JPanel implements ActionListener, MouseListener {

    public static final int WIDTH = 1280;
    public static final int HEIGHT = 720;
    public static final int SHELF_W = 176;
    public static final int SHELF_H = 58;
    public static final int[] SHELF_X = {209, 421, 633, 845};
    public static final int[] SHELF_Y = {108, 230, 290, 412};
    public static final int[] REGISTER_X = {185, 498, 811};
    public static final int REGISTER_Y = 530;
    public static final int REGISTER_W = 233;
    public static final int REGISTER_H = 140;
    public static final int[] FOOD_X = {198, 266, 335, 403, 472};
    public static final int[] FOOD_Y = {182, 303, 414, 525};
    public static final int FOOD_SIZE = 60;
    public static final int ICON_SIZE = 32;
    public static final int SHELF_FRONT_W = 470;
    public static final int SHELF_FRONT_H = 560;
    public static final double ITEMS_PER_PICTURE = 5.0;

    public static final String[] FOOD_FILES = {"apple", "tomato", "milk", "chicken_leg", "eggs", "potato", "bread",
            "banana", "broccoli", "butter", "carrot", "cereal", "cheese", "fish", "jam", "orange_juice"};

    public static final Color DARK = new Color(43, 26, 17);
    public static final Color BROWN = new Color(139, 90, 60);
    public static final Color GREEN = new Color(72, 138, 82);
    public static final Color CREAM = new Color(251, 246, 240);
    public static final Color TAN = new Color(240, 229, 218);
    public static final Color PINK = new Color(246, 206, 192);

    public static final Font BIG_FONT = new Font("SansSerif", Font.BOLD, 30);
    public static final Font TEXT_FONT = new Font("SansSerif", Font.PLAIN, 18);
    public static final Font BOLD_FONT = new Font("SansSerif", Font.BOLD, 16);
    public static final Font SMALL_FONT = new Font("SansSerif", Font.BOLD, 13);

    private Supermarket store;
    private Shelf selectedShelf;

    private Image floor;
    private Image shelfTop;
    private Image shelfTopFlipped;
    private Image register;
    private Image shelfFront;
    private Image[] food = new Image[Shelf.NUM_ITEMS];
    private Image nbuck; //the Nbuck coin that replaces the dollar sign

    //the coin as an HTML image, for buttons and pop-up messages
    public static final String COIN = "<img src='" + new File("nbuck.png").toURI() + "' width='18' height='18'>";

    private JButton openButton;
    private JButton buyShelfButton;
    private JButton mailButton;
    private JButton debtButton;
    private JButton buyTenButton;
    private JButton fillButton;
    private JButton backButton;
    private JButton[] foodButtons = new JButton[Shelf.NUM_ITEMS];

    public GUI(Supermarket store) {
        this.store = store;

        floor = new ImageIcon("store_floor.png").getImage();
        shelfTop = new ImageIcon("shelf_top.png").getImage();
        shelfTopFlipped = new ImageIcon("shelf_top_flipped.png").getImage();
        register = new ImageIcon("register.png").getImage();
        shelfFront = new ImageIcon("shelf_front.png").getImage();
        nbuck = new ImageIcon("nbuck.png").getImage();
        for (int i = 0; i < Shelf.NUM_ITEMS; i++) {
            food[i] = new ImageIcon("Food Sprites/png/" + FOOD_FILES[i] + ".png").getImage();
        }

        setLayout(null);
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        addMouseListener(this);

        openButton = makeButton("Open Store", 1108, 60, 160, 60);
        openButton.setBackground(GREEN);
        buyShelfButton = makeButton("Buy Shelf", 1108, 132, 160, 50);
        mailButton = makeButton("Mail", 1108, 194, 160, 50);
        debtButton = makeButton("Pay Debt", 1108, 256, 160, 50);

        for (int i = 0; i < Shelf.NUM_ITEMS; i++) {
            foodButtons[i] = makeButton("", 640 + (i % 8) * 66, 290 + (i / 8) * 66, 60, 60);
            foodButtons[i].setIcon(new ImageIcon(food[i]));
        }
        buyTenButton = makeButton("Buy 10", 640, 440, 250, 46);
        fillButton = makeButton("Fill Shelf", 906, 440, 250, 46);
        backButton = makeButton("Back to Store", 640, 600, 516, 50);

        JFrame window = new JFrame(store.getName());
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false);
        window.add(this);
        window.pack();
        window.setLocationRelativeTo(null);
        refresh();
        window.setVisible(true);
    }

    private JButton makeButton(String text, int x, int y, int w, int h) {
        JButton button = new JButton(text);
        button.setBounds(x, y, w, h);
        button.setFont(BOLD_FONT);
        button.setBackground(BROWN);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.addActionListener(this);
        add(button);
        return button;
    }

    public void refresh() {
        boolean inStore = selectedShelf == null;
        openButton.setVisible(inStore);
        buyShelfButton.setVisible(inStore);
        mailButton.setVisible(inStore);
        debtButton.setVisible(inStore);
        buyTenButton.setVisible(!inStore);
        fillButton.setVisible(!inStore);
        backButton.setVisible(!inStore);
        for (int i = 0; i < foodButtons.length; i++) {
            foodButtons[i].setVisible(!inStore);
        }

        if (store.getShelves().length < Shelf.MAX_SHELVES) {
            buyShelfButton.setText("<html>Buy Shelf (" + COIN + " " + Shelf.getNextShelfPrice() + ")</html>");
        } else {
            buyShelfButton.setText("Shelves Full");
            buyShelfButton.setEnabled(false);
        }
        mailButton.setText("Mail (" + store.getMailbox().length + ")");

        if (!inStore) {
            int type = selectedShelf.getItemType();
            for (int i = 0; i < foodButtons.length; i++) {
                if (i == type) {
                    foodButtons[i].setBackground(PINK);
                } else {
                    foodButtons[i].setBackground(TAN);
                }
            }
            buyTenButton.setEnabled(type != Shelf.BLANK);
            fillButton.setEnabled(type != Shelf.BLANK && selectedShelf.getRoom() > 0);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (selectedShelf == null) {
            drawStore(g);
        } else {
            drawShelf(g);
        }
    }

    private void drawStore(Graphics g) {
        g.drawImage(floor, 0, 0, WIDTH, HEIGHT, this);

        Shelf[] shelves = store.getShelves();
        g.setFont(SMALL_FONT);
        for (int i = 0; i < shelves.length; i++) {
            int row = i / 4;
            int column = i % 4;
            int x = SHELF_X[column];
            int y = SHELF_Y[row];
            if (row == 0 || row == 2) {
                g.drawImage(shelfTopFlipped, x, y, SHELF_W, SHELF_H, this);
            } else {
                g.drawImage(shelfTop, x, y, SHELF_W, SHELF_H, this);
            }
            g.setColor(DARK);
            g.fillRect(x + 40, y + 11, 96, 36);
            g.setColor(Color.WHITE);
            int type = shelves[i].getItemType();
            if (type == Shelf.BLANK) {
                g.drawString("Empty", x + 69, y + 34);
            } else {
                g.drawImage(food[type], x + 44, y + 13, ICON_SIZE, ICON_SIZE, this);
                g.drawString(shelves[i].getNumStock() + "/" + Shelf.MAX_STOCK_PER_SHELF, x + 82, y + 34);
            }
        }

        if (shelves.length < Shelf.MAX_SHELVES) {
            int x = SHELF_X[shelves.length % 4];
            int y = SHELF_Y[shelves.length / 4];
            g.setColor(CREAM);
            g.fillRect(x, y, SHELF_W, SHELF_H);
            g.setColor(DARK);
            drawMoney(g, "Next shelf: ", "" + Shelf.getNextShelfPrice(), "", x + 38, y + 34);
        }

        Employee[] cashiers = store.getEmployeesOfType(Employee.CASHIER);
        for (int i = 0; i < cashiers.length && i < Supermarket.MAX_CASHIERS; i++) {
            g.drawImage(register, REGISTER_X[i], REGISTER_Y, REGISTER_W, REGISTER_H, this);
            g.setColor(DARK);
            g.drawString(cashiers[i].getName() + " (level " + cashiers[i].getLevel() + ")", REGISTER_X[i] + 80, REGISTER_Y + 85);
        }

        g.setColor(DARK);
        g.fillRect(0, 0, WIDTH, 36);
        g.setColor(Color.WHITE);
        g.setFont(BOLD_FONT);
        g.drawString(store.getName(), 16, 24);
        g.drawString("Day " + Supermarket.getDay(), 300, 24);
        drawMoney(g, "Bank: ", Main.money(store.getBankAccount()), "", 400, 24);
        drawMoney(g, "Debt: ", Main.money(Math.abs(store.getDebt())), "", 600, 24);
        g.drawString("Rating: " + store.getStarRating() + " stars", 820, 24);
        g.drawString("Clean: " + store.getCleanliness() + "/100", 1000, 24);
    }

    private void drawShelf(Graphics g) {
        g.setColor(DARK);
        g.fillRect(0, 0, WIDTH, HEIGHT);
        g.setColor(CREAM);
        g.fillRect(90, 50, 1100, 630);
        g.setColor(Color.WHITE);
        g.fillRect(110, 70, 490, 590);
        g.drawImage(shelfFront, 120, 80, SHELF_FRONT_W, SHELF_FRONT_H, this);

        int type = selectedShelf.getItemType();
        if (type != Shelf.BLANK) {
            int pictures = (int) Math.ceil(selectedShelf.getNumStock() / ITEMS_PER_PICTURE);
            for (int i = 0; i < pictures; i++) {
                g.drawImage(food[type], FOOD_X[i % 5], FOOD_Y[i / 5], FOOD_SIZE, FOOD_SIZE, this);
            }
        }

        g.setColor(DARK);
        g.setFont(BIG_FONT);
        g.drawString("Shelf " + selectedShelf.getShelfId(), 640, 110);
        g.setFont(TEXT_FONT);
        if (type == Shelf.BLANK) {
            g.drawString("This shelf is empty. Pick a food below.", 640, 150);
        } else {
            g.drawString("Holds: " + Shelf.getItemStr(type), 640, 150);
            g.drawString("On shelf: " + selectedShelf.getNumStock() + " / " + Shelf.MAX_STOCK_PER_SHELF, 640, 180);
            drawMoney(g, "BulkMart cost: ", Main.money(Supermarket.getSupplierPrice(type)), " each", 640, 210);
            drawMoney(g, "Customers pay: ", Main.money(Supermarket.getPrice(type)), " each", 640, 240);
        }
        g.drawString("Pick a food for this shelf:", 640, 278);
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == openButton) {
            openStore();
        } else if (source == buyShelfButton) {
            buyShelf();
        } else if (source == mailButton) {
            checkMail();
        } else if (source == debtButton) {
            payDebt();
        } else if (source == buyTenButton) {
            buyFood(10);
        } else if (source == fillButton) {
            store.fillShelf(selectedShelf, selectedShelf.getRoom());
            buyFood(selectedShelf.getRoom());
        } else if (source == backButton) {
            selectedShelf = null;
        } else {
            for (int i = 0; i < foodButtons.length; i++) {
                if (source == foodButtons[i]) {
                    pickFood(i);
                }
            }
        }
        refresh();
    }

    public void mousePressed(MouseEvent e) {
        if (selectedShelf != null) {
            return;
        }
        Shelf[] shelves = store.getShelves();
        for (int i = 0; i < shelves.length; i++) {
            int x = SHELF_X[i % 4];
            int y = SHELF_Y[i / 4];
            if (e.getX() >= x && e.getX() <= x + SHELF_W && e.getY() >= y && e.getY() <= y + SHELF_H) {
                selectedShelf = shelves[i];
                refresh();
            }
        }
    }

    //Empty methods that still need to be here
    public void mouseClicked(MouseEvent e) {
    }

    public void mouseReleased(MouseEvent e) {
    }

    public void mouseEntered(MouseEvent e) {
    }

    public void mouseExited(MouseEvent e) {
    }



    private void pickFood(int type) {
        if (selectedShelf.getItemType() != type) {
            store.emptyShelf(selectedShelf);
            selectedShelf.setItemType(type);
            store.fillShelf(selectedShelf, selectedShelf.getRoom());
        }
    }


    private void buyFood(int amount) {
        if (amount <= 0) {
            return;
        }
        if (store.buyStock(selectedShelf.getItemType(), amount)) {
            store.fillShelf(selectedShelf, selectedShelf.getRoom());
        } else {
            JOptionPane.showMessageDialog(this, "You can't afford that.");
        }
    }




    private void buyShelf() {
        int price = Shelf.getNextShelfPrice();
        if (store.getBankAccount() < price) {
            JOptionPane.showMessageDialog(this, "<html>You need " + COIN + " " + price + " to buy a shelf.</html>");
        } else {
            store.setBankAccount(store.getBankAccount() - price);
            store.addShelf();
        }
    }



    private void openStore() {
        store.openStore();
        double profit = store.getDailyIncome() - store.getDailyCosts();
        String summary = "<html>Day " + Supermarket.getDay() + " is over!<br><br>"
                + "Income: " + COIN + " " + Main.money(store.getDailyIncome()) + "<br>"
                + "Costs: " + COIN + " " + Main.money(store.getDailyCosts()) + "<br>"
                + "Profit: " + COIN + " " + Main.money(profit) + "<br><br>"
                + "Rating: " + store.getStarRating() + " stars<br>"
                + "Cleanliness: " + store.getCleanliness() + "/100<br>"
                + "Letters in your mailbox: " + store.getMailbox().length + "</html>";
        JOptionPane.showMessageDialog(this, summary);
        if (store.isGameOver()) {
            endGame("<html>GAME OVER<br>Your debt reached " + COIN + " " + Main.money(Math.abs(store.getDebt()))
                    + ". The loan sharks are here!<br>You lasted " + Supermarket.getDay() + " days.</html>");
        }
    }



    private void checkMail() {
        Letter[] mail = store.getMailbox();
        if (mail.length == 0) {
            JOptionPane.showMessageDialog(this, "Your mailbox is empty.", "Mail", JOptionPane.PLAIN_MESSAGE);
        }
        for (int i = 0; i < mail.length; i++) {
            if (mail[i].getType() == Letter.JOB_APPLICATION) {
                int answer = JOptionPane.showConfirmDialog(this, mail[i].read() + "\n\nHire this person?",
                        "Mail", JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE);
                if (answer == JOptionPane.YES_OPTION) {
                    hire(mail[i]);
                } else {
                    store.deleteLetter(mail[i]);
                }
            } else {
                JOptionPane.showMessageDialog(this, mail[i].read(), "Mail", JOptionPane.PLAIN_MESSAGE);
                store.deleteLetter(mail[i]);
            }
        }
    }



    private void hire(Letter letter) {
        Employee applicant = letter.getApplicant();
        if (store.canHire(applicant)) {
            store.hireEmployee(applicant);
            store.deleteLetter(letter);
            JOptionPane.showMessageDialog(this, "You hired " + applicant.shortInfo() + "!", "Mail", JOptionPane.PLAIN_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "All " + Supermarket.MAX_CASHIERS + " registers already have a cashier.",
                    "Mail", JOptionPane.PLAIN_MESSAGE);
        }
    }




    private void payDebt() {
        String answer = JOptionPane.showInputDialog(this, "<html>You owe " + COIN + " " + Main.money(Math.abs(store.getDebt()))
                + " and have " + COIN + " " + Main.money(store.getBankAccount()) + ".<br>How much do you want to pay?</html>");
        if (answer == null) {
            return;
        }
        // typing the secret code here opens the dev menu
        if (DevMenu.isCode(answer)) {
            DevMenu.open(store);
            return;
        }
        try {
            double paid = store.payDebt(Double.parseDouble(answer));
            if (paid > 0) {
                JOptionPane.showMessageDialog(this, "<html>You paid " + COIN + " " + Main.money(paid) + ".</html>");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please type a number.");
        }
        if (store.isDebtFree()) {
            endGame("YOU WIN!\nYou paid off all your debt in " + Supermarket.getDay() + " days.");
        }
    }




    //draws a label, the Nbuck coin, then the amount, e.g. "Bank: (coin) 1250.00"
    private void drawMoney(Graphics g, String label, String amount, String after, int x, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(label, x, y);
        x += fm.stringWidth(label);
        int size = fm.getAscent() + 2;
        g.drawImage(nbuck, x, y - size + 3, size, size, this);
        x += size + 4;
        g.drawString(amount + after, x, y);
    }

    private void endGame(String message) {
        JOptionPane.showMessageDialog(this, message);
        System.exit(0);
    }


    //main method and allows launch of game
    public static void main(String[] args) {
        String name = JOptionPane.showInputDialog("<html>You just inherited a supermarket and " + COIN + " 50,000 of debt.<br>"
                + "Pay it off before it reaches " + COIN + " 100,000. Good luck!<br><br>"
                + "What is the name of your store?</html>");
        if (name == null) {
            return;
        }
        if (name.trim().equals("")) {
            name = "My SuperMarket";
        }
        new GUI(new Supermarket(name));
    }
}

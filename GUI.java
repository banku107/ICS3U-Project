import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class GUI implements ActionListener {

    public static final int WIDTH = 800;
    public static final int HEIGHT = 500;
    public static final int FONT_SIZE = 12;

    private Supermarket store;
    private JFrame window;
    private JLabel statsLabel;
    private JTextArea shelfArea;

    private JButton stockButton;
    private JButton employeesButton;
    private JButton mailButton;
    private JButton openButton;
    private JButton bankButton;

    public GUI(Supermarket store) {
        this.store = store;

        window = new JFrame(store.getName());
        window.setSize(WIDTH, HEIGHT);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setLayout(new BorderLayout());

        // stats go along the top
        statsLabel = new JLabel();
        window.add(statsLabel, BorderLayout.NORTH);

        // shelves go in the middle, monospaced so the slots line up
        shelfArea = new JTextArea();
        shelfArea.setEditable(false);
        shelfArea.setFont(new Font("Monospaced", Font.PLAIN, FONT_SIZE));
        window.add(new JScrollPane(shelfArea), BorderLayout.CENTER);

        // same 5 options as the main menu in the console
        JPanel buttonPanel = new JPanel();
        stockButton = makeButton("Stock Inventory", buttonPanel);
        employeesButton = makeButton("Check Employees", buttonPanel);
        mailButton = makeButton("Check Mail", buttonPanel);
        openButton = makeButton("Open Store", buttonPanel);
        bankButton = makeButton("Visit Bank", buttonPanel);
        window.add(buttonPanel, BorderLayout.SOUTH);

        refresh();
        window.setVisible(true);
    }

    // makes a button, sets it up so clicks go to actionPerformed, and adds it to the panel
    private JButton makeButton(String text, JPanel panel) {
        JButton button = new JButton(text);
        button.addActionListener(this);
        panel.add(button);
        return button;
    }

    // updates the stats and the shelves, call this after anything changes
    public void refresh() {
        String stats = "  Day " + Supermarket.getDay();
        stats += "    Bank: $" + String.format("%.2f", store.getBankAccount());
        stats += "    Debt: $" + String.format("%.2f", Math.abs(store.getDebt()));
        stats += "    Stars: " + String.format("%.1f", store.getStarRating());
        stats += "    Cleanliness: " + store.getCleanliness() + "/100";
        statsLabel.setText(stats);

        Shelf[] shelves = store.getShelves();
        String text = "";
        for (int i = 0; i < shelves.length; i++) {
            text += shelves[i] + "\n";
        }
        shelfArea.setText(text);
    }

    // runs every time a button is clicked, e.getSource() is the button that got clicked
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == openButton) {
            store.openStore();
            refresh();
        }
        else {
            // TODO stock, employees, mail and bank screens
            JOptionPane.showMessageDialog(window, "Not done yet");
        }
    }

    // just for testing the window without going through Main
    public static void main(String[] args) {
        new GUI(new Supermarket("Aura-Mart"));
    }
}

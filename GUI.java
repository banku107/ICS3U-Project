import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GUI implements ActionListener {

    public static final int WIDTH = 800;
    public static final int HEIGHT = 500;
    public static final int FONT_SIZE = 12;

    private Supermarket store;
    private JFrame window;
    private JLabel statsLabel;
    private JTextArea shelfArea;
    private JButton stockButton, employeesButton, mailButton, openButton, bankButton;

    public GUI(Supermarket store) {
        this.store = store;
        window = new JFrame(store.getName());
        window.setSize(WIDTH, HEIGHT);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setLayout(new BorderLayout());

        statsLabel = new JLabel();
        window.add(statsLabel, BorderLayout.NORTH);

        // monospaced font so the shelf slots line up
        shelfArea = new JTextArea();
        shelfArea.setEditable(false);
        shelfArea.setFont(new Font("Monospaced", Font.PLAIN, FONT_SIZE));
        window.add(new JScrollPane(shelfArea), BorderLayout.CENTER);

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

    private JButton makeButton(String text, JPanel panel) {
        JButton b = new JButton(text);
        b.addActionListener(this);
        panel.add(b);
        return b;
    }

    // call this after anything changes or the screen wont update
    public void refresh() {
        String stats = " Day " + Supermarket.getDay();
        stats += " | Bank: $" + String.format("%.2f", store.getBankAccount());
        stats += " | Debt: $" + String.format("%.2f", Math.abs(store.getDebt()));
        stats += " | Stars: " + String.format("%.1f", store.getStarRating());
        stats += " | Cleanliness: " + store.getCleanliness() + "/100";
        statsLabel.setText(stats);

        Shelf[] shelves = store.getShelves();
        String text = "";
        for (int i = 0; i < shelves.length; i++) {
            text += shelves[i] + "\n";
        }
        shelfArea.setText(text);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == openButton) {
            store.openStore();
            refresh();
        }
        else {
            // other 4 buttons dont do anything yet
            JOptionPane.showMessageDialog(window, "Not done yet");
        }

    }

    public static void main(String[] args) {
        new GUI(new Supermarket("Aura-Mart"));
    }
}

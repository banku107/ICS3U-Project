//Assets
//Sound effects

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.IntFunction;
import java.util.function.Supplier;

public class GUI extends JPanel {
    public static final int W = 1280;
    public static final int H = 720;
    public static final int TILE = 32;
    public static final int BAR_H = 40;
    public static final int FLOOR_Y = BAR_H;
    public static final int FLOOR_COLS = 33;
    public static final int FLOOR_ROWS = 17;
    public static final int FLOOR_W = FLOOR_COLS * TILE;
    public static final int LOG_Y = FLOOR_Y + FLOOR_ROWS * TILE;
    public static final int SIDE_X = FLOOR_W;
    public static final int SIDE_W = W - SIDE_X;
    public static final int SHELVES_PER_ROW = 5;
    public static final int SHELF_TILES = 5;
    public static final int SHELF_TOP_H = 10;
    public static final int ITEMS_PER_SLOT = Shelf.MAX_STOCK_PER_SHELF / SHELF_TILES;
    public static final int MAX_REGISTERS = 8;
    public static final int LOG_LINE_H = 16;
    public static final int LOG_LIMIT = 500;

    private static final String SPRITE_FOLDER = "Food Sprites/png/";
    private static final String[] SPRITE_FILES = {
            "apple", "tomato", "milk", "chicken_leg", "eggs", "potato", "bread", "banana",
            "broccoli", "butter", "carrot", "cereal", "cheese", "fish", "jam", "orange_juice"
    };
    private static final int[] RESTOCKER_COLS = {7, 19, 13, 25, 1, 31};
    private static final int[] JANITOR_COLS = {10, 22, 4, 28, 16};
    private static final int[] GUARD_COLS = {13, 19, 11, 21, 9, 23, 7, 25};

    private static final Color OUTLINE = new Color(0x2B1B2E);
    private static final Color CREAM = new Color(0xF8E6C0);
    private static final Color GOLD = new Color(0xF2C14E);
    private static final Color STAR_EMPTY = new Color(0x5A4A66);
    private static final Color FLOOR_A = new Color(0xE9E3D3);
    private static final Color FLOOR_B = new Color(0xDCD4C1);
    private static final Color WALL = new Color(0x6E8CA0);
    private static final Color WALL_DARK = new Color(0x4F6577);
    private static final Color SHELF_TOP = new Color(0xD9BF94);
    private static final Color SHELF_FRONT = new Color(0xA87B4F);
    private static final Color SHELF_SLOT = new Color(0x7A5536);
    private static final Color NEXT_SPOT = new Color(0x9A917C);
    private static final Color COUNTER_TOP = new Color(0xC7CFD9);
    private static final Color COUNTER_FRONT = new Color(0x8B9BB4);
    private static final Color REGISTER = new Color(0x2E3A59);
    private static final Color SCREEN = new Color(0x5FAE45);
    private static final Color GLASS = new Color(0x9CC9E3);
    private static final Color SPILL = new Color(0x8A6A3A);
    private static final Color SPILL_LIGHT = new Color(0xB08F5C);
    private static final Color BOX = new Color(0xC9955A);
    private static final Color MOP_STICK = new Color(0x8A5A2B);
    private static final Color PANTS = new Color(0x3B3B58);
    private static final Color GOOD = new Color(0x5FAE45);
    private static final Color LOW = new Color(0xD5402A);
    private static final Color SIDE_BG = new Color(0x33283D);
    private static final Color BUTTON = new Color(0x4A3D58);
    private static final Color BUTTON_HOVER = new Color(0x625173);
    private static final Color BUTTON_MAIN = new Color(0x3E8948);
    private static final Color BUTTON_MAIN_HOVER = new Color(0x4FA35A);
    private static final Color BUTTON_SHINE = new Color(255, 255, 255, 40);
    private static final Color LOG_BG = new Color(0x1E1724);
    private static final Color LOG_OLD = new Color(0xB8A88A);
    private static final Color[] SHIRTS = {new Color(0x3E8948), new Color(0x3A6EA5), new Color(0x8B9BB4), new Color(0x2E3A59)};
    private static final Color[] SKINS = {new Color(0xF2C9A0), new Color(0xD9A070), new Color(0xA86B45), new Color(0x6E4327)};
    private static final Color[] HAIRS = {new Color(0x3B2A20), new Color(0x8A5A2B), new Color(0xE0B04A), new Color(0x1E1724)};

    private static final Font BAR_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 16);
    private static final Font BUTTON_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 15);
    private static final Font SMALL_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 12);
    private static final Font LOG_FONT = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    private final Supermarket store;
    private final BufferedImage[] sprites = new BufferedImage[Shelf.NUM_ITEMS];
    private final List<String> log = new ArrayList<>();
    private final List<GameButton> buttons = new ArrayList<>();
    private List<String> recording;
    private double scale = 1;
    private int offX;
    private int offY;
    private int hoverButton = -1;
    private int hoverShelf = -1;
    private int logScroll;

    public GUI(Supermarket store) {
        this.store = store;
        setPreferredSize(new Dimension(W, H));
        setBackground(Color.BLACK);
        captureOutput();
        loadSprites();
        createButtons();
        installInput();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String name = args.length > 0 ? args[0] : JOptionPane.showInputDialog(null,
                    "What is the name of your store?", "Supermarket Tycoon", JOptionPane.QUESTION_MESSAGE);
            if (name == null) {
                System.exit(0);
            }
            if (name.trim().isEmpty()) {
                name = "Aura-Mart";
            }
            createWindow(new Supermarket(name.trim()));
        });
    }

    public static JFrame createWindow(Supermarket store) {
        GUI gui = new GUI(store);
        JFrame frame = new JFrame("Supermarket Tycoon - " + store.getName());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        if (gui.sprites[Shelf.APPLE] != null) {
            frame.setIconImage(gui.sprites[Shelf.APPLE]);
        }
        frame.add(gui);
        frame.pack();
        frame.setMinimumSize(new Dimension(W / 2, H / 2));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        gui.welcome();
        Sound.startMusic();
        return frame;
    }

    void welcome() {
        say("WELCOME TO SUPERMARKET TYCOON");
        say("You just inherited a supermarket... and $50,000 of debt. Pay it off before it reaches $100,000!");
        say("Buy stock, click a shelf to choose its item, then press Open Store.");
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        scale = Math.min(getWidth() / (double) W, getHeight() / (double) H);
        offX = (int) ((getWidth() - W * scale) / 2);
        offY = (int) ((getHeight() - H * scale) / 2);
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.translate(offX, offY);
        g2.scale(scale, scale);
        g2.clipRect(0, 0, W, H);
        drawGame(g2);
        g2.dispose();
    }

    void drawGame(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        drawFloor(g);
        drawSpills(g);
        drawShelves(g);
        drawRegisters(g);
        drawStaff(g);
        drawHoverLabel(g);
        drawStatsBar(g);
        drawLog(g);
        drawSidePanel(g);
    }

    private void drawFloor(Graphics2D g) {
        for (int row = 0; row < FLOOR_ROWS; row++) {
            for (int col = 0; col < FLOOR_COLS; col++) {
                g.setColor((row + col) % 2 == 0 ? FLOOR_A : FLOOR_B);
                g.fillRect(col * TILE, FLOOR_Y + row * TILE, TILE, TILE);
            }
        }
        g.setColor(WALL);
        g.fillRect(0, FLOOR_Y, FLOOR_W, TILE);
        g.setColor(WALL_DARK);
        g.fillRect(0, FLOOR_Y + TILE - 5, FLOOR_W, 5);
        g.setFont(BAR_FONT);
        String name = fit(store.getName(), g.getFontMetrics(), 600);
        int signW = g.getFontMetrics().stringWidth(name) + 24;
        g.setColor(OUTLINE);
        g.fillRect(FLOOR_W / 2 - signW / 2, FLOOR_Y + 4, signW, 22);
        centerText(g, name, FLOOR_W / 2, FLOOR_Y + 21, BAR_FONT, GOLD);

        int frontY = FLOOR_Y + (FLOOR_ROWS - 1) * TILE;
        g.setColor(WALL);
        g.fillRect(0, frontY, FLOOR_W, TILE);
        g.setColor(WALL_DARK);
        g.fillRect(0, frontY, FLOOR_W, 5);
        int doorX = 15 * TILE;
        int half = 3 * TILE / 2;
        g.setColor(OUTLINE);
        g.fillRect(doorX - 2, frontY, 3 * TILE + 4, TILE);
        g.setColor(GLASS);
        g.fillRect(doorX, frontY + 3, half - 1, TILE - 3);
        g.fillRect(doorX + half + 1, frontY + 3, half - 1, TILE - 3);
        g.setColor(CREAM);
        g.fillRect(doorX + 6, frontY + 7, 3, 12);
        g.fillRect(doorX + half + 7, frontY + 7, 3, 12);
    }

    private void drawSpills(Graphics2D g) {
        int count = (100 - store.getCleanliness()) / 5;
        Random rng = new Random(7919L * (Supermarket.getDay() + 1));
        int[] rows = {1, 3, 4, 6, 7, 9, 10, 14, 15};
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int i = 0; i < count; i++) {
            int x = (1 + rng.nextInt(FLOOR_COLS - 2)) * TILE + rng.nextInt(8);
            int y = FLOOR_Y + rows[rng.nextInt(rows.length)] * TILE + 6 + rng.nextInt(8);
            int w = 18 + rng.nextInt(10);
            int h = 9 + rng.nextInt(5);
            g.setColor(OUTLINE);
            g.fillOval(x - 1, y - 1, w + 2, h + 2);
            g.setColor(SPILL);
            g.fillOval(x, y, w, h);
            g.setColor(SPILL_LIGHT);
            g.fillOval(x + 3, y + 2, w / 3, h / 3);
        }
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
    }

    Rectangle shelfBounds(int index) {
        int col = 2 + (index % SHELVES_PER_ROW) * (SHELF_TILES + 1);
        int row = 2 + (index / SHELVES_PER_ROW) * 3;
        return new Rectangle(col * TILE, FLOOR_Y + row * TILE - SHELF_TOP_H, SHELF_TILES * TILE, TILE + SHELF_TOP_H);
    }

    private void drawShelves(Graphics2D g) {
        Shelf[] shelves = store.getShelves();
        for (int i = 0; i < shelves.length && i < Shelf.MAX_SHELVES; i++) {
            drawShelf(g, shelves[i], shelfBounds(i));
        }
        if (shelves.length < Shelf.MAX_SHELVES) {
            drawNextSpot(g, shelfBounds(shelves.length));
        }
        if (hoverShelf >= 0 && hoverShelf <= shelves.length && hoverShelf < Shelf.MAX_SHELVES) {
            Rectangle r = shelfBounds(hoverShelf);
            g.setColor(GOLD);
            g.setStroke(new BasicStroke(2f));
            g.drawRect(r.x - 4, r.y - 4, r.width + 7, r.height + 14);
            g.setStroke(new BasicStroke(1f));
        }
    }

    private void drawShelf(Graphics2D g, Shelf shelf, Rectangle r) {
        int front = r.y + SHELF_TOP_H;
        g.setColor(OUTLINE);
        g.fillRect(r.x - 1, r.y - 1, r.width + 2, r.height + 2);
        g.setColor(SHELF_TOP);
        g.fillRect(r.x, r.y, r.width, SHELF_TOP_H - 1);
        g.setColor(SHELF_FRONT);
        g.fillRect(r.x, front, r.width, TILE);
        int type = shelf.getItemType();
        int filled = (shelf.getNumStock() + ITEMS_PER_SLOT - 1) / ITEMS_PER_SLOT;
        for (int i = 0; i < SHELF_TILES; i++) {
            int x = r.x + i * TILE;
            g.setColor(SHELF_SLOT);
            g.fillRect(x + 2, front + 2, TILE - 4, TILE - 4);
            if (type != Shelf.BLANK && i < filled) {
                drawSprite(g, type, x, front);
            }
        }
        if (type == Shelf.BLANK) {
            centerText(g, "EMPTY", r.x + r.width / 2, front + 21, SMALL_FONT, CREAM);
        }
        double ratio = shelf.getNumStock() / (double) Shelf.MAX_STOCK_PER_SHELF;
        int barY = front + TILE + 3;
        g.setColor(OUTLINE);
        g.fillRect(r.x, barY, r.width, 5);
        g.setColor(ratio > 0.5 ? GOOD : ratio > 0.2 ? GOLD : LOW);
        g.fillRect(r.x + 1, barY + 1, (int) Math.round((r.width - 2) * ratio), 3);
    }

    private void drawNextSpot(Graphics2D g, Rectangle r) {
        g.setColor(NEXT_SPOT);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{6f, 5f}, 0f));
        g.drawRect(r.x, r.y, r.width, r.height);
        g.setStroke(new BasicStroke(1f));
        centerText(g, "+ $" + Shelf.getNextShelfPrice(), r.x + r.width / 2, r.y + r.height / 2 + 5, SMALL_FONT, NEXT_SPOT);
    }

    private void drawSprite(Graphics2D g, int type, int x, int y) {
        if (sprites[type] != null) {
            g.drawImage(sprites[type], x, y, TILE, TILE, null);
        } else {
            g.setColor(OUTLINE);
            g.fillRect(x + 6, y + 6, 20, 20);
            g.setColor(GOLD);
            g.fillRect(x + 7, y + 7, 18, 18);
            centerText(g, Shelf.getItemStr(type).substring(0, 1), x + 16, y + 21, SMALL_FONT, OUTLINE);
        }
    }

    private void drawRegisters(Graphics2D g) {
        Employee[] cashiers = store.getEmployeesOfType(Employee.CASHIER);
        int count = Math.max(1, Math.min(MAX_REGISTERS, cashiers.length));
        int y = FLOOR_Y + 13 * TILE;
        for (int i = 0; i < count; i++) {
            int x = (2 + i * 4) * TILE;
            if (i < cashiers.length) {
                drawPerson(g, x + 24, y - 22, Employee.CASHIER, i);
            }
            g.setColor(OUTLINE);
            g.fillRect(x - 1, y - 9, 2 * TILE + 2, TILE + 10);
            g.setColor(COUNTER_TOP);
            g.fillRect(x, y - 8, 2 * TILE, 7);
            g.setColor(COUNTER_FRONT);
            g.fillRect(x, y, 2 * TILE, TILE);
            g.setColor(OUTLINE);
            g.fillRect(x + 5, y - 17, 20, 13);
            g.setColor(REGISTER);
            g.fillRect(x + 6, y - 16, 18, 11);
            g.setColor(SCREEN);
            g.fillRect(x + 9, y - 14, 9, 4);
        }
        if (cashiers.length > MAX_REGISTERS) {
            int x = (2 + (MAX_REGISTERS - 1) * 4) * TILE + TILE;
            centerText(g, "+" + (cashiers.length - MAX_REGISTERS) + " more", x, y + TILE + 18, SMALL_FONT, OUTLINE);
        }
    }

    private void drawStaff(Graphics2D g) {
        Employee[] stockers = store.getEmployeesOfType(Employee.RESTOCKER);
        for (int i = 0; i < stockers.length; i++) {
            int x = RESTOCKER_COLS[(i / 3) % RESTOCKER_COLS.length] * TILE + 8;
            int y = FLOOR_Y + (3 + (i % 3) * 3) * TILE + 10;
            drawPerson(g, x, y, Employee.RESTOCKER, i + 1);
            box(g, x + 15, y + 13, 9, 8, BOX);
        }
        Employee[] janitors = store.getEmployeesOfType(Employee.JANITOR);
        for (int i = 0; i < janitors.length; i++) {
            int x = JANITOR_COLS[(i / 3) % JANITOR_COLS.length] * TILE + 8;
            int y = FLOOR_Y + (3 + ((i + 1) % 3) * 3) * TILE + 10;
            g.setColor(MOP_STICK);
            g.fillRect(x + 15, y + 5, 2, 16);
            box(g, x + 13, y + 20, 7, 3, CREAM);
            drawPerson(g, x, y, Employee.JANITOR, i + 2);
        }
        Employee[] guards = store.getEmployeesOfType(Employee.SECURITY);
        for (int i = 0; i < guards.length; i++) {
            int x = GUARD_COLS[i % GUARD_COLS.length] * TILE + 8;
            int y = FLOOR_Y + 15 * TILE + 4;
            drawPerson(g, x, y, Employee.SECURITY, i + 3);
        }
    }

    private void drawPerson(Graphics2D g, int x, int y, int type, int seed) {
        box(g, x + 4, y, 8, 8, SKINS[seed % SKINS.length]);
        if (type == Employee.SECURITY) {
            g.setColor(REGISTER);
            g.fillRect(x + 4, y, 8, 3);
            g.fillRect(x + 2, y + 2, 12, 1);
        } else {
            g.setColor(HAIRS[(seed / SKINS.length + seed) % HAIRS.length]);
            g.fillRect(x + 4, y, 8, 3);
        }
        g.setColor(OUTLINE);
        g.fillRect(x + 6, y + 4, 1, 2);
        g.fillRect(x + 9, y + 4, 1, 2);
        box(g, x + 2, y + 9, 12, 8, SHIRTS[type]);
        box(g, x + 4, y + 18, 3, 4, PANTS);
        box(g, x + 9, y + 18, 3, 4, PANTS);
    }

    private void box(Graphics2D g, int x, int y, int w, int h, Color color) {
        g.setColor(OUTLINE);
        g.fillRect(x - 1, y - 1, w + 2, h + 2);
        g.setColor(color);
        g.fillRect(x, y, w, h);
    }

    private void drawHoverLabel(Graphics2D g) {
        Shelf[] shelves = store.getShelves();
        if (hoverShelf < 0 || hoverShelf > shelves.length || hoverShelf >= Shelf.MAX_SHELVES) {
            return;
        }
        String text;
        if (hoverShelf == shelves.length) {
            text = "Click to buy a new shelf for $" + Shelf.getNextShelfPrice();
        } else {
            Shelf shelf = shelves[hoverShelf];
            if (shelf.getItemType() == Shelf.BLANK) {
                text = "Shelf " + (hoverShelf + 1) + ": empty - click to choose an item";
            } else {
                text = "Shelf " + (hoverShelf + 1) + ": " + Shelf.getItemStr(shelf.getItemType()) + "  "
                        + shelf.getNumStock() + "/" + Shelf.MAX_STOCK_PER_SHELF + "  - click to manage";
            }
        }
        Rectangle r = shelfBounds(hoverShelf);
        g.setFont(SMALL_FONT);
        int w = g.getFontMetrics().stringWidth(text) + 14;
        int x = Math.max(4, Math.min(FLOOR_W - w - 4, r.x + r.width / 2 - w / 2));
        int y = r.y - 28;
        if (y < FLOOR_Y + TILE) {
            y = r.y + r.height + 12;
        }
        g.setColor(OUTLINE);
        g.fillRect(x, y, w, 20);
        g.setColor(CREAM);
        g.drawString(text, x + 7, y + 14);
    }

    private void drawStatsBar(Graphics2D g) {
        g.setColor(OUTLINE);
        g.fillRect(0, 0, W, BAR_H);
        g.setFont(BAR_FONT);
        int base = 26;
        g.setColor(GOLD);
        g.drawString(fit(store.getName(), g.getFontMetrics(), 230), 14, base);
        g.setColor(CREAM);
        g.drawString("Day " + Supermarket.getDay(), 260, base);
        g.drawString("Bank " + cash(store.getBankAccount()), 360, base);
        g.drawString("Debt " + cash(Math.abs(store.getDebt())), 580, base);
        drawStars(g, store.getStarRating(), 810, 11, 18);
        g.setColor(CREAM);
        g.drawString(String.valueOf(store.getStarRating()), 925, base);
        g.drawString("Clean " + store.getCleanliness() + "%", 990, base);
        g.drawString("Staff " + store.getNumEmployeesHired(), 1140, base);
    }

    private void drawStars(Graphics2D g, double rating, int x, int y, int size) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int i = 0; i < 5; i++) {
            int sx = x + i * (size + 4);
            Polygon star = star(sx, y, size);
            g.setColor(STAR_EMPTY);
            g.fillPolygon(star);
            double part = Math.max(0, Math.min(1, rating - i));
            if (part > 0) {
                Shape clip = g.getClip();
                g.clipRect(sx, y, (int) Math.ceil(size * part), size);
                g.setColor(GOLD);
                g.fillPolygon(star);
                g.setClip(clip);
            }
        }
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
    }

    private Polygon star(int x, int y, int size) {
        Polygon p = new Polygon();
        double cx = x + size / 2.0;
        double cy = y + size / 2.0;
        double outer = size / 2.0;
        double inner = outer * 0.45;
        for (int i = 0; i < 10; i++) {
            double angle = Math.PI / 5 * i - Math.PI / 2;
            double r = i % 2 == 0 ? outer : inner;
            p.addPoint((int) Math.round(cx + Math.cos(angle) * r), (int) Math.round(cy + Math.sin(angle) * r));
        }
        return p;
    }

    private void drawLog(Graphics2D g) {
        g.setColor(LOG_BG);
        g.fillRect(0, LOG_Y, FLOOR_W, H - LOG_Y);
        g.setColor(OUTLINE);
        g.fillRect(0, LOG_Y, FLOOR_W, 3);
        Shape clip = g.getClip();
        g.clipRect(0, LOG_Y, FLOOR_W, H - LOG_Y);
        g.setFont(LOG_FONT);
        int end = log.size() - logScroll;
        int start = Math.max(0, end - visibleLogLines());
        for (int i = start; i < end; i++) {
            g.setColor(i == log.size() - 1 ? CREAM : LOG_OLD);
            g.drawString(log.get(i), 12, LOG_Y + 20 + (i - start) * LOG_LINE_H);
        }
        if (logScroll > 0) {
            String hint = "scrolled up - wheel down for the newest";
            g.setFont(SMALL_FONT);
            int w = g.getFontMetrics().stringWidth(hint) + 12;
            g.setColor(OUTLINE);
            g.fillRect(FLOOR_W - w - 8, LOG_Y + 7, w, 18);
            g.setColor(GOLD);
            g.drawString(hint, FLOOR_W - w - 2, LOG_Y + 20);
        }
        g.setClip(clip);
    }

    private int visibleLogLines() {
        return (H - LOG_Y - 12) / LOG_LINE_H;
    }

    private void drawSidePanel(Graphics2D g) {
        g.setColor(SIDE_BG);
        g.fillRect(SIDE_X, BAR_H, SIDE_W, H - BAR_H);
        g.setColor(OUTLINE);
        g.fillRect(SIDE_X, BAR_H, 3, H - BAR_H);
        for (int i = 0; i < buttons.size(); i++) {
            GameButton b = buttons.get(i);
            Rectangle r = b.bounds;
            boolean hover = i == hoverButton;
            g.setColor(OUTLINE);
            g.fillRect(r.x - 2, r.y - 2, r.width + 4, r.height + 4);
            if (b.main) {
                g.setColor(hover ? BUTTON_MAIN_HOVER : BUTTON_MAIN);
            } else {
                g.setColor(hover ? BUTTON_HOVER : BUTTON);
            }
            g.fillRect(r.x, r.y, r.width, r.height);
            g.setColor(BUTTON_SHINE);
            g.fillRect(r.x, r.y, r.width, 3);
            centerText(g, b.label.get(), r.x + r.width / 2, r.y + 26, BUTTON_FONT, CREAM);
        }
        centerText(g, "Click a shelf to stock it", SIDE_X + SIDE_W / 2, H - 58, SMALL_FONT, LOG_OLD);
        centerText(g, "Mouse wheel scrolls the log", SIDE_X + SIDE_W / 2, H - 40, SMALL_FONT, LOG_OLD);
        centerText(g, "M turns the music on/off", SIDE_X + SIDE_W / 2, H - 22, SMALL_FONT, LOG_OLD);
    }

    private void centerText(Graphics2D g, String text, int centerX, int baseline, Font font, Color color) {
        g.setFont(font);
        g.setColor(color);
        g.drawString(text, centerX - g.getFontMetrics().stringWidth(text) / 2, baseline);
    }

    private String fit(String text, FontMetrics fm, int maxWidth) {
        if (fm.stringWidth(text) <= maxWidth) {
            return text;
        }
        while (text.length() > 1 && fm.stringWidth(text + "...") > maxWidth) {
            text = text.substring(0, text.length() - 1);
        }
        return text + "...";
    }

    static String cash(double amount) {
        return String.format("$%,.2f", amount);
    }

    private void captureOutput() {
        PrintStream console = System.out;
        System.setOut(new PrintStream(new OutputStream() {
            private final StringBuilder line = new StringBuilder();

            @Override
            public void write(int b) {
                console.write(b);
                if (b == '\n') {
                    addLog(line.toString());
                    line.setLength(0);
                } else if (b != '\r') {
                    line.append((char) b);
                }
            }
        }, true));
    }

    private void addLog(String text) {
        if (recording != null) {
            recording.add(text);
        }
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return;
        }
        log.add(trimmed);
        if (log.size() > LOG_LIMIT) {
            log.remove(0);
        }
        if (logScroll > 0) {
            logScroll++;
        }
        repaint();
    }

    private void say(String text) {
        System.out.println(text);
    }

    private void loadSprites() {
        for (int t = 0; t < Shelf.NUM_ITEMS; t++) {
            File file = new File(SPRITE_FOLDER + SPRITE_FILES[t] + ".png");
            try {
                sprites[t] = ImageIO.read(file);
            } catch (IOException e) {
                sprites[t] = null;
            }
            if (sprites[t] == null) {
                say("Missing sprite: " + file.getPath());
            }
        }
    }

    private Icon itemIcon(int type) {
        return sprites[type] == null ? null : new ImageIcon(sprites[type]);
    }

    private void createButtons() {
        addButton(() -> "Open Store (Day " + (Supermarket.getDay() + 1) + ")", this::openStore, true);
        addButton(() -> "Buy Stock", this::buyStockDialog, false);
        addButton(() -> "Sell Stock", this::sellStockDialog, false);
        addButton(() -> "Fill All Shelves", this::fillAllShelves, false);
        addButton(() -> store.getShelves().length >= Shelf.getMaxShelves() ? "Shelves Full"
                : "Buy Shelf ($" + Shelf.getNextShelfPrice() + ")", this::buyShelf, false);
        addButton(() -> "Set Prices", this::pricesDialog, false);
        addButton(() -> "Employees (" + store.getNumEmployeesHired() + ")", this::employeesDialog, false);
        addButton(() -> "Mail (" + store.getMailbox().length + ")", this::mailDialog, false);
        addButton(() -> store.getInsurance().isInsured() ? "Insurance: ON" : "Insurance: OFF", this::insuranceDialog, false);
        addButton(() -> "Pay Debt", this::payDebtDialog, false);
        addButton(() -> isFullscreen() ? "Windowed (Esc)" : "Fullscreen (F11)", this::toggleFullscreen, false);
        addButton(() -> Sound.isMusicOn() ? "Music: ON" : "Music: OFF", this::toggleMusic, false);
        addButton(() -> "Quit", this::quit, false);
    }

    private void addButton(Supplier<String> label, Runnable action, boolean main) {
        int y = BAR_H + 12 + buttons.size() * 46;
        buttons.add(new GameButton(new Rectangle(SIDE_X + 12, y, SIDE_W - 24, 40), label, action, main));
    }

    private void installInput() {
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                updateHover(toGame(e));
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                updateHover(toGame(e));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hoverButton = -1;
                hoverShelf = -1;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    click(e);
                }
            }

            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                scrollLog(toGame(e), e.getWheelRotation());
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addMouseWheelListener(mouse);
        bindKey(KeyEvent.VK_F11, "fullscreen", this::toggleFullscreen);
        bindKey(KeyEvent.VK_M, "music", this::toggleMusic);
        bindKey(KeyEvent.VK_ESCAPE, "windowed", () -> {
            if (isFullscreen()) {
                toggleFullscreen();
            }
        });
    }

    private void bindKey(int key, String name, Runnable action) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key, 0), name);
        getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    private Point toGame(MouseEvent e) {
        return new Point((int) Math.floor((e.getX() - offX) / scale), (int) Math.floor((e.getY() - offY) / scale));
    }

    void updateHover(Point p) {
        int newButton = -1;
        for (int i = 0; i < buttons.size(); i++) {
            if (buttons.get(i).bounds.contains(p)) {
                newButton = i;
            }
        }
        int newShelf = -1;
        int last = Math.min(store.getShelves().length, Shelf.MAX_SHELVES - 1);
        for (int i = 0; i <= last; i++) {
            if (shelfBounds(i).contains(p)) {
                newShelf = i;
            }
        }
        if (newButton != hoverButton || newShelf != hoverShelf) {
            hoverButton = newButton;
            hoverShelf = newShelf;
            repaint();
        }
        setCursor(Cursor.getPredefinedCursor(newButton >= 0 || newShelf >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    private void scrollLog(Point p, int rotation) {
        if (p.y < LOG_Y || p.x >= FLOOR_W) {
            return;
        }
        int most = Math.max(0, log.size() - visibleLogLines());
        logScroll = Math.max(0, Math.min(most, logScroll - rotation * 3));
        repaint();
    }

    private void click(MouseEvent e) {
        Point p = toGame(e);
        for (GameButton b : buttons) {
            if (b.bounds.contains(p)) {
                b.action.run();
                afterAction();
                return;
            }
        }
        Shelf[] shelves = store.getShelves();
        for (int i = 0; i < shelves.length; i++) {
            if (shelfBounds(i).contains(p)) {
                showShelfMenu(shelves[i], e);
                return;
            }
        }
        if (shelves.length < Shelf.MAX_SHELVES && shelfBounds(shelves.length).contains(p)) {
            buyShelf();
            afterAction();
        }
    }

    private void afterAction() {
        hoverButton = -1;
        hoverShelf = -1;
        repaint();
    }

    private void showShelfMenu(Shelf shelf, MouseEvent e) {
        JPopupMenu menu = new JPopupMenu();
        JMenu choose = new JMenu("Choose item");
        for (int t = 0; t < Shelf.NUM_ITEMS; t++) {
            int type = t;
            choose.add(menuItem(Shelf.getItemStr(t) + "  (backroom: " + store.getStock(t) + ")", itemIcon(t),
                    () -> setShelfItem(shelf, type)));
        }
        menu.add(choose);
        menu.add(menuItem("Fill from backroom", null, () -> fillShelf(shelf)));
        menu.add(menuItem("Empty into backroom", null, () -> emptyShelf(shelf)));
        menu.addSeparator();
        menu.add(menuItem("Sell shelf (refund $" + shelf.getBOUGHT_PRICE() + ")", null, () -> sellShelf(shelf)));
        menu.show(this, e.getX(), e.getY());
    }

    private JMenuItem menuItem(String text, Icon icon, Runnable action) {
        JMenuItem item = new JMenuItem(text, icon);
        item.addActionListener(a -> {
            action.run();
            afterAction();
        });
        return item;
    }

    private int shelfNumber(Shelf shelf) {
        Shelf[] shelves = store.getShelves();
        for (int i = 0; i < shelves.length; i++) {
            if (shelves[i] == shelf) {
                return i + 1;
            }
        }
        return 0;
    }

    void setShelfItem(Shelf shelf, int type) {
        store.emptyShelf(shelf);
        shelf.setItemType(type);
        int moved = store.fillShelf(shelf, shelf.getRoom());
        if (moved > 0) {
            say("Shelf " + shelfNumber(shelf) + " now holds " + Shelf.getItemStr(type) + ". Moved " + moved + " from the backroom.");
        } else {
            say("Shelf " + shelfNumber(shelf) + " now holds " + Shelf.getItemStr(type) + ". Buy some from BulkMart to fill it.");
        }
    }

    void fillShelf(Shelf shelf) {
        if (shelf.getItemType() == Shelf.BLANK) {
            say("Choose an item for this shelf first.");
            return;
        }
        int moved = store.fillShelf(shelf, shelf.getRoom());
        say("Moved " + moved + " " + Shelf.getItemStr(shelf.getItemType()) + " onto shelf " + shelfNumber(shelf) + ".");
    }

    void emptyShelf(Shelf shelf) {
        store.emptyShelf(shelf);
        say("Shelf " + shelfNumber(shelf) + " was emptied into the backroom.");
    }

    void sellShelf(Shelf shelf) {
        if (store.getShelves().length <= 1) {
            say("You need at least one shelf!");
            return;
        }
        int number = shelfNumber(shelf);
        store.emptyShelf(shelf);
        store.setBankAccount(store.getBankAccount() + shelf.getBOUGHT_PRICE());
        store.deleteShelf(shelf);
        say("Sold shelf " + number + " for $" + shelf.getBOUGHT_PRICE() + ". Its items went to the backroom.");
    }

    void buyShelf() {
        int price = Shelf.getNextShelfPrice();
        if (store.getShelves().length >= Shelf.getMaxShelves()) {
            say("You already have the max of " + Shelf.getMaxShelves() + " shelves.");
        } else if (store.getBankAccount() < price) {
            say("You can't afford a new shelf ($" + price + ").");
        } else {
            store.setBankAccount(store.getBankAccount() - price);
            store.addShelf();
            say("Bought a new shelf for $" + price + ". Click it to choose an item.");
        }
    }

    void fillAllShelves() {
        store.stockAllShelves();
    }

    private void openStore() {
        List<String> report = runDay();
        JTextArea text = textArea(22, 56);
        text.setLineWrap(false);
        text.setText(String.join("\n", report));
        text.setCaretPosition(0);
        JOptionPane.showMessageDialog(this, new JScrollPane(text), "Day " + Supermarket.getDay() + " report",
                JOptionPane.PLAIN_MESSAGE);
        checkGameEnd();
    }

    List<String> runDay() {
        recording = new ArrayList<>();
        store.openStore();
        List<String> report = recording;
        recording = null;
        while (!report.isEmpty() && report.get(0).trim().isEmpty()) {
            report.remove(0);
        }
        while (!report.isEmpty() && report.get(report.size() - 1).trim().isEmpty()) {
            report.remove(report.size() - 1);
        }
        logScroll = 0;
        repaint();
        return report;
    }

    private void checkGameEnd() {
        if (store.isGameOver()) {
            endGame("GAME OVER", "Your debt reached " + cash(Math.abs(store.getDebt()))
                    + ". The loan sharks are here!\nYou lasted " + Supermarket.getDay() + " days.");
        } else if (store.isDebtFree()) {
            endGame("YOU WIN!", "You paid off all your debt in " + Supermarket.getDay() + " days!");
        }
    }

    private void endGame(String title, String message) {
        Sound.stopMusic();
        repaint();
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
        System.exit(0);
    }

    private void buyStockDialog() {
        JComboBox<Integer> items = itemCombo(t -> Shelf.getItemStr(t) + "   $" + Main.money(Supermarket.getSupplierPrice(t))
                + " each   (backroom: " + store.getStock(t) + ")");
        JSpinner amount = new JSpinner(new SpinnerNumberModel(100, 1, 10000, 10));
        JLabel total = new JLabel();
        Runnable refresh = () -> total.setText("Total: " + cash(Supermarket.getSupplierPrice(selected(items)) * spinnerInt(amount))
                + "     Bank: " + cash(store.getBankAccount()));
        items.addActionListener(a -> refresh.run());
        amount.addChangeListener(c -> refresh.run());
        refresh.run();
        if (!ask("Buy stock from BulkMart", column("Item:", items, "Amount:", amount, total))) {
            return;
        }
        int type = selected(items);
        int n = spinnerInt(amount);
        if (store.buyStock(type, n)) {
            say("Bought " + n + " " + Shelf.getItemStr(type) + " for " + cash(Supermarket.getSupplierPrice(type) * n) + ".");
        } else {
            say("You can't afford " + n + " " + Shelf.getItemStr(type) + ".");
        }
    }

    private void sellStockDialog() {
        JComboBox<Integer> items = itemCombo(t -> Shelf.getItemStr(t) + "   $"
                + Main.money(Supermarket.getSupplierPrice(t) * Supermarket.SELL_BACK_RATE)
                + " each   (backroom: " + store.getStock(t) + ")");
        SpinnerNumberModel model = new SpinnerNumberModel(0, 0, 0, 10);
        JSpinner amount = new JSpinner(model);
        JLabel total = new JLabel();
        Runnable refresh = () -> total.setText("You get: " + cash(Supermarket.getSupplierPrice(selected(items))
                * Supermarket.SELL_BACK_RATE * spinnerInt(amount)));
        Runnable pick = () -> {
            int have = store.getStock(selected(items));
            model.setMaximum(have);
            model.setValue(have);
            refresh.run();
        };
        items.addActionListener(a -> pick.run());
        amount.addChangeListener(c -> refresh.run());
        pick.run();
        if (!ask("Sell stock to BulkMart (75% refund)", column("Item:", items, "Amount:", amount, total))) {
            return;
        }
        int type = selected(items);
        int n = spinnerInt(amount);
        if (n <= 0) {
            say("Nothing was sold.");
        } else if (store.sellStock(type, n)) {
            say("Sold " + n + " " + Shelf.getItemStr(type) + ".");
        } else {
            say("You don't have that many " + Shelf.getItemStr(type) + ".");
        }
    }

    private void pricesDialog() {
        JComboBox<Integer> items = itemCombo(t -> Shelf.getItemStr(t) + "   yours $" + Main.money(Supermarket.getPrice(t))
                + "   market $" + Main.money(Supermarket.getMarketPrice(t))
                + "   cost $" + Main.money(Supermarket.getSupplierPrice(t)));
        JSpinner price = new JSpinner(new SpinnerNumberModel(Supermarket.getPrice(0), 0.01, 1000.0, 0.25));
        price.setEditor(new JSpinner.NumberEditor(price, "0.00"));
        items.addActionListener(a -> price.setValue(Supermarket.getPrice(selected(items))));
        if (!ask("Set prices", column("Item:", items, "New price ($):", price,
                "Cheaper than market = customers buy more. Pricier = they buy less."))) {
            return;
        }
        int type = selected(items);
        Supermarket.setPrice(type, spinnerDouble(price));
        say(Shelf.getItemStr(type) + " now sells for $" + Main.money(Supermarket.getPrice(type)) + ".");
    }

    private void employeesDialog() {
        String summary = "<html>Cashiers: " + count(Employee.CASHIER) + " (can serve " + store.getCashierCapacity()
                + " customers a day)<br>Restockers: " + count(Employee.RESTOCKER)
                + "<br>Janitors: " + count(Employee.JANITOR)
                + "<br>Security: " + count(Employee.SECURITY) + "</html>";
        Employee[] all = store.getAllEmployees();
        if (all.length == 0) {
            JOptionPane.showMessageDialog(this, column(summary, "You have no employees. Check your mail for job applications!"),
                    "Employees", JOptionPane.PLAIN_MESSAGE);
            return;
        }
        JComboBox<String> list = new JComboBox<>();
        for (Employee e : all) {
            list.addItem(e.shortInfo() + "   $" + e.getWage() + "/day");
        }
        JTextArea details = textArea(3, 44);
        Runnable refresh = () -> {
            Employee e = all[list.getSelectedIndex()];
            details.setText(e + "\nHired on day " + e.getDayHired());
        };
        list.addActionListener(a -> refresh.run());
        refresh.run();
        Object[] options = {"Give raise (+$" + Employee.WAGE_PER_LEVEL + "/day)", "Fire", "Close"};
        int choice = showOptions(column(summary, list, new JScrollPane(details)), "Employees", options, 2);
        Employee e = all[list.getSelectedIndex()];
        if (choice == 0) {
            if (e.levelUp()) {
                say(e.getName() + " is now level " + e.getLevel() + " and earns $" + e.getWage() + "/day.");
            } else {
                say(e.getName() + " is already max level!");
            }
        } else if (choice == 1) {
            store.deleteEmployee(e);
            say(e.getName() + " has been fired.");
        }
    }

    private int count(int type) {
        return store.getEmployeesOfType(type).length;
    }

    private void mailDialog() {
        while (true) {
            Letter[] mail = store.getMailbox();
            if (mail.length == 0) {
                say("Your mailbox is empty.");
                return;
            }
            JList<Letter> list = new JList<>(mail);
            list.setSelectedIndex(0);
            list.setVisibleRowCount(Math.min(12, mail.length));
            list.setFixedCellWidth(380);
            int choice = showOptions(new JScrollPane(list), "Mailbox (" + mail.length + " letters)", new Object[]{"Read", "Close"}, 0);
            if (choice != 0 || list.getSelectedValue() == null) {
                return;
            }
            readLetter(list.getSelectedValue());
        }
    }

    private void readLetter(Letter letter) {
        JTextArea text = textArea(16, 48);
        text.setText(letter.read());
        text.setCaretPosition(0);
        JScrollPane pane = new JScrollPane(text);
        if (letter.getType() == Letter.JOB_APPLICATION) {
            Employee applicant = letter.getApplicant();
            Object[] options = {"Hire " + applicant.getName(), "Reject", "Keep for later"};
            int choice = showOptions(pane, letter.getTitle(), options, 2);
            if (choice == 0) {
                store.hireEmployee(applicant);
                store.deleteLetter(letter);
                say("You hired " + applicant.shortInfo() + "!");
            } else if (choice == 1) {
                store.deleteLetter(letter);
                say("Application thrown in the trash.");
            }
        } else if (showOptions(pane, letter.getTitle(), new Object[]{"Throw away", "Keep"}, 1) == 0) {
            store.deleteLetter(letter);
        }
    }

    private void insuranceDialog() {
        Insurance insurance = store.getInsurance();
        if (insurance.isInsured()) {
            String text = "<html>You are insured with Wakanda Insurance.<br>Daily payment: $" + insurance.getPremium() + "</html>";
            if (showOptions(text, "Insurance", new Object[]{"Cancel insurance", "Close"}, 1) == 0) {
                insurance.setInsured(false);
                say("Your insurance has been cancelled.");
            }
        } else {
            String text = "<html>You are not insured.<br>For $" + insurance.getPremium()
                    + "/day, if you get robbed we pay back what was stolen plus " + (int) Math.round(Insurance.PAYOUT_BONUS * 100)
                    + "% extra.<br>Each claim raises the daily payment by "
                    + (int) Math.round((Insurance.PREMIUM_INCREASE - 1) * 100) + "%.</html>";
            if (showOptions(text, "Insurance", new Object[]{"Buy insurance", "Close"}, 1) == 0) {
                insurance.setInsured(true);
                say("You are now insured!");
            }
        }
    }

    private void payDebtDialog() {
        int max = (int) Math.min(store.getBankAccount(), Math.ceil(Math.abs(store.getDebt())));
        if (max <= 0) {
            say("You don't have any money to pay toward your debt.");
            return;
        }
        JSpinner amount = new JSpinner(new SpinnerNumberModel(max, 1, max, 100));
        if (!ask("Pay toward debt", column("Bank: " + cash(store.getBankAccount()),
                "Debt owed: " + cash(Math.abs(store.getDebt())), "Amount to pay:", amount))) {
            return;
        }
        double paid = store.payDebt(spinnerInt(amount));
        if (paid > 0) {
            say("You paid " + cash(paid) + ". You now owe " + cash(Math.abs(store.getDebt())) + ".");
        }
        checkGameEnd();
    }

    private void quit() {
        if (JOptionPane.showConfirmDialog(this, "Quit the game?", "Quit", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    void toggleMusic() {
        Sound.toggleMusic();
        repaint();
    }

    boolean isFullscreen() {
        Window window = SwingUtilities.getWindowAncestor(this);
        return window instanceof Frame && ((Frame) window).isUndecorated();
    }

    void toggleFullscreen() {
        Window window = SwingUtilities.getWindowAncestor(this);
        if (!(window instanceof JFrame)) {
            return;
        }
        JFrame frame = (JFrame) window;
        boolean full = frame.isUndecorated();
        frame.dispose();
        frame.setUndecorated(!full);
        if (full) {
            frame.setExtendedState(JFrame.NORMAL);
            frame.pack();
            frame.setLocationRelativeTo(null);
        } else {
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        }
        frame.setVisible(true);
        afterAction();
    }

    private JComboBox<Integer> itemCombo(IntFunction<String> text) {
        JComboBox<Integer> box = new JComboBox<>();
        for (int t = 0; t < Shelf.NUM_ITEMS; t++) {
            box.addItem(t);
        }
        box.setMaximumRowCount(Shelf.NUM_ITEMS);
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                int type = (Integer) value;
                setText(text.apply(type));
                setIcon(itemIcon(type));
                return this;
            }
        });
        return box;
    }

    private int selected(JComboBox<Integer> items) {
        return (Integer) items.getSelectedItem();
    }

    private int spinnerInt(JSpinner spinner) {
        commitOrReset(spinner);
        return ((Number) spinner.getValue()).intValue();
    }

    private double spinnerDouble(JSpinner spinner) {
        commitOrReset(spinner);
        return ((Number) spinner.getValue()).doubleValue();
    }

    private void commitOrReset(JSpinner spinner) {
        try {
            spinner.commitEdit();
        } catch (ParseException e) {
            ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().setValue(spinner.getValue());
        }
    }

    private JPanel column(Object... parts) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        for (Object part : parts) {
            JComponent component = part instanceof JComponent ? (JComponent) part : new JLabel(part.toString());
            component.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(component);
            panel.add(Box.createVerticalStrut(6));
        }
        return panel;
    }

    private JTextArea textArea(int rows, int columns) {
        JTextArea area = new JTextArea(rows, columns);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        return area;
    }

    private boolean ask(String title, JComponent content) {
        return JOptionPane.showConfirmDialog(this, content, title, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    private int showOptions(Object message, String title, Object[] options, int defaultOption) {
        return JOptionPane.showOptionDialog(this, message, title, JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, options, options[defaultOption]);
    }

    private static class GameButton {
        final Rectangle bounds;
        final Supplier<String> label;
        final Runnable action;
        final boolean main;

        GameButton(Rectangle bounds, Supplier<String> label, Runnable action, boolean main) {
            this.bounds = bounds;
            this.label = label;
            this.action = action;
            this.main = main;
        }
    }
}

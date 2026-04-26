package inventory;

import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    private static InventoryManager manager;
    private static final Scanner     scanner = new Scanner(System.in);
    private static final String      DATA_DIR = "data";

    public static void main(String[] args) {
        printBanner();

        try {
            manager = new InventoryManager(DATA_DIR);
        } catch (IOException e) {
            System.err.println("FATAL: Cannot initialise data directory — " + e.getMessage());
            return;
        }

        runMainLoop();
        System.out.println("\nGoodbye!");
        scanner.close();
    }

    private static void runMainLoop() {
        boolean running = true;
        while (running) {
            if (!manager.isLoggedIn()) {
                running = showAuthMenu();
            } else {
                showInventoryMenu();
            }
        }
    }

    private static boolean showAuthMenu() {
        System.out.println("\n╔══════════════════════════════╗");
        System.out.println("║      INVENTORY SYSTEM        ║");
        System.out.println("╠══════════════════════════════╣");
        System.out.println("║  1. Login                    ║");
        System.out.println("║  2. Register new account     ║");
        System.out.println("║  0. Exit                     ║");
        System.out.println("╚══════════════════════════════╝");
        System.out.print("Choice: ");

        int choice = readInt();
        switch (choice) {
            case 1  -> handleLogin();
            case 2  -> handleRegister();
            case 0  -> { return false; }
            default -> System.out.println("  [!] Invalid option. Try again.");
        }
        return true;
    }

    private static void handleLogin() {
        System.out.println("  (type 0 at any prompt to go back)");
        System.out.print("  User ID  : ");
        String userId = scanner.nextLine().trim();
        if (userId.equals("0")) { System.out.println("  Cancelled."); return; }

        System.out.print("  Password : ");
        String password = scanner.nextLine().trim();
        if (password.equals("0")) { System.out.println("  Cancelled."); return; }

        try {
            manager.login(userId, password);
            System.out.println("  ✓ Welcome, " + manager.getCurrentUser().getUsername() + "!");
        } catch (SecurityException e) {
            System.out.println("  [!] Login failed: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("  [!] Input error: " + e.getMessage());
        }
    }

    private static void handleRegister() {
        System.out.println("  (type 0 at any prompt to go back)");
        System.out.print("  Choose a User ID : ");
        String userId = scanner.nextLine().trim();
        if (userId.equals("0")) { System.out.println("  Cancelled."); return; }

        System.out.print("  Username         : ");
        String username = scanner.nextLine().trim();
        if (username.equals("0")) { System.out.println("  Cancelled."); return; }

        System.out.print("  Password (min 4) : ");
        String password = scanner.nextLine().trim();
        if (password.equals("0")) { System.out.println("  Cancelled."); return; }

        try {
            manager.register(userId, username, password);
            System.out.println("  ✓ Account created. You can now log in.");
        } catch (IllegalArgumentException e) {
            System.out.println("  [!] Registration error: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("  [!] Could not save account to disk: " + e.getMessage());
        }
    }

    private static void showInventoryMenu() {
        Inventory inv = manager.getCurrentInventory();
        String    who = manager.getCurrentUser().getUsername();

        System.out.println("\n┌─────────────────────────────────────────┐");
        System.out.printf ("│  %s's Inventory  (%d products, $%.2f total)%n",
                who, inv.productCount(), inv.totalInventoryValue());
        System.out.println("├─────────────────────────────────────────┤");
        System.out.println("│  1. View all products                   │");
        System.out.println("│  2. Add product                         │");
        System.out.println("│  3. Update product                      │");
        System.out.println("│  4. Remove product                      │");
        System.out.println("│  5. Restock product                     │");
        System.out.println("│  6. Search by name                      │");
        System.out.println("│  7. Search by category                  │");
        System.out.println("│  8. View low-stock items                │");
        System.out.println("│  9. View action history                 │");
        System.out.println("│  0. Logout                              │");
        System.out.println("└─────────────────────────────────────────┘");
        System.out.print("Choice: ");

        int choice = readInt();
        switch (choice) {
            case 1  -> listAllProducts(inv);
            case 2  -> addProductMenu(inv);
            case 3  -> updateProductMenu(inv);
            case 4  -> removeProductMenu(inv);
            case 5  -> restockMenu(inv);
            case 6  -> searchByNameMenu(inv);
            case 7  -> searchByCategoryMenu(inv);
            case 8  -> lowStockMenu(inv);
            case 9  -> viewHistory(inv);
            case 0  -> manager.logout();
            default -> System.out.println("  [!] Invalid option.");
        }
    }

    private static void listAllProducts(Inventory inv) {
        List<Product> all = inv.getAllProducts();
        if (all.isEmpty()) { System.out.println("  (no products yet)"); return; }
        System.out.println();
        all.forEach(p -> System.out.println("  " + p));
        System.out.printf("  ── Total inventory value: $%.2f%n", inv.totalInventoryValue());
    }

    private static void addProductMenu(Inventory inv) {
        System.out.println("  (type 0 at any prompt to go back)");
        try {
            System.out.print("  Product ID   : ");
            String id = scanner.nextLine().trim();
            if (id.equals("0")) { System.out.println("  Cancelled."); return; }

            System.out.print("  Name         : ");
            String name = scanner.nextLine().trim();
            if (name.equals("0")) { System.out.println("  Cancelled."); return; }

            System.out.print("  Category     : ");
            String cat = scanner.nextLine().trim();
            if (cat.equals("0")) { System.out.println("  Cancelled."); return; }

            System.out.print("  Price ($)    : ");
            String priceInput = scanner.nextLine().trim();
            if (priceInput.equals("0")) { System.out.println("  Cancelled."); return; }
            double price = Double.parseDouble(priceInput);

            System.out.print("  Quantity     : ");
            String qtyInput = scanner.nextLine().trim();
            if (qtyInput.equals("0")) { System.out.println("  Cancelled."); return; }
            int qty = Integer.parseInt(qtyInput);

            Product p = new Product(id, name, cat, price, qty);
            inv.addProduct(p);
            System.out.println("  ✓ Product added and saved.");
        } catch (IllegalArgumentException e) {
            System.out.println("  [!] Could not add product: " + e.getMessage());
        }
    }

    private static void updateProductMenu(Inventory inv) {
        System.out.println("  (type 0 to go back)");
        System.out.print("  Product ID to update: ");
        String id = scanner.nextLine().trim();
        if (id.equals("0")) { System.out.println("  Cancelled."); return; }

        try {
            Product p = inv.getProduct(id);
            System.out.println("  Current: " + p);

            System.out.print("  New name     (Enter to keep, 0 to cancel): ");
            String name = scanner.nextLine().trim();
            if (name.equals("0")) { System.out.println("  Cancelled."); return; }

            System.out.print("  New category (Enter to keep, 0 to cancel): ");
            String cat = scanner.nextLine().trim();
            if (cat.equals("0")) { System.out.println("  Cancelled."); return; }

            System.out.print("  New price    (-1 to keep, 0 to cancel): ");
            String priceInput = scanner.nextLine().trim();
            if (priceInput.equals("0")) { System.out.println("  Cancelled."); return; }
            double price = priceInput.isEmpty() ? -1 : Double.parseDouble(priceInput);

            System.out.print("  New quantity (-1 to keep, 0 to cancel): ");
            String qtyInput = scanner.nextLine().trim();
            if (qtyInput.equals("0")) { System.out.println("  Cancelled."); return; }
            int qty = qtyInput.isEmpty() ? -1 : Integer.parseInt(qtyInput);

            inv.updateProduct(id,
                    name.isEmpty() ? null : name,
                    cat.isEmpty()  ? null : cat,
                    price, qty);
            System.out.println("  ✓ Product updated and saved.");
        } catch (NoSuchElementException e) {
            System.out.println("  [!] Product not found: " + id);
        } catch (IllegalArgumentException e) {
            System.out.println("  [!] Update error: " + e.getMessage());
        }
    }

    private static void removeProductMenu(Inventory inv) {
        System.out.println("  (type 0 to go back)");
        System.out.print("  Product ID to remove: ");
        String id = scanner.nextLine().trim();
        if (id.equals("0")) { System.out.println("  Cancelled."); return; }

        System.out.print("  Confirm remove '" + id + "'? (yes/no): ");
        String confirm = scanner.nextLine().trim();
        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("  Cancelled.");
            return;
        }

        try {
            inv.removeProduct(id);
            System.out.println("  ✓ Product removed and saved.");
        } catch (NoSuchElementException e) {
            System.out.println("  [!] Product not found: " + id);
        }
    }

    private static void restockMenu(Inventory inv) {
        System.out.println("  (type 0 to go back)");
        System.out.print("  Product ID   : ");
        String id = scanner.nextLine().trim();
        if (id.equals("0")) { System.out.println("  Cancelled."); return; }

        System.out.print("  Add quantity (0 to cancel): ");
        String input = scanner.nextLine().trim();
        if (input.equals("0")) { System.out.println("  Cancelled."); return; }

        try {
            int amount = Integer.parseInt(input);
            inv.restockProduct(id, amount);
            System.out.printf("  ✓ Restocked. New qty: %d%n",
                    inv.getProduct(id).getQuantity());
        } catch (NoSuchElementException | IllegalArgumentException e) {
            System.out.println("  [!] Restock error: " + e.getMessage());
        }
    }

    private static void searchByNameMenu(Inventory inv) {
        System.out.println("  (type 0 to go back)");
        System.out.print("  Keyword: ");
        String kw = scanner.nextLine().trim();
        if (kw.equals("0")) { System.out.println("  Cancelled."); return; }
        List<Product> results = inv.searchByName(kw);
        printResults(results, "name contains '" + kw + "'");
    }

    private static void searchByCategoryMenu(Inventory inv) {
        System.out.println("  (type 0 to go back)");
        System.out.print("  Category: ");
        String cat = scanner.nextLine().trim();
        if (cat.equals("0")) { System.out.println("  Cancelled."); return; }
        List<Product> results = inv.searchByCategory(cat);
        printResults(results, "category '" + cat + "'");
    }

    private static void lowStockMenu(Inventory inv) {
        System.out.print("  Low-stock threshold (default 10): ");
        String raw = scanner.nextLine().trim();
        int threshold = 10;
        try {
            if (!raw.isEmpty()) threshold = Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            System.out.println("  [!] Invalid number — using default 10.");
        }
        List<Product> results = inv.getLowStock(threshold);
        printResults(results, "qty <= " + threshold);
    }

    private static void viewHistory(Inventory inv) {
        List<String> history = inv.getFullHistory();
        if (history.isEmpty()) { System.out.println("  (no history yet)"); return; }
        System.out.println();
        for (int i = 0; i < history.size(); i++)
            System.out.printf("  #%-3d %s%n", i + 1, history.get(i));
    }

    private static void printResults(List<Product> results, String filter) {
        if (results.isEmpty()) {
            System.out.println("  No products match: " + filter);
            return;
        }
        System.out.println("  Results (" + filter + "):");
        results.forEach(p -> System.out.println("    " + p));
    }

    private static int readInt() {
        try {
            String line = scanner.nextLine().trim();
            return line.isEmpty() ? -1 : Integer.parseInt(line);
        } catch (NumberFormatException e) {
            System.out.println("  [!] Expected a whole number — defaulting to -1.");
            return -1;
        }
    }

    private static double readDouble() {
        try {
            String line = scanner.nextLine().trim();
            return line.isEmpty() ? -1.0 : Double.parseDouble(line);
        } catch (NumberFormatException e) {
            System.out.println("  [!] Expected a decimal number — defaulting to -1.");
            return -1.0;
        }
    }

    private static void printBanner() {
        System.out.println("╔════════════════════════════════════════════╗");
        System.out.println("║        MULTI-USER INVENTORY SYSTEM         ║");
        System.out.println("║   File I/O • OOP • Custom Data Structures  ║");
        System.out.println("╚════════════════════════════════════════════╝");
    }
}
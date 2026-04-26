package inventory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class Inventory {

    private final String            ownerId;
    private final ProductLinkedList products;
    private final ActionStack<String> actionHistory;
    private final FileManager       fileManager;

    public Inventory(String ownerId, FileManager fileManager) {
        this.ownerId       = ownerId;
        this.products      = new ProductLinkedList();
        this.actionHistory = new ActionStack<>();
        this.fileManager   = fileManager;
        loadFromDisk();
    }

    private void loadFromDisk() {
        try {
            List<Product> saved = fileManager.loadProducts(ownerId);
            products.clear();
            for (Product p : saved) products.addLast(p);
        } catch (IOException e) {
            System.err.println("[Inventory] Warning: could not load products for "
                    + ownerId + " — " + e.getMessage());
        }

        try {
            List<String> history = fileManager.loadHistory(ownerId);
            for (String action : history) actionHistory.push(action);
        } catch (IOException e) {
            System.err.println("[Inventory] Warning: could not load history for "
                    + ownerId + " — " + e.getMessage());
        }
    }

    private void saveToDisk() {
        try {
            fileManager.saveProducts(ownerId, products);
        } catch (IOException e) {
            System.err.println("[Inventory] Error saving products: " + e.getMessage());
        }
    }

    private void persistAction(String action) {
        try {
            fileManager.appendHistory(ownerId, action);
        } catch (IOException e) {
            System.err.println("[Inventory] Error saving history: " + e.getMessage());
        }
    }

    public void addProduct(Product product) {
        if (product == null)
            throw new IllegalArgumentException("Product cannot be null.");
        if (products.find(product.getProductId()) != null)
            throw new IllegalArgumentException(
                    "Product ID already exists: " + product.getProductId());

        products.addLast(product);
        String action = "ADD: " + product.getProductId() + " - " + product.getName();
        actionHistory.push(action);
        saveToDisk();
        persistAction(action);
    }

    public Product getProduct(String productId) {
        if (productId == null || productId.isBlank())
            throw new IllegalArgumentException("Product ID cannot be empty.");
        Product p = products.find(productId);
        if (p == null)
            throw new NoSuchElementException("Product not found: " + productId);
        return p;
    }

    public void updateProduct(String productId, String name, String category,
                              double price, int quantity) {
        Product p      = getProduct(productId);
        String  before = p.toString();

        try {
            if (name     != null && !name.isBlank())     p.setName(name);
            if (category != null && !category.isBlank()) p.setCategory(category);
            if (price    >= 0)                            p.setPrice(price);
            if (quantity >= 0)                            p.setQuantity(quantity);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Update failed: " + e.getMessage(), e);
        }

        String action = "UPDATE: " + productId + " | before: " + before;
        actionHistory.push(action);
        saveToDisk();
        persistAction(action);
    }

    public void removeProduct(String productId) {
        Product p = getProduct(productId);
        products.remove(productId);
        String action = "REMOVE: " + productId + " - " + p.getName();
        actionHistory.push(action);
        saveToDisk();
        persistAction(action);
    }

    public void restockProduct(String productId, int amount) {
        if (amount <= 0)
            throw new IllegalArgumentException("Restock amount must be positive.");
        Product p = getProduct(productId);
        p.setQuantity(p.getQuantity() + amount);
        String action = "RESTOCK: " + productId + " +" + amount;
        actionHistory.push(action);
        saveToDisk();
        persistAction(action);
    }

    public List<Product> searchByCategory(String category) {
        List<Product> result = new ArrayList<>();
        for (Product p : products)
            if (p.getCategory().equalsIgnoreCase(category)) result.add(p);
        return result;
    }

    public List<Product> searchByName(String keyword) {
        List<Product> result = new ArrayList<>();
        for (Product p : products)
            if (p.getName().toLowerCase().contains(keyword.toLowerCase())) result.add(p);
        return result;
    }

    public List<Product> getLowStock(int threshold) {
        List<Product> result = new ArrayList<>();
        for (Product p : products)
            if (p.isLowStock(threshold)) result.add(p);
        return result;
    }

    public double totalInventoryValue() {
        double total = 0;
        for (Product p : products) total += p.totalValue();
        return total;
    }

    public int productCount() { return products.size(); }

    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        for (Product p : products) list.add(p);
        return list;
    }

    public String getLastAction() {
        return actionHistory.isEmpty() ? "(no actions yet)" : actionHistory.peek();
    }

    public List<String> getFullHistory() {
        List<String>       history = new ArrayList<>();
        ActionStack<String> temp   = new ActionStack<>();

        while (!actionHistory.isEmpty()) {
            String a = actionHistory.pop();
            history.add(0, a);
            temp.push(a);
        }
        while (!temp.isEmpty()) actionHistory.push(temp.pop());
        return history;
    }

    public String getOwnerId() { return ownerId; }
}
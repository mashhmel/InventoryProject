package inventory;

public class Product {

    private final String productId;
    private String name;
    private String category;
    private double price;
    private int quantity;

    public Product(String productId, String name, String category,
                   double price, int quantity) {
        validateId(productId);
        validatePrice(price);
        validateQuantity(quantity);
        this.productId = productId;
        this.name      = (name != null ? name.trim() : "");
        this.category  = (category != null ? category.trim() : "");
        this.price     = price;
        this.quantity  = quantity;
    }

    private static void validateId(String id) {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("Product ID cannot be empty.");
    }

    private static void validatePrice(double price) {
        if (price < 0)
            throw new IllegalArgumentException("Price cannot be negative.");
    }

    private static void validateQuantity(int qty) {
        if (qty < 0)
            throw new IllegalArgumentException("Quantity cannot be negative.");
    }

    public String getProductId() { return productId; }
    public String getName()      { return name; }
    public String getCategory()  { return category; }
    public double getPrice()     { return price; }
    public int    getQuantity()  { return quantity; }

    public void setName(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name cannot be empty.");
        this.name = name.trim();
    }

    public void setCategory(String category) {
        if (category == null || category.isBlank())
            throw new IllegalArgumentException("Category cannot be empty.");
        this.category = category.trim();
    }

    public void setPrice(double price) {
        validatePrice(price);
        this.price = price;
    }

    public void setQuantity(int quantity) {
        validateQuantity(quantity);
        this.quantity = quantity;
    }

    public double totalValue() {
        return price * quantity;
    }

    public boolean isLowStock(int threshold) {
        return quantity <= threshold;
    }

    public String toFileLine() {
        return String.join("|",
                productId,
                name,
                category,
                String.valueOf(price),
                String.valueOf(quantity));
    }

    public static Product fromFileLine(String line) {
        if (line == null || line.isBlank())
            throw new IllegalArgumentException("Cannot parse empty line.");
        String[] parts = line.split("\\|", -1);
        if (parts.length != 5)
            throw new IllegalArgumentException(
                    "Malformed product record (expected 5 fields): " + line);
        try {
            String id       = parts[0].trim();
            String name     = parts[1].trim();
            String category = parts[2].trim();
            double price    = Double.parseDouble(parts[3].trim());
            int    qty      = Integer.parseInt(parts[4].trim());
            return new Product(id, name, category, price, qty);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Invalid numeric field in product record: " + line, e);
        }
    }

    @Override
    public String toString() {
        return String.format("[%s] %-22s | %-14s | $%8.2f | Qty: %4d | Value: $%9.2f",
                productId, name, category, price, quantity, totalValue());
    }
}
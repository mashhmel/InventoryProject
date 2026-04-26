package inventory;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class FileManager {

    private static final String USERS_FILE      = "users.txt";
    private static final String PRODUCTS_PREFIX = "products_";
    private static final String HISTORY_PREFIX  = "history_";
    private static final String FILE_EXT        = ".txt";

    private final Path dataDir;

    public FileManager(String dataDirPath) throws IOException {
        this.dataDir = Paths.get(dataDirPath);
        try {
            Files.createDirectories(dataDir);
        } catch (IOException e) {
            throw new IOException("Cannot create data directory: " + dataDirPath, e);
        }
    }

    public Map<String, User> loadAllUsers() throws IOException {
        Map<String, User> users = new HashMap<>();
        Path file = dataDir.resolve(USERS_FILE);
        if (!Files.exists(file)) return users;

        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty()) continue;
                try {
                    User user = User.fromFileLine(line);
                    users.put(user.getUserId(), user);
                } catch (IllegalArgumentException e) {
                    System.err.printf("[FileManager] Skipping malformed user record at line %d: %s%n",
                            lineNum, e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new IOException("Failed to read users file: " + file, e);
        }
        return users;
    }

    public void saveAllUsers(Map<String, User> users) throws IOException {
        Path file = dataDir.resolve(USERS_FILE);
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            for (User u : users.values()) {
                writer.write(u.toFileLine());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new IOException("Failed to write users file: " + file, e);
        }
    }

    public List<Product> loadProducts(String userId) throws IOException {
        List<Product> products = new ArrayList<>();
        Path file = productsFile(userId);
        if (!Files.exists(file)) return products;

        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty()) continue;
                try {
                    products.add(Product.fromFileLine(line));
                } catch (IllegalArgumentException e) {
                    System.err.printf("[FileManager] Skipping malformed product at line %d for user '%s': %s%n",
                            lineNum, userId, e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new IOException("Failed to read products file for user: " + userId, e);
        }
        return products;
    }

    public void saveProducts(String userId, Iterable<Product> products) throws IOException {
        Path file = productsFile(userId);
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            for (Product p : products) {
                writer.write(p.toFileLine());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new IOException("Failed to write products file for user: " + userId, e);
        }
    }

    public List<String> loadHistory(String userId) throws IOException {
        List<String> history = new ArrayList<>();
        Path file = historyFile(userId);
        if (!Files.exists(file)) return history;

        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) history.add(line);
            }
        } catch (IOException e) {
            throw new IOException("Failed to read history file for user: " + userId, e);
        }
        return history;
    }

    public void appendHistory(String userId, String action) throws IOException {
        Path file = historyFile(userId);
        try (BufferedWriter writer = Files.newBufferedWriter(file,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            writer.write(action);
            writer.newLine();
        } catch (IOException e) {
            throw new IOException("Failed to append history for user: " + userId, e);
        }
    }

    public void deleteUserData(String userId) throws IOException {
        try {
            Files.deleteIfExists(productsFile(userId));
            Files.deleteIfExists(historyFile(userId));
        } catch (IOException e) {
            throw new IOException("Failed to delete data for user: " + userId, e);
        }
    }

    private Path productsFile(String userId) {
        return dataDir.resolve(PRODUCTS_PREFIX + userId + FILE_EXT);
    }

    private Path historyFile(String userId) {
        return dataDir.resolve(HISTORY_PREFIX + userId + FILE_EXT);
    }
}
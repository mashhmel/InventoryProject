package inventory;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class InventoryManager {

    private final Map<String, User>      userRegistry;
    private final Map<String, Inventory> inventoryRegistry;
    private final FileManager            fileManager;
    private       User                   currentUser;

    public InventoryManager(String dataDirectory) throws IOException {
        try {
            this.fileManager       = new FileManager(dataDirectory);
            this.userRegistry      = new HashMap<>();
            this.inventoryRegistry = new HashMap<>();
            this.currentUser       = null;
            loadUsersFromDisk();
        } catch (IOException e) {
            throw new IOException("InventoryManager failed to initialise: " + e.getMessage(), e);
        }
    }

    private void loadUsersFromDisk() throws IOException {
        Map<String, User> saved = fileManager.loadAllUsers();
        for (User user : saved.values()) {
            userRegistry.put(user.getUserId(), user);
            inventoryRegistry.put(user.getUserId(),
                    new Inventory(user.getUserId(), fileManager));
        }
        if (!userRegistry.isEmpty())
            System.out.println("[System] Loaded " + userRegistry.size() + " user(s) from disk.");
    }

    public User register(String userId, String username, String password) throws IOException {
        if (userId == null || userId.isBlank())
            throw new IllegalArgumentException("User ID cannot be empty.");
        if (userRegistry.containsKey(userId))
            throw new IllegalArgumentException("User ID already registered: " + userId);

        User      user      = new User(userId, username, password);
        Inventory inventory = new Inventory(userId, fileManager);

        userRegistry.put(userId, user);
        inventoryRegistry.put(userId, inventory);

        try {
            fileManager.saveAllUsers(userRegistry);
        } catch (IOException e) {
            userRegistry.remove(userId);
            inventoryRegistry.remove(userId);
            throw new IOException("Registration failed (could not save user): " + e.getMessage(), e);
        }

        System.out.println("[System] Registered: " + user);
        return user;
    }

    public void login(String userId, String password) {
        if (userId == null || password == null)
            throw new IllegalArgumentException("User ID and password are required.");

        User user = userRegistry.get(userId);
        if (user == null || !user.authenticate(password))
            throw new SecurityException("Invalid user ID or password.");

        currentUser = user;
        System.out.println("[System] Logged in as: " + currentUser.getUsername());
    }

    public void logout() {
        if (currentUser == null) return;
        System.out.println("[System] Logged out: " + currentUser.getUsername());
        currentUser = null;
    }

    public Inventory getCurrentInventory() {
        assertLoggedIn();
        return inventoryRegistry.get(currentUser.getUserId());
    }

    public boolean userExists(String userId) {
        return userRegistry.containsKey(userId);
    }

    public User    getCurrentUser()  { return currentUser; }
    public boolean isLoggedIn()      { return currentUser != null; }
    public int     registeredUsers() { return userRegistry.size(); }

    private void assertLoggedIn() {
        if (currentUser == null)
            throw new SecurityException(
                    "Access denied. You must be logged in to perform this action.");
    }
}
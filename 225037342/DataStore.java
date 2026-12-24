package personalexpensetracker.model;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

public class DataStore implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String FILE = System.getProperty("user.home")
            + File.separator + "personal_expense_tracker.dat";
    private static DataStore instance;

    private final Map<String, User> users = new LinkedHashMap<>();
    private final Map<String, List<Category>> categories = new HashMap<>();
    private final Map<String, List<Transaction>> transactions = new HashMap<>();
    private final Map<String, List<Budget>> budgets = new HashMap<>();

    private DataStore() {}
    public static synchronized DataStore getInstance() {
        if (instance == null) instance = load();
        return instance;
    }
    private static DataStore load() {
        File f = new File(FILE);
        if (!f.exists()) return new DataStore();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            Object obj = in.readObject();
            if (obj instanceof DataStore) return (DataStore) obj;
        } catch (Exception ex) {
            System.err.println("Could not load saved data: " + ex.getMessage());
        }
        return new DataStore();
    }
    private synchronized void save() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE))) {
            out.writeObject(this);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save data: " + ex.getMessage(), ex);
        }
    }
    private String key(String username) { return username.trim().toLowerCase(Locale.ROOT); }

    public synchronized boolean register(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.length() < 6)
            return false;
        String k = key(username);
        if (users.containsKey(k)) return false;
        users.put(k, new User(username.trim(), hash(password)));
        categories.put(k, new ArrayList<>());
        transactions.put(k, new ArrayList<>());
        budgets.put(k, new ArrayList<>());
        save();
        return true;
    }
    public synchronized boolean login(String username, String password) {
        if (username == null || password == null) return false;
        User user = users.get(key(username));
        return user != null && user.getPasswordHash().equals(hash(password));
    }
    public synchronized List<Category> getCategories(String username) {
        return new ArrayList<>(categories.getOrDefault(key(username), Collections.emptyList()));
    }
    public synchronized void addCategory(String username, String name) {
        String n = name == null ? "" : name.trim();
        if (n.isEmpty()) throw new IllegalArgumentException("Enter a category name.");
        List<Category> list = categories.get(key(username));
        for (Category c : list) if (c.getName().equalsIgnoreCase(n))
            throw new IllegalArgumentException("Category already exists.");
        list.add(new Category(n)); save();
    }
    public synchronized void deleteCategory(String username, String name) {
        String k = key(username);
        for (Transaction t : transactions.get(k))
            if (t.getCategory().equals(name))
                throw new IllegalArgumentException("Category is used by a transaction.");
        for (Budget b : budgets.get(k))
            if (b.getCategory().equals(name))
                throw new IllegalArgumentException("Category is used by a budget.");
        categories.get(k).removeIf(c -> c.getName().equals(name));
        save();
    }
    public synchronized List<Transaction> getTransactions(String username) {
        return new ArrayList<>(transactions.get(key(username)));
    }
    public synchronized void addTransaction(String username, Transaction t) {
        transactions.get(key(username)).add(t); save();
    }
    public synchronized void deleteTransaction(String username, int index) {
        List<Transaction> list = transactions.get(key(username));
        if (index >= 0 && index < list.size()) { list.remove(index); save(); }
    }
    public synchronized List<Budget> getBudgets(String username) {
        return new ArrayList<>(budgets.get(key(username)));
    }
    public synchronized void saveBudget(String username, Budget budget) {
        List<Budget> list = budgets.get(key(username));
        list.removeIf(b -> b.getCategory().equals(budget.getCategory())
                && b.getMonth().equals(budget.getMonth()));
        list.add(budget); save();
    }
    private String hash(String password) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256")
                    .digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder s = new StringBuilder();
            for (byte b : bytes) s.append(String.format("%02x", b & 255));
            return s.toString();
        } catch (Exception ex) { throw new IllegalStateException(ex); }
    }
}


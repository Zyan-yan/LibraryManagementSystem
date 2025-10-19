import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class LibrarySystem {
    private List<Book> books = new ArrayList<>();
    private List<User> users = new ArrayList<>();
    private List<Transaction> transactions = new ArrayList<>();
    private User loggedInUser;

    public LibrarySystem() {
        loadUsers();
        loadBooks();
        loadTransactions();
    }

    // ---------- FILE LOADING ----------
    private void loadUsers() {
        try (BufferedReader br = new BufferedReader(new FileReader("users.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                users.add(new User(data[0], data[1], data[2], data[3]));
            }
        } catch (IOException e) {
            System.out.println("Error loading users: " + e.getMessage());
        }
    }

    private void loadBooks() {
        try (BufferedReader br = new BufferedReader(new FileReader("books.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                books.add(new Book(data[0], data[1], data[2], Boolean.parseBoolean(data[3])));
            }
        } catch (IOException e) {
            System.out.println("Error loading books: " + e.getMessage());
        }
    }

    private void loadTransactions() {
        try (BufferedReader br = new BufferedReader(new FileReader("transactions.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                transactions.add(new Transaction(data[0], data[1], data[2], data[3], data[4].equals("null") ? null : data[4]));
            }
        } catch (IOException e) {
            System.out.println("Error loading transactions: " + e.getMessage());
        }
    }

    // ---------- LOGIN ----------
    public void login() {
        Scanner sc = new Scanner(System.in);
        int attempts = 3;
        while (attempts > 0) {
            System.out.print("Username: ");
            String name = sc.nextLine();
            System.out.print("Password: ");
            String pass = sc.nextLine();

            for (User u : users) {
                if (u.getName().equalsIgnoreCase(name) && u.getPassword().equals(pass)) {
                    loggedInUser = u;
                    System.out.println("\nLogin successful! Welcome, " + u.getName() + "\n");
                    displayMenu();
                    return;
                }
            }
            attempts--;
            System.out.println("Invalid username or password. Attempts left: " + attempts);
        }
        System.out.println("Too many failed attempts. Exiting...");
    }

    // ---------- MENU ----------
    public void displayMenu() {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n----- Library Menu -----");
            System.out.println("1. View All Books");
            System.out.println("2. Borrow Book");
            System.out.println("3. Return Book");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> displayAllBooks();
                case 2 -> borrowBook();
                case 3 -> returnBook();
                case 4 -> {
                    saveData();
                    System.out.println("Exiting... Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice");
            }
        }
    }

    // ---------- OPERATIONS ----------
    private void displayAllBooks() {
        for (Book b : books) {
            b.displayBookDetails();
        }
    }

    private void borrowBook() {
        if (loggedInUser.getBorrowedBooks().size() >= 3) {
            System.out.println("❌ You cannot borrow more than 3 books.");
            return;
        }
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Book ID: ");
        String bookId = sc.nextLine();

        for (Book b : books) {
            if (b.getBookId().equalsIgnoreCase(bookId) && b.isAvailable()) {
                b.setAvailable(false);
                String tId = "T" + String.format("%03d", transactions.size() + 1);
                Transaction t = new Transaction(tId, loggedInUser.getId(), bookId, LocalDate.now().toString(), null);
                transactions.add(t);
                loggedInUser.getBorrowedBooks().add(bookId);
                System.out.println("✅ Book borrowed successfully!");
                return;
            }
        }
        System.out.println("❌ Book not available or invalid ID.");
    }

    private void returnBook() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Book ID: ");
        String bookId = sc.nextLine();

        for (Transaction t : transactions) {
            if (t.getUserId().equals(loggedInUser.getId()) && t.getBookId().equals(bookId) && t.getDateReturned() == null) {
                for (Book b : books) {
                    if (b.getBookId().equals(bookId)) {
                        b.setAvailable(true);
                        t.setDateReturned(LocalDate.now().toString());
                        loggedInUser.getBorrowedBooks().remove(bookId);
                        System.out.println("✅ Book returned successfully!");
                        return;
                    }
                }
            }
        }
        System.out.println("❌ No record found for this book.");
    }

    // ---------- SAVE DATA ----------
    private void saveData() {
        try (PrintWriter pw = new PrintWriter(new FileWriter("books.txt"))) {
            for (Book b : books) {
                pw.println(b.getBookId() + "," + b.getTitle() + "," + b.getAuthor() + "," + b.isAvailable());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter("transactions.txt"))) {
            for (Transaction t : transactions) {
                pw.println(t.getTransactionId() + "," + t.getUserId() + "," + t.getBookId() + "," +
                        t.getDateBorrowed() + "," + (t.getDateReturned() == null ? "null" : t.getDateReturned()));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

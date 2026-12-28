import java.util.ArrayList;
import java.util.Scanner;

// Book class
class Book {
    private int bookId;
    private String title;
    private String author;
    private int totalQuantity;
    private int availableQuantity;

    public Book(int bookId, String title, String author,
                int quantity) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.totalQuantity = quantity;
        this.availableQuantity = quantity;
    }

    public int getBookId() {
        return bookId;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public void issueBook() {
        if (availableQuantity > 0) {
            availableQuantity--;
        }
    }

    public void returnBook() {
        if (availableQuantity < totalQuantity) {
            availableQuantity++;
        }
    }

    public void displayBook() {
        System.out.printf("%-8d %-25s %-20s %-8d %-8d%n",
                bookId, title, author,
                totalQuantity, availableQuantity);
    }
}

// Parent class
class User {
    private String name;
    private String mobile;

    private ArrayList<Book> wallet = new ArrayList<>();

    public User(String name, String mobile) {
        this.name = name;
        this.mobile = mobile;
    }

    public String getName() {
        return name;
    }

    public String getMobile() {
        return mobile;
    }

    public ArrayList<Book> getWallet() {
        return wallet;
    }

    public void displayRole() {
        System.out.println("User");
    }
}

// Inheritance
class Student extends User {
    public Student(String name, String mobile) {
        super(name, mobile);
    }

    @Override
    public void displayRole() {
        System.out.println("Student");
    }
}

class Teacher extends User {
    public Teacher(String name, String mobile) {
        super(name, mobile);
    }

    @Override
    public void displayRole() {
        System.out.println("Teacher");
    }
}

// Main class
public class LibraryManagementSystem {

    static Scanner sc = new Scanner(System.in);

    static ArrayList<User> users = new ArrayList<>();

    static ArrayList<Book> catalogue = new ArrayList<>();

    static User currentUser = null;

    // Initial book stock
    static {
        catalogue.add(new Book(1, "Java Programming",
                "James Gosling", 5));

        catalogue.add(new Book(2, "Python Basics",
                "Mark Lutz", 3));

        catalogue.add(new Book(3, "Clean Code",
                "Robert Martin", 2));

        catalogue.add(new Book(4, "Database Management",
                "Korth", 4));

        catalogue.add(new Book(5, "Data Structures",
                "Seymour Lipschutz", 6));

        catalogue.add(new Book(6, "Operating System",
                "Galvin", 3));

        catalogue.add(new Book(7, "Computer Networks",
                "Andrew Tanenbaum", 4));

        catalogue.add(new Book(8, "Artificial Intelligence",
                "Stuart Russell", 2));
    }

    // Registration
    public static void registerUser() {

        System.out.println("\n===== REGISTRATION =====");

        System.out.print("Enter name: ");
        String name = sc.nextLine();

        System.out.print("Enter mobile number: ");
        String mobile = sc.nextLine();

        // Check duplicate mobile
        for (User u : users) {
            if (u.getMobile().equals(mobile)) {
                System.out.println("Mobile already registered!");
                return;
            }
        }

        System.out.println("1. Student");
        System.out.println("2. Teacher");

        System.out.print("Select role: ");
        int role = Integer.parseInt(sc.nextLine());

        User user;

        if (role == 1) {
            user = new Student(name, mobile);
        } else if (role == 2) {
            user = new Teacher(name, mobile);
        } else {
            System.out.println("Invalid role!");
            return;
        }

        users.add(user);

        System.out.println("Registration successful!");
        System.out.println("Welcome, " + user.getName());

        currentUser = user;
        userMenu();
    }

    // Login using mobile number
    public static void loginUser() {

        System.out.println("\n===== LOGIN =====");

        System.out.print("Enter mobile number: ");
        String mobile = sc.nextLine();

        for (User u : users) {
            if (u.getMobile().equals(mobile)) {

                currentUser = u;

                System.out.println("Login successful!");
                System.out.println("Welcome, "
                        + currentUser.getName());

                userMenu();
                return;
            }
        }

        System.out.println("User not registered!");
    }

    // View catalogue
    public static void viewAvailableBooks() {

        System.out.println("\n===== BOOK CATALOGUE =====");

        System.out.printf("%-8s %-25s %-20s %-8s %-8s%n",
                "ID", "Book Name", "Author",
                "Total", "Available");

        for (Book book : catalogue) {
            book.displayBook();
        }
    }

    // Add book
    public static void addBook() {

        viewAvailableBooks();

        System.out.print("\nEnter Book ID: ");
        int id = Integer.parseInt(sc.nextLine());

        Book selectedBook = null;

        for (Book book : catalogue) {
            if (book.getBookId() == id) {
                selectedBook = book;
                break;
            }
        }

        if (selectedBook == null) {
            System.out.println("Invalid Book ID!");
            return;
        }

        // Check stock
        if (selectedBook.getAvailableQuantity() == 0) {
            System.out.println("Sorry! Book is out of stock.");
            return;
        }

        // Check duplicate in wallet
        for (Book book : currentUser.getWallet()) {
            if (book.getBookId() == id) {
                System.out.println("You already have this book!");
                return;
            }
        }

        // Decrease shared stock
        selectedBook.issueBook();

        // Add to user's wallet
        currentUser.getWallet().add(selectedBook);

        System.out.println("Book added successfully!");
        System.out.println("Available copies: "
                + selectedBook.getAvailableQuantity());
    }

    // View user's wallet
    public static void viewMyBooks() {

        System.out.println("\n===== MY BOOK WALLET =====");

        ArrayList<Book> wallet = currentUser.getWallet();

        if (wallet.isEmpty()) {
            System.out.println("Your wallet is empty!");
            return;
        }

        for (Book book : wallet) {
            book.displayBook();
        }
    }

    // Delete / return book
    public static void deleteBook() {

        System.out.print("Enter Book ID to delete: ");
        int id = Integer.parseInt(sc.nextLine());

        ArrayList<Book> wallet = currentUser.getWallet();

        for (int i = 0; i < wallet.size(); i++) {

            Book book = wallet.get(i);

            if (book.getBookId() == id) {

                // Remove from user's wallet
                wallet.remove(i);

                // Restore shared stock
                book.returnBook();

                System.out.println("Book returned successfully!");
                System.out.println("Available copies: "
                        + book.getAvailableQuantity());

                return;
            }
        }

        System.out.println("Book not found in your wallet!");
    }

    // Search book
    public static void searchBook() {

        System.out.print("Enter book name or author: ");
        String search = sc.nextLine().toLowerCase();

        boolean found = false;

        System.out.println("\n===== SEARCH RESULTS =====");

        for (Book book : catalogue) {

            if (book.getTitle().toLowerCase().contains(search)
                    || book.getAuthor().toLowerCase().contains(search)) {

                book.displayBook();
                found = true;
            }
        }

        if (!found) {
            System.out.println("Book not found!");
        }
    }

    // User menu
    public static void userMenu() {

        int choice;

        do {
            System.out.println("\n===== MY LIBRARY =====");
            System.out.println("1. View Available Books");
            System.out.println("2. Add Book");
            System.out.println("3. View My Books");
            System.out.println("4. Delete / Return Book");
            System.out.println("5. Search Book");
            System.out.println("6. Logout");

            System.out.print("Enter choice: ");
            choice = Integer.parseInt(sc.nextLine());

            switch (choice) {

                case 1:
                    viewAvailableBooks();
                    break;

                case 2:
                    addBook();
                    break;

                case 3:
                    viewMyBooks();
                    break;

                case 4:
                    deleteBook();
                    break;

                case 5:
                    searchBook();
                    break;

                case 6:
                    currentUser = null;
                    System.out.println("Logged out!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 6);
    }

    // Main menu
    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n===== LIBRARY MANAGEMENT =====");
            System.out.println("1. Registration");
            System.out.println("2. Login");
            System.out.println("3. Exit");

            System.out.print("Enter choice: ");
            choice = Integer.parseInt(sc.nextLine());

            switch (choice) {

                case 1:
                    registerUser();
                    break;

                case 2:
                    loginUser();
                    break;

                case 3:
                    System.out.println("Thank you!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 3);

        sc.close();
    }
}
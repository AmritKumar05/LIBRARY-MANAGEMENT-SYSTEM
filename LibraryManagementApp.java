
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

class DatabaseConnection {

    private static DatabaseConnection instance;
    private Connection connection;

    private static final String URL = "jdbc:mysql://localhost:3306/library_db";
    private static final String USER = "root";
    private static final String PASSWORD = "password";

    private DatabaseConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Database connected successfully!");
        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
        }
    }

    public static DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }
}

class Book {

    private int id;
    private final String isbn;
    private final String title;
    private final String author;
    private final String genre;
    private final int year;
    private final int quantity;
    private int available;

    public Book(String isbn, String title, String author, String genre, int year, int quantity) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.year = year;
        this.quantity = quantity;
        this.available = quantity;
    }

    public int getId() {
        return id;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getGenre() {
        return genre;
    }

    public int getYear() {
        return year;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getAvailable() {
        return available;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setAvailable(int available) {
        this.available = available;
    }
}

class BookDAO {

    private final Connection connection;

    public BookDAO() {
        connection = DatabaseConnection.getInstance().getConnection();
    }

    public boolean addBook(Book book) {
        if (connection == null) {
            return false;
        }

        String sql = "INSERT INTO books (isbn, title, author, genre, year, quantity, available) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, book.getIsbn());
            stmt.setString(2, book.getTitle());
            stmt.setString(3, book.getAuthor());
            stmt.setString(4, book.getGenre());
            stmt.setInt(5, book.getYear());
            stmt.setInt(6, book.getQuantity());
            stmt.setInt(7, book.getAvailable());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error adding book: " + e.getMessage());
            return false;
        }
    }

    public List<Book> searchBooks(String keyword) {
        List<Book> books = new ArrayList<>();

        if (connection == null) {
            return books;
        }

        String sql = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ? OR isbn LIKE ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            String searchTerm = "%" + keyword + "%";

            stmt.setString(1, searchTerm);
            stmt.setString(2, searchTerm);
            stmt.setString(3, searchTerm);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Book book = new Book(
                            rs.getString("isbn"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getString("genre"),
                            rs.getInt("year"),
                            rs.getInt("quantity")
                    );

                    book.setId(rs.getInt("id"));
                    book.setAvailable(rs.getInt("available"));
                    books.add(book);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error searching books: " + e.getMessage());
        }

        return books;
    }
}

class MemberDAO {

    public MemberDAO() {
        System.out.println("MemberDAO initialized");
    }
}

public class LibraryManagementApp extends JFrame {

    private final JTabbedPane tabbedPane;
    private final BookDAO bookDAO;
    private final MemberDAO memberDAO;

    public LibraryManagementApp() {
        setTitle("Library Management System");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        bookDAO = new BookDAO();
        memberDAO = new MemberDAO();

        tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Dashboard", createDashboardPanel());
        tabbedPane.addTab("Books", createBooksPanel());
        tabbedPane.addTab("Members", createSimplePanel("Members Panel"));
        tabbedPane.addTab("Transactions", createSimplePanel("Transactions Panel"));
        tabbedPane.addTab("Reports", createSimplePanel("Reports Panel"));

        add(tabbedPane);
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel titleLabel = new JLabel("Library Dashboard", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        statsPanel.add(createStatCard("Total Books", "1,245", Color.BLUE));
        statsPanel.add(createStatCard("Available Books", "856", Color.GREEN));
        statsPanel.add(createStatCard("Total Members", "156", Color.ORANGE));
        statsPanel.add(createStatCard("Active Borrowings", "89", Color.RED));
        statsPanel.add(createStatCard("Overdue Books", "12", Color.MAGENTA));
        statsPanel.add(createStatCard("Today's Returns", "8", Color.CYAN));

        panel.add(statsPanel, BorderLayout.CENTER);

        JPanel actionsPanel = new JPanel(new FlowLayout());
        actionsPanel.add(new JButton("Quick Add Book"));
        actionsPanel.add(new JButton("Quick Search"));
        actionsPanel.add(new JButton("View Overdue"));

        panel.add(actionsPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(color, 2));
        card.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 24));
        valueLabel.setForeground(color);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel topPanel = new JPanel(new BorderLayout());

        JToolBar toolBar = new JToolBar();
        toolBar.add(new JButton("Add Book"));
        toolBar.add(new JButton("Edit Book"));
        toolBar.add(new JButton("Delete Book"));
        toolBar.addSeparator();
        toolBar.add(new JButton("Refresh"));

        topPanel.add(toolBar, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new FlowLayout());
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(new JTextField(20));
        searchPanel.add(new JComboBox<>(new String[]{"Title", "Author", "ISBN", "Genre"}));
        searchPanel.add(new JButton("Search"));

        topPanel.add(searchPanel, BorderLayout.SOUTH);
        panel.add(topPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "ISBN", "Title", "Author", "Genre", "Year", "Quantity", "Available"};
        Object[][] data = {};

        JTable booksTable = new JTable(data, columns);
        JScrollPane scrollPane = new JScrollPane(booksTable);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSimplePanel(String text) {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 22));

        panel.add(label, BorderLayout.CENTER);

        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LibraryManagementApp app = new LibraryManagementApp();
            app.setVisible(true);
        });
    }
}

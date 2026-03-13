package bookhub.module;

import bookhub.db.DBConnection;

import java.sql.*;
import java.util.Scanner;

public class SellerModule {

    private final Scanner sc;

    public SellerModule(Scanner sc) {
        this.sc = sc;
    }

    // ─── Seller menu ─────────────────────────────────────────────────────────
    public void menu() {
        while (true) {
            System.out.println("\n========== Seller Panel ==========");
            System.out.println("  1. Add New Book");
            System.out.println("  2. View My Books");
            System.out.println("  3. Back to Main Menu");
            System.out.print("  Choose: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> addBook();
                case "2" -> viewAllBooks();
                case "3" -> { return; }
                default  -> System.out.println("  ✖ Invalid option.");
            }
        }
    }

    // ─── Add book ────────────────────────────────────────────────────────────
    private void addBook() {
        System.out.println("\n--- Add New Book ---");

        System.out.print("Title  : ");
        String title = sc.nextLine().trim();

        System.out.print("Author : ");
        String author = sc.nextLine().trim();

        double price = 0;
        while (true) {
            System.out.print("Price  : ₹");
            try { price = Double.parseDouble(sc.nextLine().trim()); break; }
            catch (NumberFormatException e) { System.out.println("  ✖ Enter a valid number."); }
        }

        int stock = 0;
        while (true) {
            System.out.print("Stock  : ");
            try { stock = Integer.parseInt(sc.nextLine().trim()); break; }
            catch (NumberFormatException e) { System.out.println("  ✖ Enter a valid integer."); }
        }

        String sql = "INSERT INTO books (title, author, price, stock) VALUES (?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, title);
            ps.setString(2, author);
            ps.setDouble(3, price);
            ps.setInt(4, stock);
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next())
                System.out.println("  ✔ Book added successfully! Book ID: " + keys.getInt(1));

        } catch (SQLException e) {
            System.out.println("  ✖ Database error: " + e.getMessage());
        }
    }

    // ─── View all books ──────────────────────────────────────────────────────
    private void viewAllBooks() {
        System.out.println("\n--- All Books in System ---");
        String sql = "SELECT * FROM books";
        try (Connection con = DBConnection.getConnection();
             Statement st  = con.createStatement();
             ResultSet rs  = st.executeQuery(sql)) {

            System.out.printf("%-8s %-35s %-20s %8s %6s  %s%n",
                    "ID", "Title", "Author", "Price", "Stock", "Status");
            System.out.println("-".repeat(92));

            boolean any = false;
            while (rs.next()) {
                any = true;
                int    stock  = rs.getInt("stock");
                String status = stock > 0 ? "Available" : "Not Available";
                System.out.printf("%-8d %-35s %-20s %8.2f %6d  %s%n",
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getDouble("price"),
                        stock, status);
            }
            if (!any) System.out.println("  No books added yet.");

        } catch (SQLException e) {
            System.out.println("  ✖ Database error: " + e.getMessage());
        }
    }
}
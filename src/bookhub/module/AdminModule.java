package bookhub.module;

import bookhub.db.DBConnection;

import java.sql.*;
import java.util.Scanner;

public class AdminModule {

    private static final String ADMIN_PASSWORD = "admin123"; // change as needed
    private final Scanner sc;

    public AdminModule(Scanner sc) {
        this.sc = sc;
    }

    //  Admin login + menu 
    public void menu() {
        System.out.println("\n Admin Login ");
        System.out.print("Enter Admin Password: ");
        String pwd = sc.nextLine().trim();

        if (!pwd.equals(ADMIN_PASSWORD)) {
            System.out.println("   Incorrect password.");
            return;
        }

        while (true) {
            System.out.println("\n Admin Panel ");
            System.out.println("  1. View All Books");
            System.out.println("  2. View Available Books");
            System.out.println("  3. View Unavailable Books");
            System.out.println("  4. Back to Main Menu");
            System.out.print("  Choose: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> viewBooks("SELECT * FROM books", "All Books");
                case "2" -> viewBooks("SELECT * FROM books WHERE stock > 0", "Available Books");
                case "3" -> viewBooks("SELECT * FROM books WHERE stock = 0", "Currently Unavailable Books");
                case "4" -> { return; }
                default  -> System.out.println("  ✖ Invalid option.");
            }
        }
    }

    //  Shared book printer 
    private void viewBooks(String sql, String heading) {
        System.out.println("\n--- " + heading + " ---");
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
            if (!any) System.out.println("  No records found.");

        } catch (SQLException e) {
            System.out.println("   Database error: " + e.getMessage());
        }
    }
}
package bookhub.module;

import bookhub.db.DBConnection;
import bookhub.model.Customer;
import java.io.Console;

import java.sql.*;
import java.util.Scanner;

public class Customermodule {

    private final Scanner sc;

    public Customermodule(Scanner sc) {
        this.sc = sc;
    }

    //  Register 
    public void register() {
        System.out.println("\n Customer Registration ");

        System.out.print("Enter Name    : ");
        String name = sc.nextLine().trim();

        System.out.print("Enter Mobile  : ");
        String mobile = sc.nextLine().trim();

        System.out.print("Enter Address : ");
        String address = sc.nextLine().trim();

        String email;
        while (true) {
            System.out.print("Enter Email (must end with @gmail.com) : ");
            email = sc.nextLine().trim();
            if (email.endsWith("@gmail.com")) break;
            System.out.println("  Invalid email. Please use a @gmail.com address.");
        }

        String password = readPassword("Enter Password : ");

        Customer customer = new Customer(name, mobile, address, email, password);

        String sql = "INSERT INTO customers (name, mobile, address, email, password) VALUES (?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, customer.getName());
            ps.setString(2, customer.getMobile());
            ps.setString(3, customer.getAddress());
            ps.setString(4, customer.getEmail());
            ps.setString(5, customer.getPassword());
            ps.executeUpdate();

            System.out.println("  Registration successful! You can now log in.");

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("   Email already registered. Please log in.");
        } catch (SQLException e) {
            System.out.println("   Database error: " + e.getMessage());
        }
    }

    //  Login 
    public Customer login() {
        System.out.println("\n Customer Login ");

        System.out.print("Enter Email    : ");
        String email = sc.nextLine().trim();

        String password = readPassword("Enter Password : ");

        String sql = "SELECT * FROM customers WHERE email = ? AND password = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Customer c = new Customer();
                c.setId(rs.getInt("id"));
                c.setName(rs.getString("name"));
                c.setMobile(rs.getString("mobile"));
                c.setAddress(rs.getString("address"));
                c.setEmail(rs.getString("email"));
                System.out.println("   Welcome back, " + c.getName() + "!");
                return c;
            } else {
                System.out.println("   Invalid email or password.");
                return null;
            }

        } catch (SQLException e) {
            System.out.println("   Database error: " + e.getMessage());
            return null;
        }
    }

    //  View available books 
    public void viewBooks() {
        System.out.println("\n Available Books ");
        printBooks("SELECT * FROM books WHERE stock > 0");
    }

    //  Place order 
    public void placeOrder(Customer customer) {
        viewBooks();

        System.out.print("\nEnter Book ID  : ");
        int bookId;
        try { bookId = Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { System.out.println("   Invalid Book ID."); return; }

        System.out.print("Enter Quantity : ");
        int qty;
        try { qty = Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { System.out.println("   Invalid quantity."); return; }

        if (qty <= 0) { System.out.println("   Quantity must be at least 1."); return; }

        String fetchSql = "SELECT * FROM books WHERE book_id = ? AND stock > 0";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(fetchSql)) {

            ps.setInt(1, bookId);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                System.out.println("   Book not found or currently not available.");
                return;
            }

            int    stock      = rs.getInt("stock");
            double price      = rs.getDouble("price");
            String title      = rs.getString("title");

            if (qty > stock) {
                System.out.println("   Insufficient stock. Available: " + stock);
                return;
            }

            double total = price * qty;

            // Insert order
            String orderSql = "INSERT INTO orders (customer_email, book_id, quantity, total_price) VALUES (?,?,?,?)";
            try (PreparedStatement ops = con.prepareStatement(orderSql)) {
                ops.setString(1, customer.getEmail());
                ops.setInt(2, bookId);
                ops.setInt(3, qty);
                ops.setDouble(4, total);
                ops.executeUpdate();
            }

            // Reduce stock
            String updateSql = "UPDATE books SET stock = stock - ? WHERE book_id = ?";
            try (PreparedStatement ups = con.prepareStatement(updateSql)) {
                ups.setInt(1, qty);
                ups.setInt(2, bookId);
                ups.executeUpdate();
            }

            System.out.printf("   Order placed! Book: \"%s\" | Qty: %d | Total Amount: %.2f%n",
                    title, qty, total);

        } catch (SQLException e) {
            System.out.println("   Database error: " + e.getMessage());
        }
    }

    //  Helpers 
    private String readPassword(String prompt) {
        Console console = System.console();
        if (console != null) {
            char[] pwd = console.readPassword(prompt);
            return new String(pwd);
        } else {
            // IDE fallback (password visible)
            System.out.print(prompt + "(visible – run from terminal for hidden input) ");
            return sc.nextLine().trim();
        }
    }

    private void printBooks(String sql) {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.printf("%-8s %-35s %-20s %8s %6s%n",
                    "Book ID", "Title", "Author", "Price", "Stock");
            System.out.println("-".repeat(82));

            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.printf("%-8d %-35s %-20s %8.2f %6d%n",
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getDouble("price"),
                        rs.getInt("stock"));
            }
            if (!any) System.out.println("  No books available.");

        } catch (SQLException e) {
            System.out.println("  ✖ Database error: " + e.getMessage());
        }
    }
}
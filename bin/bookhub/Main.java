/* Compiler : 
javac -cp "lib/mysql-connector-j-8.4.0.jar" -d bin src\bookhub\Main.java src\bookhub\db\DBConnection.java src\bookhub\model\Book.java src\bookhub\model\Customer.java src\bookhub\model\Order.java src\bookhub\module\AdminModule.java src\bookhub\module\Customermodule.java src\bookhub\module\SellerModule.java

Run : java -cp "bin;lib/mysql-connector-j-8.4.0.jar" bookhub.Main
*/


package bookhub;

import bookhub.model.Customer;
import bookhub.module.AdminModule;
import bookhub.module.Customermodule;
import bookhub.module.SellerModule;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        Customermodule customerModule = new Customermodule(sc);
        SellerModule   sellerModule   = new SellerModule(sc);
        AdminModule    adminModule    = new AdminModule(sc);

        System.out.println("╔══════════════════════════════════╗");
        System.out.println("║        Welcome to BookHub        ║");
        System.out.println("╚══════════════════════════════════╝");

        while (true) {
            System.out.println("\n========== Main Menu ==========");
            System.out.println("  1. Customer");
            System.out.println("  2. Seller");
            System.out.println("  3. Admin");
            System.out.println("  4. Exit");
            System.out.print("  Choose: ");

            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> customerMenu(sc, customerModule);
                case "2" -> sellerModule.menu();
                case "3" -> adminModule.menu();
                case "4" -> {
                    System.out.println("\n  Goodbye! Thanks for using BookHub. 📚");
                    sc.close();
                    return;
                }
                default -> System.out.println("  ✖ Invalid option. Try again.");
            }
        }
    }

    // ─── Customer sub-menu ────────────────────────────────────────────────────
    /**
     * @param sc
     * @param cm
     */
    private static void customerMenu(Scanner sc, Customermodule cm) {
        while (true) {
            System.out.println("\n========== Customer Menu ==========");
            System.out.println("  1. Register");
            System.out.println("  2. Login");
            System.out.println("  3. Back");
            System.out.print("  Choose: ");

            String ch = sc.nextLine().trim();
            switch (ch) {
                case "1" -> cm.register();
                case "2" -> {
                    Customer c = cm.login();
                    if (c != null) loggedInMenu(sc, cm, c);
                }
                case "3" -> { return; }
                default  -> System.out.println("  ✖ Invalid option.");
            }
        }
    }

    // ─── Menu after successful login ─────────────────────────────────────────
    private static void loggedInMenu(Scanner sc, Customermodule cm, Customer customer) {
        while (true) {
            System.out.println("\n========== Hello, " + customer.getName() + " ==========");
            System.out.println("  1. View Available Books");
            System.out.println("  2. Place an Order");
            System.out.println("  3. Logout");
            System.out.print("  Choose: ");

            String ch = sc.nextLine().trim();
            switch (ch) {
                case "1" -> cm.viewBooks();
                case "2" -> cm.placeOrder(customer);
                case "3" -> { System.out.println("  ✔ Logged out."); return; }
                default  -> System.out.println("  ✖ Invalid option.");
            }
        }
    }
}

package bookhub.model;

public class Order {
    private int    orderId;
    private String customerEmail;
    private int    bookId;
    private int    quantity;
    private double totalPrice;

    public Order() {}

    public Order(String customerEmail, int bookId, int quantity, double totalPrice) {
        this.customerEmail = customerEmail;
        this.bookId        = bookId;
        this.quantity      = quantity;
        this.totalPrice    = totalPrice;
    }

    // Getters & Setters
    public int    getOrderId()              { return orderId; }
    public void   setOrderId(int id)        { this.orderId = id; }

    public String getCustomerEmail()           { return customerEmail; }
    public void   setCustomerEmail(String e)   { this.customerEmail = e; }

    public int  getBookId()          { return bookId; }
    public void setBookId(int id)    { this.bookId = id; }

    public int  getQuantity()        { return quantity; }
    public void setQuantity(int q)   { this.quantity = q; }

    public double getTotalPrice()         { return totalPrice; }
    public void   setTotalPrice(double p) { this.totalPrice = p; }
}
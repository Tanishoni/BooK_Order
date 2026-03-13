package bookhub.model;

public class Book {
    private int    bookId;
    private String title;
    private String author;
    private double price;
    private int    stock;

    public Book() {}

    public Book(String title, String author, double price, int stock) {
        this.title  = title;
        this.author = author;
        this.price  = price;
        this.stock  = stock;
    }

    // Getters & Setters
    public int    getBookId()          { return bookId; }
    public void   setBookId(int id)    { this.bookId = id; }

    public String getTitle()           { return title; }
    public void   setTitle(String t)   { this.title = t; }

    public String getAuthor()           { return author; }
    public void   setAuthor(String a)   { this.author = a; }

    public double getPrice()            { return price; }
    public void   setPrice(double p)    { this.price = p; }

    public int  getStock()          { return stock; }
    public void setStock(int s)     { this.stock = s; }
}
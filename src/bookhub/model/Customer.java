package bookhub.model;

public class Customer {
    private int    id;
    private String name;
    private String mobile;
    private String address;
    private String email;
    private String password;

    public Customer() {}

    public Customer(String name, String mobile, String address,
                    String email, String password) {
        this.name     = name;
        this.mobile   = mobile;
        this.address  = address;
        this.email    = email;
        this.password = password;
    }

    // Getters & Setters
    public int    getId()       { return id; }
    public void   setId(int id) { this.id = id; }

    public String getName()           { return name; }
    public void   setName(String n)   { this.name = n; }

    public String getMobile()           { return mobile; }
    public void   setMobile(String m)   { this.mobile = m; }

    public String getAddress()           { return address; }
    public void   setAddress(String a)   { this.address = a; }

    public String getEmail()           { return email; }
    public void   setEmail(String e)   { this.email = e; }

    public String getPassword()           { return password; }
    public void   setPassword(String p)   { this.password = p; }
}
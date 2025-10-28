package com.dadm.softwaredirectoryapp.model;

public class Company {
    private int id;
    private String name;
    private String url;
    private String phone;
    private String email;
    private String products;
    private String classification; // "Consultoría", "Desarrollo", "Fábrica"

    public Company(int id, String name, String url, String phone, String email, String products, String classification) {
        this.id = id;
        this.name = name;
        this.url = url;
        this.phone = phone;
        this.email = email;
        this.products = products;
        this.classification = classification;
    }

    public Company(String name, String url, String phone, String email, String products, String classification) {
        this(-1, name, url, phone, email, products, classification);
    }

    // Getters y setters (solo getters aquí, añade setters si lo prefieres)
    public int getId() { return id; }
    public String getName() { return name; }
    public String getUrl() { return url; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getProducts() { return products; }
    public String getClassification() { return classification; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setUrl(String url) { this.url = url; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
    public void setProducts(String products) { this.products = products; }
    public void setClassification(String classification) { this.classification = classification; }
}

package com.example.prettypath.models;

/**
 * Model class representing a beauty product in the store.
 * Stores information about price, sales, and image location.
 */
public class Product {

    private long id;
    private String name;
    private String category;
    private double price;
    private double salePrice;
    private int salePercentage;
    private int imageResId; // For bundled resources (R.drawable.xxx)
    private String imageUri; // For user-attached images from gallery

    public Product() {
        this(0L, "", "all", 0.0, 0.0, 0, 0, null);
    }

    public Product(long id, String name, String category, double price, double salePrice, int salePercentage, int imageResId) {
        this(id, name, category, price, salePrice, salePercentage, imageResId, null);
    }

    public Product(long id, String name, String category, double price, double salePrice, int salePercentage, int imageResId, String imageUri) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.salePrice = salePrice;
        this.salePercentage = salePercentage;
        this.imageResId = imageResId;
        this.imageUri = imageUri;
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getSalePrice() { return salePrice; }
    public void setSalePrice(double salePrice) { this.salePrice = salePrice; }

    public int getSalePercentage() { return salePercentage; }
    public void setSalePercentage(int salePercentage) { this.salePercentage = salePercentage; }

    public int getImageResId() { return imageResId; }
    public void setImageResId(int imageResId) { this.imageResId = imageResId; }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }

    /**
     * Checks if the product is currently on sale.
     */
    public boolean isOnSale() {
        return salePercentage > 0 && salePrice > 0;
    }
}

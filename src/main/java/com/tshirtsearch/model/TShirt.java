package com.tshirtsearch.model;

public class TShirt {
    private final String name;
    private final String color;
    private final String gender;
    private final String size;
    private final double price;
    private final double rating;
    private final boolean available;
    private final String brand;

    public TShirt(String name, String color, String gender, String size, double price, double rating, boolean available, String brand) {
        this.name = name;
        this.color = color;
        this.gender = gender;
        this.size = size;
        this.price = price;
        this.rating = rating;
        this.available = available;
        this.brand = brand;
    }

    public String getName() { return name; }
    public String getColor() { return color; }
    public String getGender() { return gender; }
    public String getSize() { return size; }
    public double getPrice() { return price; }
    public double getRating() { return rating; }
    public boolean isAvailable() { return available; }
    public String getBrand() { return brand; }

    @Override
    public String toString() {
        return String.format("%s | %s | %s | %s | %.2f | %.1f | %s", brand, name, color, size, price, rating, available?"Available":"Not Available");
    }
}
package com.saveur.foodorder.model;

import jakarta.persistence.*;

@Entity
@Table(name = "menu_items")
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(length = 500)
    private String description;

    private Double price;
    private String category;        // main, app, bev, des
    private String categoryLabel;   // Main Course, Appetizer, etc.
    private String categoryClass;   // CSS class suffix
    private String emoji;
    private boolean veg;
    private int prepTime;
    private double rating;
    private int reviews;
    private boolean available = true;

    // ── Getters & Setters ──

    public Long getId()                            { return id; }
    public void setId(Long id)                     { this.id = id; }
    public String getName()                        { return name; }
    public void setName(String name)               { this.name = name; }
    public String getDescription()                 { return description; }
    public void setDescription(String d)           { this.description = d; }
    public Double getPrice()                       { return price; }
    public void setPrice(Double price)             { this.price = price; }
    public String getCategory()                    { return category; }
    public void setCategory(String category)       { this.category = category; }
    public String getCategoryLabel()               { return categoryLabel; }
    public void setCategoryLabel(String l)         { this.categoryLabel = l; }
    public String getCategoryClass()               { return categoryClass; }
    public void setCategoryClass(String c)         { this.categoryClass = c; }
    public String getEmoji()                       { return emoji; }
    public void setEmoji(String emoji)             { this.emoji = emoji; }
    public boolean isVeg()                         { return veg; }
    public void setVeg(boolean veg)                { this.veg = veg; }
    public int getPrepTime()                       { return prepTime; }
    public void setPrepTime(int prepTime)          { this.prepTime = prepTime; }
    public double getRating()                      { return rating; }
    public void setRating(double rating)           { this.rating = rating; }
    public int getReviews()                        { return reviews; }
    public void setReviews(int reviews)            { this.reviews = reviews; }
    public boolean isAvailable()                   { return available; }
    public void setAvailable(boolean available)    { this.available = available; }
}

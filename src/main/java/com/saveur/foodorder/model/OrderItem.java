package com.saveur.foodorder.model;

import jakarta.persistence.*;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

    private String name;
    private int quantity;
    private Double price;
    private String category;

    // ── Getters & Setters ──

    public Long getId()                       { return id; }
    public void setId(Long id)                { this.id = id; }
    public Order getOrder()                   { return order; }
    public void setOrder(Order order)         { this.order = order; }
    public String getName()                   { return name; }
    public void setName(String name)          { this.name = name; }
    public int getQuantity()                  { return quantity; }
    public void setQuantity(int quantity)     { this.quantity = quantity; }
    public Double getPrice()                  { return price; }
    public void setPrice(Double price)        { this.price = price; }
    public String getCategory()               { return category; }
    public void setCategory(String category)  { this.category = category; }
}

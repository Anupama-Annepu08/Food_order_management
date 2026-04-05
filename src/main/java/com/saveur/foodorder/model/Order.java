package com.saveur.foodorder.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // FIX: optional=false enforces NOT NULL at JPA level — no ghost "Guest" orders
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrderItem> items = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;

    private String orderType;
    private Double totalAmount;
    private String notes;
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum Status { PENDING, PREPARING, OUT_FOR_DELIVERY, DELIVERED, CANCELLED }

    // ── Convenience getters for Thymeleaf ──

    public String getUserName() {
        // FIX: user is now non-null by constraint, but keep safe fallback
        return user != null ? user.getName() : "Unknown";
    }

    public int getItemCount() {
        return items.size();
    }

    public String getTimeAgo() {
        long mins = ChronoUnit.MINUTES.between(createdAt, LocalDateTime.now());
        if (mins < 1)  return "Just now";
        if (mins < 60) return mins + " min ago";
        long hrs = ChronoUnit.HOURS.between(createdAt, LocalDateTime.now());
        return hrs + " hr ago";
    }

    // ── Getters & Setters ──

    public Long getId()                        { return id; }
    public void setId(Long id)                 { this.id = id; }
    public User getUser()                      { return user; }
    public void setUser(User user)             { this.user = user; }
    public List<OrderItem> getItems()          { return items; }
    public void setItems(List<OrderItem> i)    { this.items = i; }
    public Status getStatus()                  { return status; }
    public void setStatus(Status status)       { this.status = status; }
    public String getOrderType()               { return orderType; }
    public void setOrderType(String orderType) { this.orderType = orderType; }
    public Double getTotalAmount()             { return totalAmount; }
    public void setTotalAmount(Double t)       { this.totalAmount = t; }
    public String getNotes()                   { return notes; }
    public void setNotes(String notes)         { this.notes = notes; }
    public LocalDateTime getCreatedAt()        { return createdAt; }
    public void setCreatedAt(LocalDateTime t)  { this.createdAt = t; }
}

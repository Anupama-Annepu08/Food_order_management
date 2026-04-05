package com.saveur.foodorder.repository;

import com.saveur.foodorder.model.Order;
import com.saveur.foodorder.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserOrderByCreatedAtDesc(User user);
    List<Order> findAllByOrderByCreatedAtDesc();
    Page<Order> findAllByOrderByCreatedAtDesc(Pageable pageable);
    Page<Order> findByStatusOrderByCreatedAtDesc(Order.Status status, Pageable pageable);

    @Query("SELECT o FROM Order o WHERE LOWER(o.user.firstName) LIKE LOWER(CONCAT('%',:q,'%')) " +
           "OR LOWER(o.user.lastName) LIKE LOWER(CONCAT('%',:q,'%')) ORDER BY o.createdAt DESC")
    Page<Order> searchByCustomer(@Param("q") String query, Pageable pageable);

    @Query("SELECT o FROM Order o WHERE o.status = :status AND " +
           "(LOWER(o.user.firstName) LIKE LOWER(CONCAT('%',:q,'%')) " +
           "OR LOWER(o.user.lastName) LIKE LOWER(CONCAT('%',:q,'%'))) ORDER BY o.createdAt DESC")
    Page<Order> searchByCustomerAndStatus(@Param("q") String query,
                                          @Param("status") Order.Status status, Pageable pageable);

    long countByStatus(Order.Status status);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o " +
           "WHERE o.createdAt >= :startOfDay AND o.createdAt < :endOfDay")
    Double getTodayRevenue(@Param("startOfDay") LocalDateTime startOfDay,
                           @Param("endOfDay") LocalDateTime endOfDay);

    @Query("SELECT oi.name, SUM(oi.quantity) as total FROM OrderItem oi GROUP BY oi.name ORDER BY total DESC")
    List<Object[]> findMostSoldItems(Pageable pageable);

    List<Order> findByUserAndStatusOrderByCreatedAtDesc(User user, Order.Status status);
}

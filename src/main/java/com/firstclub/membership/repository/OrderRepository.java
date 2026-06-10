package com.firstclub.membership.repository;

import com.firstclub.membership.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("select count(o) from Order o where o.user.id = :userId and o.createdAt >= :from")
    long countByUserSince(@Param("userId") Long userId, @Param("from") Instant from);

    @Query("select coalesce(sum(o.amount), 0) from Order o where o.user.id = :userId and o.createdAt >= :from")
    BigDecimal sumByUserSince(@Param("userId") Long userId, @Param("from") Instant from);
}

package com.zivora.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "customer_orders",
        indexes = @Index(name = "idx_customer_orders_user_created", columnList = "user_id, created_at")
)
@Getter
@Setter
@NoArgsConstructor
public class CustomerOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String orderNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 100)
    private String recipientName;

    @Column(nullable = false, length = 254)
    private String recipientEmail;

    @Column(nullable = false, length = 200)
    private String deliveryAddress;

    @Column(nullable = false, length = 80)
    private String deliveryCity;

    @Column(nullable = false, length = 6)
    private String deliveryPincode;

    @Column(nullable = false, length = 20)
    private String recipientPhone;

    @Column(nullable = false)
    private int totalAmount;

    @Column(nullable = false)
    private int itemCount;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(nullable = false, length = 30)
    private String paymentMethod;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CustomerOrderLine> items = new ArrayList<>();

    public void addItem(CustomerOrderLine item) {
        item.setOrder(this);
        items.add(item);
    }
}

package com.example.foodordering.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="food_orders")
public class FoodOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDateTime orderedAt = LocalDateTime.now();
    private double total;
    private String status = "PLACED";
    @ManyToOne(optional=false) private User customer;
    @OneToMany(mappedBy="foodOrder", cascade=CascadeType.ALL, orphanRemoval=true)
    private List<OrderItem> items = new ArrayList<>();

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public LocalDateTime getOrderedAt(){return orderedAt;} public void setOrderedAt(LocalDateTime orderedAt){this.orderedAt=orderedAt;}
    public double getTotal(){return total;} public void setTotal(double total){this.total=total;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
    public User getCustomer(){return customer;} public void setCustomer(User customer){this.customer=customer;}
    public List<OrderItem> getItems(){return items;} public void setItems(List<OrderItem> items){this.items=items;}
}

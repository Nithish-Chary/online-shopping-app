package com.genpact.online_shopping_app.entity;

import java.time.LocalDateTime;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;

@Entity
public class OrderEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer orderId;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "cart_id", unique=true)
    private Cart cart;
    
    private LocalDateTime orderDate;
    
    private Float totalAmount;
    
    private Integer virtualId;
    
    public OrderEntity() {}

	public OrderEntity(Cart cart, LocalDateTime orderDate, Float totalAmount,Integer virtualId) {
		super();
		this.cart = cart;
		this.orderDate = orderDate;
		this.totalAmount = totalAmount;
	}

	public Integer getVirtualId() {
		return virtualId;
	}

	public void setVirtualId(Integer virtualId) {
		this.virtualId = virtualId;
	}

	public int getOrderId() {
		return orderId;
	}

	public void setOrderId(int orderId) {
		this.orderId = orderId;
	}

	public Cart getCart() {
		return cart;
	}

	public void setCart(Cart cart) {
		this.cart = cart;
	}

	public LocalDateTime getOrderDate() {
		return orderDate;
	}

	public void setOrderDate(LocalDateTime orderDate) {
		this.orderDate = orderDate;
	}

	public Float getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(Float totalAmount) {
		this.totalAmount = totalAmount;
	}

	@Override
	public String toString() {
		return "OrderEntity [orderId=" + orderId + ", cart=" + cart + ", orderDate=" + orderDate + ", totalAmount="
				+ totalAmount + ", virtualId=" + virtualId + "]";
	}
	
}

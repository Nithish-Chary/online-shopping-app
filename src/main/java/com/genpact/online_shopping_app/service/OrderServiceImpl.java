package com.genpact.online_shopping_app.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.genpact.online_shopping_app.entity.OrderEntity;
import com.genpact.online_shopping_app.exception.OnlineShoppingException;
import com.genpact.online_shopping_app.repository.OrderRepository;

@Service
public class OrderServiceImpl implements OrderService{
	
	@Autowired
	private OrderRepository orderRepository;

	@Override
	public OrderEntity placeOrder(OrderEntity order) throws OnlineShoppingException{
		return orderRepository.save(order);
	}
	@Override
    public List<OrderEntity> getAllOrders() throws OnlineShoppingException{
        return orderRepository.findAll();
    }
	@Override
	public List<OrderEntity> viewByVirtualId(Integer virtualId) throws OnlineShoppingException{
		return orderRepository.findByVirtualId(virtualId);
	}

}
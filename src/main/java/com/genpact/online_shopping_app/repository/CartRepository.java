package com.genpact.online_shopping_app.repository;

import java.util.List;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.genpact.online_shopping_app.entity.Cart;
import com.genpact.online_shopping_app.entity.Product;
import com.genpact.online_shopping_app.entity.User;

@Repository
public interface CartRepository extends CrudRepository<Cart,Integer> {

//	List<Cart> findAllById(Integer userId);
	List<Cart> findAllByVirtualId(Integer virtualId);
	@Query("SELECT cart FROM Cart cart WHERE cart.cartId = :cartId ")
	Cart findCartBycartId(Integer cartId);

	
	

}

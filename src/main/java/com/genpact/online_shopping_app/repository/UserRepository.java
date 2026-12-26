package com.genpact.online_shopping_app.repository;

import java.util.List;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.genpact.online_shopping_app.entity.Admin;
import com.genpact.online_shopping_app.entity.Cart;
import com.genpact.online_shopping_app.entity.User;

@Repository
public interface UserRepository extends CrudRepository<User,Integer> {
	
	

	User save(User user);
	
//	Cart saveCartByUserId(Integer UserId , Cart cart);
//	List<Cart> findByUserId(Integer userId);


	@Query("select user from User user where user.email=:email and user.password=:password")
	List<User> getAllUsersByEmailAndPassword(@Param("email") String email, @Param("password") String password);
}
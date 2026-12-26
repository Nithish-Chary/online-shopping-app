package com.genpact.online_shopping_app.repository;

import java.util.List;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.genpact.online_shopping_app.entity.Product;

@Repository
public interface ProductRepository extends CrudRepository<Product,Integer> {
	
   List<Product> findByCategory(String category);

   List<Product> findByProductName(String productName);
}

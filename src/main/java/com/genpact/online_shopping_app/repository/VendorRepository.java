package com.genpact.online_shopping_app.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.genpact.online_shopping_app.entity.Vendor;

@Repository
public interface VendorRepository extends CrudRepository<Vendor,Integer>{
	
	Vendor save(Vendor vendor);
	Vendor findByEmailAndPassword(String email,String password);
}

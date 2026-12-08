package com.fm.onlinestore.users.repositories;

import com.fm.onlinestore.users.entities.Address;
import org.springframework.data.repository.CrudRepository;

public interface AddressRepository extends CrudRepository<Address, Long> {
}
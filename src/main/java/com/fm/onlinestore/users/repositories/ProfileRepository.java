package com.fm.onlinestore.users.repositories;

import com.fm.onlinestore.users.entities.Profile;
import org.springframework.data.repository.CrudRepository;

public interface ProfileRepository extends CrudRepository<Profile, Long> {
}
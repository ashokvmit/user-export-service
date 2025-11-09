package com.sc.user.export.repository;

import com.sc.user.export.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

}

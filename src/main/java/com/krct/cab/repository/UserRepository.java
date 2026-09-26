package com.krct.cab.repository;
import com.krct.cab.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
public interface UserRepository extends JpaRepository<User, Integer> {
    User findByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Integer id);
}

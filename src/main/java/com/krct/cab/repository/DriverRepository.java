package com.krct.cab.repository;
import com.krct.cab.model.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface DriverRepository extends JpaRepository<Driver, Integer> {
    Driver findByPhone(String phone);
    List<Driver> findByIsAvailableTrue();
    boolean existsByPhone(String phone);
}

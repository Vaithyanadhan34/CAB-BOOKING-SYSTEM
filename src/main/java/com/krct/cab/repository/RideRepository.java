package com.krct.cab.repository;
import com.krct.cab.model.Ride;
import com.krct.cab.model.RideStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface RideRepository extends JpaRepository<Ride, Integer> {
    @EntityGraph(attributePaths = {"user", "driver"})
    List<Ride> findByUserIdOrderByIdDesc(Integer userId);

    @EntityGraph(attributePaths = {"user", "driver"})
    List<Ride> findByDriverIdOrderByTimeDesc(Integer driverId);

    @EntityGraph(attributePaths = {"user", "driver"})
    List<Ride> findByStatusOrderByTimeAsc(RideStatus status);

    @EntityGraph(attributePaths = {"user", "driver"})
    List<Ride> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {"user", "driver"})
    Ride findByDriverIdAndStatus(Integer driverId, RideStatus status);
}

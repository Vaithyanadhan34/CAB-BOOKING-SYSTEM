package com.krct.cab.service;
import com.krct.cab.model.*;
import com.krct.cab.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class RideService {
    private final RideRepository rideRepository;
    private final UserRepository userRepository;
    private final DriverRepository driverRepository;
    
    public RideService(RideRepository rideRepository, UserRepository userRepository, DriverRepository driverRepository) {
        this.rideRepository = rideRepository;
        this.userRepository = userRepository;
        this.driverRepository = driverRepository;
    }
    
    @Transactional
    public void requestRide(Integer userId, String pickup, LocalDateTime time, Integer fare) {
        User u = userRepository.findById(userId).orElseThrow();
        Ride r = new Ride();
        r.setUser(u);
        r.setPickup(pickup);
        r.setTime(time);
        r.setFare(fare);
        rideRepository.save(r);
    }
    
    public List<Ride> getUserHistory(Integer userId) {
        return rideRepository.findByUserIdOrderByIdDesc(userId);
    }
    
    public List<Ride> getDriverHistory(Integer driverId) {
        return rideRepository.findByDriverIdOrderByTimeDesc(driverId);
    }
    
    public List<Ride> getPendingRides() {
        return rideRepository.findByStatusOrderByTimeAsc(RideStatus.PENDING);
    }
    
    public Ride getCurrentDriverRide(Integer driverId) {
        return rideRepository.findByDriverIdAndStatus(driverId, RideStatus.ASSIGNED);
    }
    
    public List<Ride> getAllRides() {
        return rideRepository.findAllByOrderByIdDesc();
    }
    
    @Transactional
    public boolean userCompleteRide(Integer rideId, Integer userId) {
        Ride r = rideRepository.findById(rideId).orElse(null);
        if (r == null || !r.getUser().getId().equals(userId) || r.getStatus() != RideStatus.ASSIGNED) return false;
        
        r.setStatus(RideStatus.COMPLETED);
        if (r.getDriver() != null) {
            Driver d = r.getDriver();
            d.setEarnings(d.getEarnings() + 100);
            driverRepository.save(d);
        }
        rideRepository.save(r);
        return true;
    }
    
    @Transactional
    public Integer userCancelRide(Integer rideId, Integer userId) {
        Ride r = rideRepository.findById(rideId).orElse(null);
        if (r == null || !r.getUser().getId().equals(userId) || r.getStatus() == RideStatus.COMPLETED || r.getStatus() == RideStatus.CANCELLED) {
            return -1;
        }
        
        int refund = 0;
        if (r.getStatus() == RideStatus.PENDING) {
            refund = r.getFare();
        } else if (r.getStatus() == RideStatus.ASSIGNED) {
            refund = r.getFare() / 2;
            Driver d = r.getDriver();
            d.setEarnings(d.getEarnings() + 50);
            driverRepository.save(d);
        }
        
        User u = r.getUser();
        u.setWallet(u.getWallet() + refund);
        userRepository.save(u);
        
        r.setStatus(RideStatus.CANCELLED);
        rideRepository.save(r);
        return refund;
    }
    
    @Transactional
    public boolean driverAssignRide(Integer rideId, Integer driverId) {
        if (getCurrentDriverRide(driverId) != null) return false; // Already has an assigned ride
        Ride ride = rideRepository.findById(rideId).orElse(null);
        if (ride == null || ride.getStatus() != RideStatus.PENDING) {
            return false;
        }
        Driver driver = driverRepository.findById(driverId).orElse(null);
        if (driver == null) {
            return false;
        }
        ride.setDriver(driver);
        ride.setStatus(RideStatus.ASSIGNED);
        rideRepository.save(ride);
        return true;
    }
    
    @Transactional
    public boolean driverCompleteRide(Integer rideId, Integer driverId) {
        Ride r = rideRepository.findById(rideId).orElse(null);
        if (r == null || r.getDriver() == null || !r.getDriver().getId().equals(driverId) || r.getStatus() != RideStatus.ASSIGNED) return false;
        
        r.setStatus(RideStatus.COMPLETED);
        Driver d = r.getDriver();
        d.setEarnings(d.getEarnings() + 100);
        driverRepository.save(d);
        rideRepository.save(r);
        return true;
    }
}

package com.krct.cab.service;
import com.krct.cab.model.Driver;
import com.krct.cab.repository.DriverRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class DriverService {
    private final DriverRepository driverRepository;
    public DriverService(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }
    public Driver findByPhone(String phone) { return driverRepository.findByPhone(phone); }
    public Driver findById(Integer id) { return driverRepository.findById(id).orElse(null); }
    public List<Driver> findAvailable() { return driverRepository.findByIsAvailableTrue(); }
    public List<Driver> findAll() { return driverRepository.findAll(); }
    
    @Transactional
    public void toggleAvailability(Integer id) {
        Driver d = driverRepository.findById(id).orElse(null);
        if (d != null) {
            d.setIsAvailable(!d.getIsAvailable());
            driverRepository.save(d);
        }
    }
    
    @Transactional
    public boolean addDriver(String name, String phone, String location) {
        if (driverRepository.existsByPhone(phone)) {
            return false;
        }
        Driver d = new Driver();
        d.setName(name); d.setPhone(phone); d.setLocation(location);
        driverRepository.save(d);
        return true;
    }
}

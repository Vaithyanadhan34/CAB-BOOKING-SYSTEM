package com.krct.cab.service;
import com.krct.cab.model.User;
import com.krct.cab.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    public User findByEmail(String email) { return userRepository.findByEmail(email); }
    public User findById(Integer id) { return userRepository.findById(id).orElse(null); }
    public List<User> findAll() { return userRepository.findAll(); }
    
    @Transactional
    public void registerUser(String name, String email, String password, String phone) {
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(password));
        u.setPhone(phone);
        userRepository.save(u);
    }
    
    @Transactional
    public boolean updateUser(Integer id, String name, String email, String phone) {
        User u = userRepository.findById(id).orElse(null);
        if (u == null) {
            return false;
        }
        if (!u.getEmail().equals(email) && userRepository.existsByEmailAndIdNot(email, id)) {
            return false;
        }
        u.setName(name);
        u.setEmail(email);
        u.setPhone(phone);
        userRepository.save(u);
        return true;
    }
    
    public boolean checkPassword(User user, String rawPassword) {
        if(user == null) return false;
        return passwordEncoder.matches(rawPassword, user.getPassword());
    }
}

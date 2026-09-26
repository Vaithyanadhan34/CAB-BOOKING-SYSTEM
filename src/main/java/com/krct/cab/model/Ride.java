package com.krct.cab.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="rides")
public class Ride {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @ManyToOne @JoinColumn(name="user_id")
    private User user;
    
    @ManyToOne @JoinColumn(name="driver_id")
    private Driver driver;
    
    private String pickup;
    private LocalDateTime time;
    private Integer fare;
    
    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.JdbcTypeCode(java.sql.Types.VARCHAR)
    private RideStatus status = RideStatus.PENDING;

    // getters and setters
    public Integer getId(){return id;} public void setId(Integer id){this.id=id;}
    public User getUser(){return user;} public void setUser(User user){this.user=user;}
    public Driver getDriver(){return driver;} public void setDriver(Driver driver){this.driver=driver;}
    public String getPickup(){return pickup;} public void setPickup(String pickup){this.pickup=pickup;}
    public LocalDateTime getTime(){return time;} public void setTime(LocalDateTime time){this.time=time;}
    public Integer getFare(){return fare;} public void setFare(Integer fare){this.fare=fare;}
    public RideStatus getStatus(){return status;} public void setStatus(RideStatus status){this.status=status;}
}

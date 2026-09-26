package com.krct.cab.model;
import jakarta.persistence.*;

@Entity
@Table(name="drivers")
public class Driver {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;
    private String phone;
    private String location;
    @Column(name="is_available")
    private Boolean isAvailable = false;
    private Integer earnings = 0;

    // getters and setters
    public Integer getId(){return id;} public void setId(Integer id){this.id=id;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getPhone(){return phone;} public void setPhone(String phone){this.phone=phone;}
    public String getLocation(){return location;} public void setLocation(String location){this.location=location;}
    public Boolean getIsAvailable(){return isAvailable;} public void setIsAvailable(Boolean isAvailable){this.isAvailable=isAvailable;}
    public Integer getEarnings(){return earnings;} public void setEarnings(Integer earnings){this.earnings=earnings;}
}

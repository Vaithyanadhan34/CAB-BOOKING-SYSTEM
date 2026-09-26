package com.krct.cab.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class DriverAddForm {
    @NotBlank
    private String name;
    @NotBlank @Pattern(regexp="\\d{10}")
    private String phone;
    @NotBlank
    private String location;
    
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getPhone(){return phone;} public void setPhone(String phone){this.phone=phone;}
    public String getLocation(){return location;} public void setLocation(String location){this.location=location;}
}

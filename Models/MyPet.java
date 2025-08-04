package com.digitalworld.pets.Models;

import java.io.Serializable;

public class MyPet implements Serializable {
    private String PID, name, dob, breed, type, owner, createdAt, updatedAt;

    private String city, district, division, country;

    public MyPet() {
        this.city = "";
        this.district = "";
        this.division = "";
        this.country = "";
    }

    public MyPet(String PID, String name, String dob, String breed, String type, String owner, String createdAt, String updatedAt) {
        this.PID = PID;
        this.name = name;
        this.dob = dob;
        this.breed = breed;
        this.type = type;
        this.owner = owner;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.city = "";
        this.district = "";
        this.division = "";
        this.country = "";
    }

    public MyPet(String PID, String name, String dob, String breed, String type, String owner,
                 String createdAt, String updatedAt,
                 String city, String district, String division, String country) {
        this.PID = PID;
        this.name = name;
        this.dob = dob;
        this.breed = breed;
        this.type = type;
        this.owner = owner;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.city = city;
        this.district = district;
        this.division = division;
        this.country = country;
        this.city = "";
        this.district = "";
        this.division = "";
        this.country = "";
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getDivision() {
        return division;
    }

    public void setDivision(String division) {
        this.division = division;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getPID() {
        return PID;
    }

    public void setPID(String PID) {
        this.PID = PID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDob() {
        return dob;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}

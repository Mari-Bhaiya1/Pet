package com.digitalworld.pets.Models;

import org.bson.types.ObjectId;

import java.io.Serializable;
import java.util.List;

public class MyUser implements Serializable {
    private String UID;
    private String name, email, type, dob, salt, hash, createdAt, updatedAt, profilePicture;

    private String city, district, division, country;

    private String speciality;

    public MyUser() {
        this.city = "";
        this.district = "";
        this.division = "";
        this.country = "";
    }

    public MyUser(String UID, String name, String type, String email, String dob, String salt, String hash,
                  String createdAt, String updatedAt, String profilePicture) {
        this.UID = UID;
        this.type = type;
        this.name = name;
        this.email = email;
        this.dob = dob;
        this.salt = salt;
        this.hash = hash;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.profilePicture = profilePicture;
        this.city = "";
        this.district = "";
        this.division = "";
        this.country = "";
    }

    public MyUser(String UID, String name, String email, String type, String dob,
                  String salt, String hash, String createdAt, String updatedAt, String profilePicture,
                  String city , String district, String division, String country) {
        this.UID = UID;
        this.name = name;
        this.email = email;
        this.type = type;
        this.dob = dob;
        this.salt = salt;
        this.hash = hash;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.profilePicture = profilePicture;
        this.district = district;
        this.city = city;
        this.division = division;
        this.country = country;
        this.speciality = speciality;
        this.city = "";
        this.district = "";
        this.division = "";
        this.country = "";
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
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

    public String getSpeciality() {
        return speciality;
    }

    public void setSpeciality(String speciality) {
        this.speciality = speciality;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getUID() {
        return UID;
    }

    public void setUID(String UID) {
        this.UID = UID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDob() {
        return dob;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }

    public String getHash() {
        return hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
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

    public String getProfilePicture() {
        return profilePicture;
    }

    public void setProfilePicture(String profilePicture) {
        this.profilePicture = profilePicture;
    }
}

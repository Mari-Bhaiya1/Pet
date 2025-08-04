package com.digitalworld.pets.Models;

public class MyAppointment {
    private String AID, appointmentTime, doctor, pet, createdAt, updatedAt;

    public MyAppointment() {
    }

    public MyAppointment(String AID, String appointmentTime, String doctor, String pet, String createdAt, String updatedAt) {
        this.AID = AID;
        this.appointmentTime = appointmentTime;
        this.doctor = doctor;
        this.pet = pet;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getAID() {
        return AID;
    }

    public void setAID(String AID) {
        this.AID = AID;
    }

    public String getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(String appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    public String getDoctor() {
        return doctor;
    }

    public void setDoctor(String doctor) {
        this.doctor = doctor;
    }

    public String getPet() {
        return pet;
    }

    public void setPet(String pet) {
        this.pet = pet;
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

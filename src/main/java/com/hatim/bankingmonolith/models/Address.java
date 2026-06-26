package com.hatim.bankingmonolith.models;
import jakarta.persistence.Entity;

@Entity
public class Address {

    String unit;
    String streetName;
    String city;
    Province province;
}

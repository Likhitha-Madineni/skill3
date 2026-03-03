package com.klu.hqloperations;

import jakarta.persistence.*;

@Entity
@Table(name="productskill3")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;
    private String description;
    private double price;
    private int quantity;

    public Product() {}

    public Product(String name, String description, double price, int quantity) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
    }

    // Getters & Setters

    public String toString() {
        return id + " | " + name + " | " + description + " | " + price + " | " + quantity;
    }
}
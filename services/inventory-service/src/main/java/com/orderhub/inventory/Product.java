package com.orderhub.inventory;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @Column(name = "product_code")
    private String productCode;

    private String name;
    private BigDecimal price;   // BigDecimal, never double, for money (no rounding errors)
    private int stock;

    public String getProductCode() { return productCode; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public int getStock() { return stock; }
}
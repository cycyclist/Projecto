package main.java.bikeshop.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Bicycle {
    private Integer id;
    private String manufacturer;
    private String model;
    private Integer year;
    private String type;
    private BigDecimal price;
    private Boolean inStock;
    private LocalDateTime createdAt;

    // Конструкторы
    public Bicycle() {}

    public Bicycle(Integer id, String manufacturer, String model, Integer year,
                   String type, BigDecimal price, Boolean inStock) {
        this.id = id;
        this.manufacturer = manufacturer;
        this.model = model;
        this.year = year;
        this.type = type;
        this.price = price;
        this.inStock = inStock;
    }

    // Геттеры и сеттеры
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Boolean getInStock() { return inStock; }
    public void setInStock(Boolean inStock) { this.inStock = inStock; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
package com.example.bench;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "item")
public class Item {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String sku;
    private String name;
    private BigDecimal price;
    private Integer stock;
    @Column(columnDefinition = "text")
    private String description;
    @Column(name = "category_id")
    private Long categoryId;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();
    // Item -> @ManyToOne(fetch = LAZY) Category (association en lecture seule, la clé est portée par categoryId)
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", insertable = false, updatable = false)
    private Category category;

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getSku() { return sku; } public void setSku(String sku) { this.sku = sku; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public BigDecimal getPrice() { return price; } public void setPrice(BigDecimal price) { this.price = price; }
    public Integer getStock() { return stock; } public void setStock(Integer stock) { this.stock = stock; }
    public String getDescription() { return description; } public void setDescription(String d) { this.description = d; }
    public Long getCategoryId() { return categoryId; } public void setCategoryId(Long c) { this.categoryId = c; }
    public LocalDateTime getUpdatedAt() { return updatedAt; } public void setUpdatedAt(LocalDateTime u) { this.updatedAt = u; }
    public Category getCategory() { return category; } public void setCategory(Category c) { this.category = c; }
}

package com.gamestore.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "games")
public class Game {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String platform;
    private Integer price;
    private Integer offerPrice;
    private Boolean isOffer;
    private Integer stock;
    private String category;

    @Column(length = 1000)
    private String description;

    @Column(length = 500)
    private String image;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }
    public Integer getPrice() { return price; }
    public void setPrice(Integer price) { this.price = price; }
    public Integer getOfferPrice() { return offerPrice; }
    public void setOfferPrice(Integer offerPrice) { this.offerPrice = offerPrice; }
    public Boolean getIsOffer() { return isOffer; }
    public void setIsOffer(Boolean isOffer) { this.isOffer = isOffer; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
}
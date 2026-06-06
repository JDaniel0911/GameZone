package com.gamezone.models;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;


@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type"
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = DigitalVideoGame.class, name = "digital"),
    @JsonSubTypes.Type(value = PhysicalVideoGame.class, name = "physical")
})
public abstract class VideoGame {

    protected String title;
    protected double price;
    protected String platform;
    protected int stock;
    protected String genre;


    public VideoGame() {}


    public VideoGame(String title, double price, String platform, int stock, String genre) {
        this.title = title;
        this.price = price;
        this.platform = platform;
        this.stock = stock;
        this.genre = genre;
    }

    // Getters y Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }


    public abstract double calculateFinalPrice();

    @Override
    public String toString() {
        return "Videojuego: " + title + " | Plataforma: " + platform + " | Precio: $" + price;
    }
}

package com.gamezone.models;

import com.gamezone.interfaces.IDisplayable;
import com.gamezone.interfaces.ISellable;


public class DigitalVideoGame extends VideoGame implements ISellable, IDisplayable {
    private double sizeGB;
    private String downloadPlatform;


    public DigitalVideoGame() {
        super();
    }


    public DigitalVideoGame(String title, double price, String platform, int stock, String genre, double sizeGB, String downloadPlatform) {
        super(title, price, platform, stock, genre);
        this.sizeGB = sizeGB;
        this.downloadPlatform = downloadPlatform;
    }

    // Getters y Setters
    public double getSizeGB() { return sizeGB; }
    public void setSizeGB(double sizeGB) { this.sizeGB = sizeGB; }

    public String getDownloadPlatform() { return downloadPlatform; }
    public void setDownloadPlatform(String downloadPlatform) { this.downloadPlatform = downloadPlatform; }


    @Override
    public double calculateFinalPrice() {
        double finalPrice = this.price;
        if (this.sizeGB > 50) {
            finalPrice += 5000;
        }
        return finalPrice;
    }

    @Override
    public double sell(int quantity) {
        // La lógica de venta se maneja usualmente en el servicio, pero implementamos la interfaz
        return calculateFinalPrice() * quantity;
    }

    @Override
    public String getDisplayInfo() {
        return toString() + " | Tamaño: " + sizeGB + "GB | Plataforma de descarga: " + downloadPlatform;
    }

    @Override
    public Object[] toTableRow() {
        return new Object[]{title, "Digital", platform, stock, calculateFinalPrice(), sizeGB + " GB"};
    }

    @Override
    public String toString() {
        return super.toString() + " (Digital)";
    }
}

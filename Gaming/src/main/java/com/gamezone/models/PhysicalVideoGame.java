package com.gamezone.models;

import com.gamezone.interfaces.IDisplayable;
import com.gamezone.interfaces.ISellable;


public class PhysicalVideoGame extends VideoGame implements ISellable, IDisplayable {
    private String condition;
    private String distributor;


    public PhysicalVideoGame() {
        super();
    }


    public PhysicalVideoGame(String title, double price, String platform, int stock, String genre, String condition, String distributor) {
        super(title, price, platform, stock, genre);
        this.condition = condition;
        this.distributor = distributor;
    }

    // Getters y Setters
    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public String getDistributor() { return distributor; }
    public void setDistributor(String distributor) { this.distributor = distributor; }


    @Override
    public double calculateFinalPrice() {
        double finalPrice = this.price;
        if (this.condition != null && this.condition.equalsIgnoreCase("usado")) {
            finalPrice = finalPrice * 0.75;
        }
        return finalPrice;
    }

    @Override
    public double sell(int quantity) {
        return calculateFinalPrice() * quantity;
    }

    @Override
    public String getDisplayInfo() {
        return toString() + " | Condición: " + condition + " | Distribuidor: " + distributor;
    }

    @Override
    public Object[] toTableRow() {
        return new Object[]{title, "Físico", platform, stock, calculateFinalPrice(), condition};
    }

    @Override
    public String toString() {
        return super.toString() + " (Físico)";
    }
}

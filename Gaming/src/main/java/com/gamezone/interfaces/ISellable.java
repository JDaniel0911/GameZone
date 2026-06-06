package com.gamezone.interfaces;

/**
 * Interfaz que define los métodos para elementos que pueden ser vendidos.
 */
public interface ISellable {
    /**
     * Realiza la venta de una cantidad específica del producto.
     * @param quantity Cantidad a vender.
     * @return El total de la venta.
     */
    double sell(int quantity);
}

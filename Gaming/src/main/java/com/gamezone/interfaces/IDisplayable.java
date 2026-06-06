package com.gamezone.interfaces;

/**
 * Interfaz que define los métodos para elementos que pueden ser mostrados en la interfaz de usuario.
 */
public interface IDisplayable {
    /**
     * Obtiene la información detallada del objeto en formato de cadena.
     * @return Información detallada.
     */
    String getDisplayInfo();

    /**
     * Convierte el objeto en un arreglo de objetos para ser mostrado en una tabla.
     * @return Arreglo de objetos representativos de las columnas.
     */
    Object[] toTableRow();
}

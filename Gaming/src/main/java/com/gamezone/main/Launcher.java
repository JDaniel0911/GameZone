package com.gamezone.main;

/*
 Clase de lanzamiento auxiliar para evitar errores de componentes de tiempo de ejecución de JavaFX.
 Al no extender de Application, permite que el JVM cargue las librerías correctamente
 cuando se ejecuta desde el IDE sin configurar el module-path.
 */
public class Launcher {
    public static void main(String[] args) {
        // Llamamos al método main de la clase Main original
        Main.main(args);
    }
}

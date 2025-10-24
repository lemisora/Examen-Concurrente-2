package Embotelladora.Semaforo;

public class EmbotelladoraConsola {
    public static void main(String[] args) {
        // --- Configuración de la fábrica ---
        // 2 máquinas de llenado
        Estacion llenado = new Estacion("Llenadora", 2);
        // 2 máquinas de tapado
        Estacion tapado = new Estacion("Tapadora", 2);
        // 3 máquinas de etiquetado
        Estacion etiquetado = new Estacion("Etiquetadora", 3);

        // Almacén centralizado
        AlmacenSemaforos almacen = new AlmacenSemaforos();

        // --- Iniciar Operarios ---

        // 1 Hilo Empaquetador
        new Empaquetador(almacen).start();

        // 8 Hilos Productores (Líneas de ensamblaje)
        for (int i = 1; i <= 8; i++) {
            new Productor("Productor-" + i, llenado, tapado, etiquetado, almacen).start();
        }
    }
}

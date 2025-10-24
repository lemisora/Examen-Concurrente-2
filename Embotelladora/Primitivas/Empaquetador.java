package Embotelladora.Primitivas;

import java.util.Random;

public class Empaquetador extends Thread {
    private final AlmacenMonitor almacen;
    private final Random rnd = new Random();

    public Empaquetador(AlmacenMonitor almacen) {
        super("Empaquetador");
        this.almacen = almacen;
    }

    @Override
    public void run() {
        try {
            while (true) {
                // 1. Intentar empaquetar
                almacen.empaquetarCaja();

                // 2. Simular tiempo de empaquetado
                Thread.sleep(rnd.nextInt(1000) + 500); // 0.5 - 1.5 segundos
            }
        } catch (InterruptedException e) {
            System.out.println(getName() + " interrumpido.");
        }
    }
}
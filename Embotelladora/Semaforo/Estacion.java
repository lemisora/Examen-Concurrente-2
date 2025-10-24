package Embotelladora.Semaforo;

import java.util.Random;
import java.util.concurrent.Semaphore;

public class Estacion {
    private final String nombre;
    private final Semaphore maquinas;
    private final Random rnd = new Random();

    public Estacion(String nombre, int numMaquinas) {
        this.nombre = nombre;
        this.maquinas = new Semaphore(numMaquinas);
    }

    public void procesar(Botella botella) throws InterruptedException {
        // 1. Adquirir una máquina
        maquinas.acquire();

        // 2. Procesar
        System.out.printf("... %s en %s (Maq. disponibles: %d)\n",
                botella, nombre, maquinas.availablePermits());
        Thread.sleep(rnd.nextInt(500) + 100); // 0.1 - 0.6 seg

        // 3. Liberar la máquina
        System.out.printf("... %s TERMINÓ en %s\n", botella, nombre);
        maquinas.release();
    }
}
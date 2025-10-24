package Embotelladora.Primitivas;

import java.util.Random;

public class Productor extends Thread {
    private final AlmacenMonitor almacen;
    private final Random rnd = new Random();

    public Productor(AlmacenMonitor almacen, String nombre) {
        super(nombre);
        this.almacen = almacen;
    }

    @Override
    public void run() {
        try {
            while (true) {
                // 1. Crear botella
                Sabor sabor = Sabor.getSaborAleatorio();
                Botella botella = new Botella(sabor);

                // 2. Simular etapas (Llenado, Tapado, Etiquetado)
                // Hacemos un sleep total para simplificar
                Thread.sleep(rnd.nextInt(2000) + 1000); // 1-3 segundos

                // 3. Almacenar
                almacen.almacenarBotella(botella);
            }
        } catch (InterruptedException e) {
            System.out.println(getName() + " interrumpido.");
        }
    }
}
package Embotelladora.Semaforo;

public class Productor extends Thread {
    private final Estacion llenadora;
    private final Estacion tapadora;
    private final Estacion etiquetadora;
    private final AlmacenSemaforos almacen;

    public Productor(String nombre, Estacion llenadora, Estacion tapadora, Estacion etiquetadora, AlmacenSemaforos almacen) {
        super(nombre);
        this.llenadora = llenadora;
        this.tapadora = tapadora;
        this.etiquetadora = etiquetadora;
        this.almacen = almacen;
    }

    @Override
    public void run() {
        try {
            while (true) {
                // 1. Crear botella
                Botella botella = new Botella(Sabor.getSaborAleatorio());
                System.out.printf("%s inicia producción de %s\n", getName(), botella);

                // 2. Procesar en etapas
                llenadora.procesar(botella);
                tapadora.procesar(botella);
                etiquetadora.procesar(botella);

                // 3. Almacenar
                almacen.almacenar(botella);
            }
        } catch (InterruptedException e) {
            System.out.println(getName() + " interrumpido.");
        }
    }
}
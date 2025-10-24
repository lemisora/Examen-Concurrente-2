package Embotelladora.Semaforo;

public class Empaquetador extends Thread {
    private final AlmacenSemaforos almacen;

    public Empaquetador(AlmacenSemaforos almacen) {
        super("Empaquetador");
        this.almacen = almacen;
    }

    @Override
    public void run() {
        try {
            while (true) {
                almacen.empaquetarCaja();
                Thread.sleep(1000); // Simular tiempo de sellado de caja
            }
        } catch (InterruptedException e) {
            System.out.println(getName() + " interrumpido.");
        }
    }
}
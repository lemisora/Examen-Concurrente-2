package Embotelladora.Primitivas;

import javax.swing.SwingUtilities;

public class AlmacenMonitor {

    // Contadores para cada sabor
    private final int[] inventario = new int[Sabor.values().length];
    private int cajasCompletas = 0;

    // Referencia a la GUI para actualizarla
    private final EmbotelladoraGUI gui;

    // --- NUEVO: Bandera de pausa ---
    private boolean pausado = false;

    public AlmacenMonitor(EmbotelladoraGUI gui) {
        this.gui = gui;
    }

    /**
     * Llamado por el hilo Productor.
     */
    public synchronized void almacenarBotella(Botella botella) {
        // --- NUEVO: Lógica de pausa ---
        try {
            while (pausado) {
                // Estando en 'wait', libera el monitor para que
                // el Empaquetador pueda entrar (y pausarse también)
                // o para que el hilo de GUI llame a reanudar().
                wait();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // Restaura la interrupción
            return; // Termina este ciclo de trabajo
        }
        // --- FIN LÓGICA PAUSA ---

        int index = botella.getSabor().ordinal();
        inventario[index]++;

        SwingUtilities.invokeLater(() -> {
            gui.actualizarInventario(botella.getSabor(), inventario[index]);
            gui.log("Producida: " + botella);
        });

        notifyAll();
    }

    /**
     * Llamado por el hilo Empaquetador.
     */
    public synchronized void empaquetarCaja() throws InterruptedException {

        // --- NUEVO: Lógica de pausa ---
        // (El 'throws InterruptedException' ya estaba en la firma)
        while (pausado) {
            gui.log("... Empaquetador pausado ...");
            wait();
        }
        // --- FIN LÓGICA PAUSA ---


        // Condición de espera: mientras CUALQUIER sabor tenga 0 botellas
        while (inventario[Sabor.COLA.ordinal()] == 0 ||
                inventario[Sabor.NARANJA.ordinal()] == 0 ||
                inventario[Sabor.LIMON.ordinal()] == 0 ||
                inventario[Sabor.UVA.ordinal()] == 0) {

            gui.log("Empaquetador esperando botellas...");
            wait();

            // --- NUEVO: Re-chequeo de pausa ---
            // Si nos despertó un notifyAll() de reanudar, pero
            // aún no hay botellas, debemos volver a chequear
            // la pausa antes de volver a esperar por botellas.
            while (pausado) {
                gui.log("... Empaquetador pausado ...");
                wait();
            }
            // --- FIN RE-CHEQUEO ---
        }

        // Si salimos del bucle, tenemos las 4 botellas
        inventario[Sabor.COLA.ordinal()]--;
        inventario[Sabor.NARANJA.ordinal()]--;
        inventario[Sabor.LIMON.ordinal()]--;
        inventario[Sabor.UVA.ordinal()]--;
        cajasCompletas++;

        SwingUtilities.invokeLater(() -> {
            gui.actualizarInventario(Sabor.COLA, inventario[Sabor.COLA.ordinal()]);
            gui.actualizarInventario(Sabor.NARANJA, inventario[Sabor.NARANJA.ordinal()]);
            gui.actualizarInventario(Sabor.LIMON, inventario[Sabor.LIMON.ordinal()]);
            gui.actualizarInventario(Sabor.UVA, inventario[Sabor.UVA.ordinal()]);
            gui.actualizarCajas(cajasCompletas);
            gui.log("¡¡¡ CAJA EMPAQUETADA !!!");
        });
    }

    // --- NUEVO: Métodos de control de pausa ---

    /**
     * Pone la simulación en pausa.
     * Llamado desde el hilo de la GUI (ActionListener).
     */
    public synchronized void pausar() {
        pausado = true;
        gui.log("--- SIMULACIÓN PAUSADA ---");
    }

    /**
     * Reanuda la simulación.
     * Llamado desde el hilo de la GUI (ActionListener).
     */
    public synchronized void reanudar() {
        pausado = false;
        gui.log("--- SIMULACIÓN REANUDADA ---");
        // Despierta a TODOS los hilos (Productores y Empaquetador)
        // que estaban en wait() por la pausa.
        notifyAll();
    }
}
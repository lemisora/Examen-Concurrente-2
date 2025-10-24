package Embotelladora.Semaforo;

import java.util.concurrent.Semaphore;

public class AlmacenSemaforos {

    // Un semáforo por sabor, actúan como contadores
    private final Semaphore semCola = new Semaphore(0);
    private final Semaphore semNaranja = new Semaphore(0);
    private final Semaphore semLimon = new Semaphore(0);
    private final Semaphore semUva = new Semaphore(0);

    /**
     * Llamado por el Productor.
     * Libera (incrementa) el semáforo del sabor correspondiente.
     */
    public void almacenar(Botella botella) {
        System.out.printf("-> ALMACÉN: Entra %s\n", botella);
        switch (botella.getSabor()) {
            case COLA: semCola.release(); break;
            case NARANJA: semNaranja.release(); break;
            case LIMON: semLimon.release(); break;
            case UVA: semUva.release(); break;
        }
    }

    /**
     * Llamado por el Empaquetador.
     * Intenta adquirir (decrementar) los 4 semáforos.
     * Se bloqueará en el primero que falte.
     */
    public void empaquetarCaja() throws InterruptedException {
        // El orden de acquire no importa, pero debe adquirirlos todos
        // para poder continuar. Se bloqueará en el primer sabor que falte.

        System.out.println("Empaquetador esperando COLA...");
        semCola.acquire();

        System.out.println("Empaquetador esperando NARANJA...");
        semNaranja.acquire();

        System.out.println("Empaquetador esperando LIMÓN...");
        semLimon.acquire();

        System.out.println("Empaquetador esperando UVA...");
        semUva.acquire();

        // Si llega aquí, es porque adquirió los 4
        System.out.println("********************************");
        System.out.println("¡CAJA COMPLETA EMPAQUETADA!");
        System.out.println("********************************");
    }
}
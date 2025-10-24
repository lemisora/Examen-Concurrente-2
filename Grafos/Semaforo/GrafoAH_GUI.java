package Grafos.Semaforo;

import javax.swing.JFrame;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.Font;

/**
 * Clase principal que actúa como el JFrame y el contexto para
 * los semáforos y los hilos
 */
public class GrafoAH_GUI extends JFrame {

    // --- Inicio: Clase SemaforoBinario ---
    public static class SemaforoBinario {
        protected int contador = 0;

        public SemaforoBinario(int valorInicial) {
            contador = valorInicial;
        }

        synchronized public void WAIT() {
            while (contador == 0)
                try {
                    wait();
                } catch (Exception e) {} // Manejo de excepción interno
            contador--;
        }

        synchronized public void SIGNAL() {
            contador = 1;
            notify();
        }
    }

    // Mutex para la sección crítica
    protected static final SemaforoBinario mutex = new SemaforoBinario(1);

    // Flechas desde A
    protected static final SemaforoBinario semA_para_B = new SemaforoBinario(0);
    protected static final SemaforoBinario semA_para_E = new SemaforoBinario(0);
    // Flechas desde B
    protected static final SemaforoBinario semB_para_C = new SemaforoBinario(0);
    protected static final SemaforoBinario semB_para_D = new SemaforoBinario(0);
    // Flechas desde C
    protected static final SemaforoBinario semC_para_D = new SemaforoBinario(0);
    protected static final SemaforoBinario semC_para_E = new SemaforoBinario(0);
    // Flecha desde E
    protected static final SemaforoBinario semE_para_D = new SemaforoBinario(0);
    // Flechas desde D
    protected static final SemaforoBinario semD_para_G = new SemaforoBinario(0);
    protected static final SemaforoBinario semD_para_F = new SemaforoBinario(0);
    // Flechas desde F
    protected static final SemaforoBinario semF_para_H = new SemaforoBinario(0);
    // Flechas desde G
    protected static final SemaforoBinario semG_para_H = new SemaforoBinario(0);


    // --- Constructor del JFrame ---
    public GrafoAH_GUI() {
        this.setTitle("Grafo A-H con SemaforoBinario");
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        // Ajuste el tamaño para el nuevo layout
        this.setMinimumSize(new Dimension(850, 450));
        this.setResizable(false);
        this.setLayout(null);
        this.getContentPane().setBackground(Color.WHITE);
    }

    // --- Método drawArrow  ---
    public void drawArrow(int x0, int y0, int x1, int y1, Graphics g) {
        double alfa = Math.atan2(y1 - y0, x1 - x0);
        g.drawLine(x0, y0, x1, y1);
        int k = 10;
        int xa = (int)(x1 - k * Math.cos(alfa + 1));
        int ya = (int)(y1 - k * Math.sin(alfa + 1));
        g.drawLine(xa, ya, x1, y1);
        xa = (int)(x1 - k * Math.cos(alfa - 1));
        ya = (int)(y1 - k * Math.sin(alfa - 1));
        g.drawLine(xa, ya, x1, y1);
    }

    // --- Método Principal ---
    public static void main(String[] args) {
        System.out.println("=== Iniciando Grafo A-H con GUI (Lógica Corregida) ===");

        GrafoAH_GUI gui = new GrafoAH_GUI();
        gui.setVisible(true);

        // Pausa para asegurar que la ventana esté lista
        try {
            Thread.sleep(200);
        } catch (InterruptedException ex) {}

        Graphics g = gui.getGraphics();
        g.setFont(new Font("Arial", Font.BOLD, 14));

        // Iniciar los 8 procesos (hilos)
        new Thread(new ProcesoA(g)).start();
        new Thread(new ProcesoB(g)).start();
        new Thread(new ProcesoC(g)).start();
        new Thread(new ProcesoD(g)).start();
        new Thread(new ProcesoE(g)).start();
        new Thread(new ProcesoF(g)).start();
        new Thread(new ProcesoG(g)).start();
        new Thread(new ProcesoH(g)).start();
    }
}

// --- Clases de Procesos (Hilos) ---
class ProcesoA extends GrafoAH_GUI implements Runnable {
    Graphics g;
    ProcesoA(Graphics g) { this.g = g; }

    @Override
    public void run() {
        try {
            mutex.WAIT();
            System.out.println("Ejecutando A...");
            g.setColor(Color.BLACK);

            g.drawString("A", 45, 215);
            g.drawOval(30, 180, 40, 40);
            mutex.SIGNAL();

            Thread.sleep(500);

            // Señalizar a B y E
            semA_para_B.SIGNAL();
            semA_para_E.SIGNAL();
            System.out.println("-> TERMINÓ: A");

        } catch (Exception e) { e.printStackTrace(); }
    }
}

class ProcesoB extends GrafoAH_GUI implements Runnable {
    Graphics g;
    ProcesoB(Graphics g) { this.g = g; }

    @Override
    public void run() {
        try {
            semA_para_B.WAIT(); // Espera a A

            mutex.WAIT();
            System.out.println("Ejecutando B (depende de A)...");
            g.setColor(Color.RED);
            // Coordenadas ajustadas
            drawArrow(70, 200, 180, 100, g); // A -> B
            g.setColor(Color.BLACK);
            g.drawString("B", 195, 115);
            g.drawOval(180, 80, 40, 40);
            mutex.SIGNAL();

            Thread.sleep(500);

            // Señalizar a C y D
            semB_para_C.SIGNAL();
            semB_para_D.SIGNAL();
            System.out.println("-> TERMINÓ: B");

        } catch (Exception e) { e.printStackTrace(); }
    }
}

class ProcesoC extends GrafoAH_GUI implements Runnable {
    Graphics g;
    ProcesoC(Graphics g) { this.g = g; }

    @Override
    public void run() {
        try {
            semB_para_C.WAIT(); // Espera a B

            mutex.WAIT();
            System.out.println("Ejecutando C (depende de B)...");
            g.setColor(Color.RED);
            // Coordenadas ajustadas
            drawArrow(200, 120, 200, 180, g); // B -> C
            g.setColor(Color.BLACK);
            g.drawString("C", 195, 215);
            g.drawOval(180, 180, 40, 40);
            mutex.SIGNAL();

            Thread.sleep(500);

            // Señalizar a D y E
            semC_para_D.SIGNAL();
            semC_para_E.SIGNAL();
            System.out.println("-> TERMINÓ: C");

        } catch (Exception e) { e.printStackTrace(); }
    }
}

class ProcesoE extends GrafoAH_GUI implements Runnable {
    Graphics g;
    ProcesoE(Graphics g) { this.g = g; }

    @Override
    public void run() {
        try {
            // Espera por A y C
            semA_para_E.WAIT();
            semC_para_E.WAIT();

            mutex.WAIT();
            System.out.println("Ejecutando E (depende de A, C)...");
            g.setColor(Color.RED);
            // Coordenadas ajustadas
            drawArrow(70, 220, 180, 300, g); // A -> E
            drawArrow(200, 220, 200, 280, g); // C -> E
            g.setColor(Color.BLACK);
            g.drawString("E", 195, 315);
            g.drawOval(180, 280, 40, 40);
            mutex.SIGNAL();

            Thread.sleep(500);

            // Señalizar a D
            semE_para_D.SIGNAL();
            System.out.println("-> TERMINÓ: E");

        } catch (Exception e) { e.printStackTrace(); }
    }
}

class ProcesoD extends GrafoAH_GUI implements Runnable {
    Graphics g;
    ProcesoD(Graphics g) { this.g = g; }

    @Override
    public void run() {
        try {
            // Espera por B, C y E
            semB_para_D.WAIT();
            semC_para_D.WAIT();
            semE_para_D.WAIT();

            mutex.WAIT();
            System.out.println("Ejecutando D (depende de B, C, E)...");
            g.setColor(Color.RED);

            drawArrow(220, 100, 330, 190, g); // B -> D
            drawArrow(220, 200, 330, 200, g); // C -> D
            drawArrow(220, 300, 330, 210, g); // E -> D
            g.setColor(Color.BLACK);
            g.drawString("D", 345, 215);
            g.drawOval(330, 180, 40, 40);
            mutex.SIGNAL();

            Thread.sleep(500);

            // Señalizar a G y F
            semD_para_G.SIGNAL();
            semD_para_F.SIGNAL();
            System.out.println("-> TERMINÓ: D");

        } catch (Exception e) { e.printStackTrace(); }
    }
}


class ProcesoF extends GrafoAH_GUI implements Runnable {
    Graphics g;
    ProcesoF(Graphics g) { this.g = g; }

    @Override
    public void run() {
        try {
            // LÓGICA CORREGIDA: Esperar a D
            semD_para_F.WAIT();

            mutex.WAIT();
            System.out.println("Ejecutando F (depende de D)...");
            g.setColor(Color.RED);
            // D -> F
            drawArrow(370, 220, 480, 300, g);
            g.setColor(Color.BLACK);
            g.drawString("F", 495, 315);
            g.drawOval(480, 280, 40, 40);
            mutex.SIGNAL();

            Thread.sleep(500);

            // Señalizar a H
            semF_para_H.SIGNAL();
            System.out.println("-> TERMINÓ: F");

        } catch (Exception e) { e.printStackTrace(); }
    }
}



class ProcesoG extends GrafoAH_GUI implements Runnable {
    Graphics g;
    ProcesoG(Graphics g) { this.g = g; }

    @Override
    public void run() {
        try {
            // Espera por D
            semD_para_G.WAIT();

            mutex.WAIT();
            System.out.println("Ejecutando G (depende de D)...");
            g.setColor(Color.RED);
            // D -> G
            drawArrow(370, 200, 480, 110, g); // D -> G
            g.setColor(Color.BLACK);
            g.drawString("G", 495, 115);
            g.drawOval(480, 80, 40, 40);
            mutex.SIGNAL();

            Thread.sleep(500);

            // Señalizar a H
            semG_para_H.SIGNAL();
            System.out.println("-> TERMINÓ: G");

        } catch (Exception e) { e.printStackTrace(); }
    }
}

class ProcesoH extends GrafoAH_GUI implements Runnable {
    Graphics g;
    ProcesoH(Graphics g) { this.g = g; }

    @Override
    public void run() {
        try {
            // Espera por G y F
            semG_para_H.WAIT();
            semF_para_H.WAIT();

            mutex.WAIT();
            System.out.println("Ejecutando H (depende de G, F)...");
            g.setColor(Color.RED);
            // G -> H y F -> H
            drawArrow(520, 100, 630, 190, g); // G -> H
            drawArrow(520, 300, 630, 210, g); // F -> H
            g.setColor(Color.BLACK);
            g.drawString("H", 645, 215);
            g.drawOval(630, 180, 40, 40);
            mutex.SIGNAL();

            System.out.println("-> TERMINÓ: H");
            System.out.println("\n=== GRAFO COMPLETADO ===");

        } catch (Exception e) { e.printStackTrace(); }
    }
}
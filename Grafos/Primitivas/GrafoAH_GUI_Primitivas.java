package Grafos.Primitivas;

import javax.swing.JFrame;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.Font;

/**
 * Clase principal que actúa como el JFrame.
 */
public class GrafoAH_GUI_Primitivas extends JFrame {

    // El Monitor centralizado que manejará toda la sincronización
    private static MonitorGrafo monitor;

    // --- Clase interna Monitor ---
    public static class MonitorGrafo {

        // Referencias para dibujar
        private final Graphics g;
        private final GrafoAH_GUI_Primitivas gui; // Para llamar a drawArrow

        // Banderas de estado para la sincronización
        private boolean a_done = false;
        private boolean b_done = false;
        private boolean c_done = false;
        private boolean e_done = false;
        private boolean d_done = false;
        private boolean f_done = false;
        private boolean g_done = false;
        // h_done no es necesaria ya que nadie depende de H

        public MonitorGrafo(Graphics g, GrafoAH_GUI_Primitivas gui) {
            this.g = g;
            this.gui = gui;
        }

        // --- Métodos de Proceso Sincronizados ---

        public synchronized void ejecutarA() throws InterruptedException {
            System.out.println("Ejecutando A...");
            g.setColor(Color.BLACK);
            g.drawString("A", 45, 215);
            g.drawOval(30, 180, 40, 40);

            Thread.sleep(500); // Simular trabajo

            // 3. Señalizar
            a_done = true;
            notifyAll(); // Despertar a B y E
            System.out.println("-> TERMINÓ: A");
        }

        public synchronized void ejecutarB() throws InterruptedException {
            // 1. Esperar
            while (!a_done) {
                wait();
            }

            // 2. Trabajar (Dibujar)
            System.out.println("Ejecutando B (depende de A)...");
            g.setColor(Color.RED);
            gui.drawArrow(70, 200, 180, 100, g); // A -> B
            g.setColor(Color.BLACK);
            g.drawString("B", 195, 115);
            g.drawOval(180, 80, 40, 40);

            Thread.sleep(500);

            // 3. Señalizar
            b_done = true;
            notifyAll(); // Despertar a C y D
            System.out.println("-> TERMINÓ: B");
        }

        public synchronized void ejecutarC() throws InterruptedException {
            // 1. Esperar
            while (!b_done) {
                wait();
            }

            // 2. Trabajar (Dibujar)
            System.out.println("Ejecutando C (depende de B)...");
            g.setColor(Color.RED);
            gui.drawArrow(200, 120, 200, 180, g); // B -> C
            g.setColor(Color.BLACK);
            g.drawString("C", 195, 215);
            g.drawOval(180, 180, 40, 40);

            Thread.sleep(500);

            // 3. Señalizar
            c_done = true;
            notifyAll(); // Despertar a D y E
            System.out.println("-> TERMINÓ: C");
        }

        public synchronized void ejecutarE() throws InterruptedException {
            // 1. Esperar
            while (!a_done || !c_done) {
                wait();
            }

            // 2. Trabajar (Dibujar)
            System.out.println("Ejecutando E (depende de A, C)...");
            g.setColor(Color.RED);
            gui.drawArrow(70, 220, 180, 300, g); // A -> E
            gui.drawArrow(200, 220, 200, 280, g); // C -> E
            g.setColor(Color.BLACK);
            g.drawString("E", 195, 315);
            g.drawOval(180, 280, 40, 40);

            Thread.sleep(500);

            // 3. Señalizar
            e_done = true;
            notifyAll(); // Despertar a D
            System.out.println("-> TERMINÓ: E");
        }

        public synchronized void ejecutarD() throws InterruptedException {
            // 1. Esperar
            while (!b_done || !c_done || !e_done) {
                wait();
            }

            // 2. Trabajar (Dibujar)
            System.out.println("Ejecutando D (depende de B, C, E)...");
            g.setColor(Color.RED);
            gui.drawArrow(220, 100, 330, 190, g); // B -> D
            gui.drawArrow(220, 200, 330, 200, g); // C -> D
            gui.drawArrow(220, 300, 330, 210, g); // E -> D
            g.setColor(Color.BLACK);
            g.drawString("D", 345, 215);
            g.drawOval(330, 180, 40, 40);

            Thread.sleep(500);

            // 3. Señalizar
            d_done = true;
            notifyAll(); // Despertar a F y G
            System.out.println("-> TERMINÓ: D");
        }

        public synchronized void ejecutarF() throws InterruptedException {
            // 1. Esperar
            while (!d_done) {
                wait();
            }

            // 2. Trabajar
            System.out.println("Ejecutando F (depende de D)...");
            g.setColor(Color.RED);
            gui.drawArrow(370, 220, 480, 300, g); // D -> F
            g.setColor(Color.BLACK);
            g.drawString("F", 495, 315);
            g.drawOval(480, 280, 40, 40);

            Thread.sleep(500);

            // 3. Señalizar
            f_done = true;
            notifyAll(); // Despertar a H
            System.out.println("-> TERMINÓ: F");
        }

        public synchronized void ejecutarG() throws InterruptedException {
            // 1. Esperar
            while (!d_done) {
                wait();
            }

            // 2. Trabajar
            System.out.println("Ejecutando G (depende de D)...");
            g.setColor(Color.RED);
            gui.drawArrow(370, 200, 480, 110, g); // D -> G
            g.setColor(Color.BLACK);
            g.drawString("G", 495, 115);
            g.drawOval(480, 80, 40, 40);

            Thread.sleep(500);

            // 3. Señalizar
            g_done = true;
            notifyAll(); // Despertar a H
            System.out.println("-> TERMINÓ: G");
        }

        public synchronized void ejecutarH() throws InterruptedException {
            // 1. Esperar
            while (!f_done || !g_done) {
                wait();
            }

            // 2. Trabajar
            System.out.println("Ejecutando H (depende de G, F)...");
            g.setColor(Color.RED);
            gui.drawArrow(520, 100, 630, 190, g); // G -> H
            gui.drawArrow(520, 300, 630, 210, g); // F -> H
            g.setColor(Color.BLACK);
            g.drawString("H", 645, 215);
            g.drawOval(630, 180, 40, 40);

            // 3. Señalizar (Nadie depende de H)
            System.out.println("-> TERMINÓ: H");
            System.out.println("\n=== GRAFO COMPLETADO ===");
        }
    }
    // --- Fin de la Clase Monitor ---


    // --- Constructor del JFrame ---
    public GrafoAH_GUI_Primitivas() {
        this.setTitle("Grafo A-H (Embotelladora.Primitivas)");
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        this.setMinimumSize(new Dimension(850, 450));
        this.setResizable(false);
        this.setLayout(null);
        this.getContentPane().setBackground(Color.WHITE);
    }

    // --- Método drawArrow ---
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
        System.out.println("=== Iniciando Grafo A-H con GUI (Embotelladora.Primitivas) ===");

        GrafoAH_GUI_Primitivas gui = new GrafoAH_GUI_Primitivas();
        gui.setVisible(true);

        try {
            Thread.sleep(200);
        } catch (InterruptedException ex) {}

        Graphics g = gui.getGraphics();
        g.setFont(new Font("Arial", Font.BOLD, 14));

        // Inicializar el Monitor con los gráficos
        monitor = new MonitorGrafo(g, gui);

        // Iniciar los 8 procesos (hilos)
        // Ahora solo necesitan pasar el monitor
        new Thread(new ProcesoA(monitor)).start();
        new Thread(new ProcesoB(monitor)).start();
        new Thread(new ProcesoC(monitor)).start();
        new Thread(new ProcesoD(monitor)).start();
        new Thread(new ProcesoE(monitor)).start();
        new Thread(new ProcesoF(monitor)).start();
        new Thread(new ProcesoG(monitor)).start();
        new Thread(new ProcesoH(monitor)).start();
    }
}

// --- Clases de Hilos (Wrappers con Runnable) ---

class ProcesoA implements Runnable {
    private final GrafoAH_GUI_Primitivas.MonitorGrafo monitor;
    ProcesoA(GrafoAH_GUI_Primitivas.MonitorGrafo m) { this.monitor = m; }
    public void run() {
        try { monitor.ejecutarA(); } catch (InterruptedException e) {}
    }
}

class ProcesoB implements Runnable {
    private final GrafoAH_GUI_Primitivas.MonitorGrafo monitor;
    ProcesoB(GrafoAH_GUI_Primitivas.MonitorGrafo m) { this.monitor = m; }
    public void run() {
        try { monitor.ejecutarB(); } catch (InterruptedException e) {}
    }
}

class ProcesoC implements Runnable {
    private final GrafoAH_GUI_Primitivas.MonitorGrafo monitor;
    ProcesoC(GrafoAH_GUI_Primitivas.MonitorGrafo m) { this.monitor = m; }
    public void run() {
        try { monitor.ejecutarC(); } catch (InterruptedException e) {}
    }
}

class ProcesoE implements Runnable {
    private final GrafoAH_GUI_Primitivas.MonitorGrafo monitor;
    ProcesoE(GrafoAH_GUI_Primitivas.MonitorGrafo m) { this.monitor = m; }
    public void run() {
        try { monitor.ejecutarE(); } catch (InterruptedException e) {}
    }
}

class ProcesoD implements Runnable {
    private final GrafoAH_GUI_Primitivas.MonitorGrafo monitor;
    ProcesoD(GrafoAH_GUI_Primitivas.MonitorGrafo m) { this.monitor = m; }
    public void run() {
        try { monitor.ejecutarD(); } catch (InterruptedException e) {}
    }
}

class ProcesoF implements Runnable {
    private final GrafoAH_GUI_Primitivas.MonitorGrafo monitor;
    ProcesoF(GrafoAH_GUI_Primitivas.MonitorGrafo m) { this.monitor = m; }
    public void run() {
        try { monitor.ejecutarF(); } catch (InterruptedException e) {}
    }
}

class ProcesoG implements Runnable {
    private final GrafoAH_GUI_Primitivas.MonitorGrafo monitor;
    ProcesoG(GrafoAH_GUI_Primitivas.MonitorGrafo m) { this.monitor = m; }
    public void run() {
        try { monitor.ejecutarG(); } catch (InterruptedException e) {}
    }
}

class ProcesoH implements Runnable {
    private final GrafoAH_GUI_Primitivas.MonitorGrafo monitor;
    ProcesoH(GrafoAH_GUI_Primitivas.MonitorGrafo m) { this.monitor = m; }
    public void run() {
        try { monitor.ejecutarH(); } catch (InterruptedException e) {}
    }
}
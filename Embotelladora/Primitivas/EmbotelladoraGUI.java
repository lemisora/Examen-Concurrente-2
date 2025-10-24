package Embotelladora.Primitivas;

import javax.swing.*;
import java.awt.*;

public class EmbotelladoraGUI extends JFrame {

    // Etiquetas para contadores
    private final JLabel lblCola = new JLabel("0");
    private final JLabel lblNaranja = new JLabel("0");
    private final JLabel lblLimon = new JLabel("0");
    private final JLabel lblUva = new JLabel("0");
    private final JLabel lblCajas = new JLabel("0");
    private final JTextArea logArea = new JTextArea();

    private final JButton btnPausar = new JButton("Pausar");
    private final JButton btnReanudar = new JButton("Reanudar");

    public EmbotelladoraGUI() {
        setTitle("Embotelladora");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLayout(new BorderLayout(10, 10));

        // Panel de Inventario
        JPanel pnlInventario = new JPanel(new GridLayout(5, 2, 5, 5));
        pnlInventario.setBorder(BorderFactory.createTitledBorder("Almacén"));
        pnlInventario.add(new JLabel("Cola:"));
        pnlInventario.add(lblCola);
        pnlInventario.add(new JLabel("Naranja:"));
        pnlInventario.add(lblNaranja);
        pnlInventario.add(new JLabel("Limón:"));
        pnlInventario.add(lblLimon);
        pnlInventario.add(new JLabel("Uva:"));
        pnlInventario.add(lblUva);

        // Panel de Cajas
        JPanel pnlCajas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlCajas.add(new JLabel("Cajas Completas:"));
        lblCajas.setFont(lblCajas.getFont().deriveFont(Font.BOLD, 16f));
        pnlCajas.add(lblCajas);

        JPanel pnlNorte = new JPanel(new BorderLayout());
        pnlNorte.add(pnlInventario, BorderLayout.CENTER);
        pnlNorte.add(pnlCajas, BorderLayout.SOUTH);

        add(pnlNorte, BorderLayout.NORTH);

        // Área de Log
        logArea.setEditable(false);
        JScrollPane scrollLog = new JScrollPane(logArea);
        scrollLog.setBorder(BorderFactory.createTitledBorder("Log de Producción"));
        add(scrollLog, BorderLayout.CENTER);

        JPanel pnlControles = new JPanel(new FlowLayout());
        pnlControles.add(btnPausar);
        pnlControles.add(btnReanudar);

        // Estado inicial de los botones
        btnReanudar.setEnabled(false);

        add(pnlControles, BorderLayout.SOUTH); // Añadir al final
        setLocationRelativeTo(null);
    }

    // Métodos para ser llamados desde otros hilos
    public void actualizarInventario(Sabor sabor, int cantidad) {
        switch (sabor) {
            case COLA: lblCola.setText(String.valueOf(cantidad)); break;
            case NARANJA: lblNaranja.setText(String.valueOf(cantidad)); break;
            case LIMON: lblLimon.setText(String.valueOf(cantidad)); break;
            case UVA: lblUva.setText(String.valueOf(cantidad)); break;
        }
    }

    public void actualizarCajas(int cantidad) {
        lblCajas.setText(String.valueOf(cantidad));
    }

    public void log(String mensaje) {
        logArea.append(mensaje + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength()); // Auto-scroll
    }

    // --- Main ---
    public static void main(String[] args) {
        // Asegura que la GUI se cree en el Hilo de Despacho de Eventos (EDT)
        SwingUtilities.invokeLater(() -> {
            EmbotelladoraGUI gui = new EmbotelladoraGUI();
            gui.setVisible(true);

            // Crear el monitor
            AlmacenMonitor almacen = new AlmacenMonitor(gui);

            gui.btnPausar.addActionListener(e -> {
                almacen.pausar();
                gui.btnPausar.setEnabled(false);
                gui.btnReanudar.setEnabled(true);
            });

            gui.btnReanudar.addActionListener(e -> {
                almacen.reanudar();
                gui.btnPausar.setEnabled(true);
                gui.btnReanudar.setEnabled(false);
            });

            // Crear hilos
            new Empaquetador(almacen).start();

            // Crear 5 líneas de producción (Productores)
            for (int i = 1; i <= 5; i++) {
                new Productor(almacen, "Productor-" + i).start();
            }
        });
    }
}
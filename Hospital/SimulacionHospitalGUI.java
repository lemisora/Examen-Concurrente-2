package Hospital;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedList; // Usaremos LinkedList como nuestra cola interna
import java.util.Queue;     // Interfaz de la cola
import java.util.concurrent.TimeUnit; // Para simular el tiempo

/**
 * Interfaz de Callbacks para desacoplar la lógica de la simulación de la GUI.
 */
interface HospitalUI {
    void log(String message);
    void setNurseStatus(String status, String patientId);
    void setDoctorStatus(String status, String patientId);
    void addPatientToReceptionQueue(String patientId);
    void removePatientFromReceptionQueue(String patientId);
    void addPatientToDoctorQueue(String patientId);
    void removePatientFromDoctorQueue(String patientId);
}

/**
 * * Implementación de una cola bloqueante y segura para hilos (thread-safe)
 */
class SharedQueue {
    
    private final Queue<Paciente> queue = new LinkedList<>();
    private final int capacity; // Capacidad máxima de la cola

    /**
     * Constructor para una cola con capacidad limitada.
     */
    public SharedQueue(int capacity) {
        this.capacity = capacity;
    }

    /**
     * Constructor para una cola "ilimitada" (capacidad máxima de un entero).
     */
    public SharedQueue() {
        this(Integer.MAX_VALUE);
    }

    /**
     * Método del Productor: Añade un paciente a la cola.
     * Se bloquea si la cola está llena.
     */
    public synchronized void put(Paciente paciente) throws InterruptedException {
        // 'while' es crucial aquí para proteger contra "despertares espurios"
        // Espera MIENTRAS la cola esté llena
        while (queue.size() == capacity) {
            //System.out.println("Cola de espera llena... " + Thread.currentThread().getName() + " esperando.");
            wait(); // Libera el bloqueo 'synchronized' y se pone a dormir
        }
        
        // Cuando despierta y la cola ya NO está llena:
        queue.add(paciente);
        
        // Notifica a TODOS los hilos que están esperando en este monitor (this).
        // Esto despertará a cualquier consumidor (Medico) que esté esperando.
        notifyAll(); 
    }

    /**
     * Método del Consumidor: Saca un paciente de la cola.
     * Se bloquea si la cola está vacía.
     */
    public synchronized Paciente take() throws InterruptedException {
        // Espera MIENTRAS la cola esté vacía
        while (queue.isEmpty()) {
            //System.out.println("Cola de espera vacía... " + Thread.currentThread().getName() + " esperando.");
            wait(); // Libera el bloqueo 'synchronized' y se pone a dormir
        }

        // Cuando despierta y la cola ya NO está vacía:
        Paciente paciente = queue.poll();

        // Notifica a TODOS los hilos que están esperando.
        // Esto despertará a cualquier productor (Enfermera) que esté esperando
        // por espacio libre en la cola.
        notifyAll();
        
        return paciente;
    }
}


/**
 * Clase principal que construye la GUI y lanza la simulación.
 */
public class SimulacionHospitalGUI extends JFrame implements HospitalUI {

    // --- Componentes de la GUI ---
    private JList<String> receptionList;
    private JList<String> doctorQueueList;
    private DefaultListModel<String> receptionListModel;
    private DefaultListModel<String> doctorQueueListModel;
    private JTextArea logArea;
    private JLabel nurseStatusLabel;
    private JLabel doctorStatusLabel;

    // --- Recursos Compartidos de Concurrencia ---
    // ¡AQUÍ ESTÁ EL CAMBIO!
    // Usamos nuestra propia clase 'SharedQueue' en lugar de 'BlockingQueue'
    private SharedQueue salaRecepcion;
    private SharedQueue salaEsperaMedico;

    public SimulacionHospitalGUI() {
        // --- Configuración de la Ventana Principal ---
        setTitle("Simulación de Atención Hospitalaria");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- Inicialización de Modelos y Colas ---
        receptionListModel = new DefaultListModel<>();
        doctorQueueListModel = new DefaultListModel<>();

        // Creamos nuestras colas personalizadas.
        salaRecepcion = new SharedQueue(); // Cola de recepción "ilimitada"
        salaEsperaMedico = new SharedQueue(5); // Sala de espera con 5 sillas

        // --- Construir la GUI ---
        buildGUI();

        // --- Iniciar Simulación ---
        startSimulation();
    }
    
    private void buildGUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        add(mainPanel, BorderLayout.CENTER);
        JPanel topPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        mainPanel.add(topPanel, BorderLayout.CENTER);
        topPanel.add(createStatusPanel("Recepción (Enfermera)", nurseStatusLabel = createStatusLabel(), receptionList = new JList<>(receptionListModel)));
        topPanel.add(createStatusPanel("Consultorio (Médico)", doctorStatusLabel = createStatusLabel(), doctorQueueList = new JList<>(doctorQueueListModel)));
        logArea = new JTextArea(15, 80);
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane logScrollPane = new JScrollPane(logArea);
        logScrollPane.setBorder(BorderFactory.createTitledBorder("Registro de Eventos"));
        mainPanel.add(logScrollPane, BorderLayout.SOUTH);
    }
    private JPanel createStatusPanel(String title, JLabel statusLabel, JList<String> list) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(new Color(240, 248, 255));
        panel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), title, TitledBorder.CENTER, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 16), new Color(70, 130, 180)));
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        statusPanel.setOpaque(false);
        statusPanel.add(statusLabel);
        panel.add(statusPanel, BorderLayout.NORTH);
        list.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(list);
        scrollPane.setBorder(BorderFactory.createLoweredBevelBorder());
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    private JLabel createStatusLabel() {
        JLabel label = new JLabel();
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    /**
     * Lanza los hilos de la simulación
     */
    private void startSimulation() {
        // Los constructores de los hilos ahora reciben nuestra SharedQueue
        Enfermera enfermera = new Enfermera(salaRecepcion, salaEsperaMedico, this);
        Thread hiloEnfermera = new Thread(enfermera, "Enfermera");

        Medico medico = new Medico(salaEsperaMedico, this);
        Thread hiloMedico = new Thread(medico, "Medico");
        
        PacienteGenerator generator = new PacienteGenerator(salaRecepcion, this, 15);
        Thread hiloGenerator = new Thread(generator, "Generator");
        
        // Iniciar todos los hilos
        hiloEnfermera.start();
        hiloMedico.start();
        hiloGenerator.start();
    }

    // --- Implementación de los Métodos de la Interfaz HospitalUI ---
    @Override public void log(String message) { SwingUtilities.invokeLater(() -> { logArea.append(message + "\n"); logArea.setCaretPosition(logArea.getDocument().getLength()); }); }
    @Override public void setNurseStatus(String status, String patientId) { SwingUtilities.invokeLater(() -> { String text; if (status.equals("Libre")) { text = "<html>ESTADO: <b style='color:rgb(0,153,51);'>LIBRE</b></html>"; } else { text = "<html>ESTADO: <b style='color:rgb(204,0,0);'>OCUPADA</b> (Atendiendo a " + patientId + ")</html>"; } nurseStatusLabel.setText(text); }); }
    @Override public void setDoctorStatus(String status, String patientId) { SwingUtilities.invokeLater(() -> { String text; if (status.equals("Libre")) { text = "<html>ESTADO: <b style='color:rgb(0,153,51);'>LIBRE</b></html>"; } else { text = "<html>ESTADO: <b style='color:rgb(204,0,0);'>OCUPADO</b> (Atendiendo a " + patientId + ")</html>"; } doctorStatusLabel.setText(text); }); }
    @Override public void addPatientToReceptionQueue(String patientId) { SwingUtilities.invokeLater(() -> receptionListModel.addElement(patientId)); }
    @Override public void removePatientFromReceptionQueue(String patientId) { SwingUtilities.invokeLater(() -> receptionListModel.removeElement(patientId)); }
    @Override public void addPatientToDoctorQueue(String patientId) { SwingUtilities.invokeLater(() -> doctorQueueListModel.addElement(patientId)); }
    @Override public void removePatientFromDoctorQueue(String patientId) { SwingUtilities.invokeLater(() -> doctorQueueListModel.removeElement(patientId)); }


    // --- Main ---
    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) { }

        // Iniciar la GUI en el Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            new SimulacionHospitalGUI().setVisible(true);
        });
    }
}


// --- CLASES DE LÓGICA DE SIMULACIÓN ---
class Paciente {
    private final int id;
    public Paciente(int id) { this.id = id; }
    public int getId() { return id; }
    @Override public String toString() { return "Paciente " + id; }
}

/**
 * Hilo que simula la llegada de pacientes al hospital.
 */
class PacienteGenerator implements Runnable {
    private final SharedQueue salaRecepcion; // <-- Cambio aquí
    private final HospitalUI ui;
    private final int totalPacientes;

    public PacienteGenerator(SharedQueue salaRecepcion, HospitalUI ui, int totalPacientes) { // <-- Cambio aquí
        this.salaRecepcion = salaRecepcion;
        this.ui = ui;
        this.totalPacientes = totalPacientes;
    }

    @Override
    public void run() {
        // wait() lanza InterruptedException, así que debemos manejarla.
        try {
            ui.log("--- 🏥 El hospital abre. ---");
            ui.setNurseStatus("Libre", "");
            ui.setDoctorStatus("Libre", "");
            
            for (int i = 1; i <= totalPacientes; i++) {
                Paciente p = new Paciente(i);
                ui.log("==> 👨‍👩‍👧‍👦 " + p + " llega al hospital y va a recepción.");
                
                ui.addPatientToReceptionQueue(p.toString());
                salaRecepcion.put(p); // <-- Llama a nuestro 'put' sincronizado
                
                Thread.sleep(TimeUnit.SECONDS.toMillis(1 + (long) (Math.random() * 2)));
            }
            
            ui.log("--- 🕗 Ya no se aceptan más pacientes hoy. ---");

            salaRecepcion.put(new Paciente(-1)); 

        } catch (InterruptedException e) {
            ui.log("El generador de pacientes fue interrumpido.");
            Thread.currentThread().interrupt();
        }
    }
}

/**
 * Tarea de la Enfermera
 */
class Enfermera implements Runnable {
    private final SharedQueue salaRecepcion;
    private final SharedQueue salaEsperaMedico;
    private final HospitalUI ui; 

    public Enfermera(SharedQueue salaRecepcion, SharedQueue salaEsperaMedico, HospitalUI ui) { // <-- Cambio aquí
        this.salaRecepcion = salaRecepcion;
        this.salaEsperaMedico = salaEsperaMedico;
        this.ui = ui;
    }

    @Override
    public void run() {

        try {
            while (true) {
                // 1. Espera a que llegue un paciente
                Paciente paciente = salaRecepcion.take();

                // 2. Checar señal de fin
                if (paciente.getId() == -1) {
                    ui.log("Enfermera 👩‍⚕️: Terminé mi turno.");
                    salaEsperaMedico.put(paciente); // Pasa la señal al médico
                    break; 
                }
                
                String pId = paciente.toString();

                // 3. Actualiza GUI
                ui.removePatientFromReceptionQueue(pId);
                ui.setNurseStatus("Ocupada", pId);
                ui.log("Enfermera 👩‍⚕️: Registrando y tomando signos de " + pId);

                // 4. Simula trabajo
                Thread.sleep(TimeUnit.SECONDS.toMillis(2 + (long) (Math.random() * 2)));

                // 5. Pone al paciente en la cola del médico
                ui.log("Enfermera 👩‍⚕️: " + pId + " pasa a la sala de espera del médico.");
                ui.setNurseStatus("Libre", "");
                ui.addPatientToDoctorQueue(pId);
                salaEsperaMedico.put(paciente); // <-- Llama a nuestro 'put' sincronizado
            }
        } catch (InterruptedException e) {
            ui.log("¡El turno de la enfermera fue interrumpido!");
            Thread.currentThread().interrupt();
        }
    }
}

/**
 * Tarea del Médico
 */
class Medico implements Runnable {
    private final SharedQueue salaEsperaMedico;
    private final HospitalUI ui; 

    public Medico(SharedQueue salaEsperaMedico, HospitalUI ui) {
        this.salaEsperaMedico = salaEsperaMedico;
        this.ui = ui;
    }

    @Override
    public void run() {

        try {
            while (true) {
                // 1. Espera a que haya un paciente
                Paciente paciente = salaEsperaMedico.take();

                // 2. Checar señal de fin
                if (paciente.getId() == -1) {
                    ui.log("Médico 👨‍⚕️: Terminé mi turno. El hospital cierra.");
                    break;
                }

                String pId = paciente.toString();

                // 3. Actualiza GUI
                ui.removePatientFromDoctorQueue(pId);
                ui.setDoctorStatus("Ocupado", pId);
                ui.log(">>> 👨‍⚕️ Médico: Atendiendo a " + pId + " (en consultorio).");

                // 4. Simula consulta
                Thread.sleep(TimeUnit.SECONDS.toMillis(4 + (long) (Math.random() * 3)));
                
                // 5. Finaliza consulta
                ui.log("<<< 👨‍⚕️ Médico: " + pId + " ha sido atendido y se retira.");
                ui.setDoctorStatus("Libre", "");
            }
        } catch (InterruptedException e) {
            ui.log("¡La consulta del médico fue interrumpida!");
            Thread.currentThread().interrupt();
        }
    }
}
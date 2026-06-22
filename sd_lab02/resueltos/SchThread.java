import javax.swing.*;
import java.awt.*;

public class SchThread extends JFrame {
    private Contar hiloAlto, hiloBajo;
    private JLabel labelStatus;
    private JButton btnIniciar;

    public SchThread() {
        setTitle("Carrera de Prioridades");
        setSize(450, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));

        labelStatus = new JLabel("Presiona Iniciar para la carrera", JLabel.CENTER);
        labelStatus.setFont(new Font("Monospaced", Font.BOLD, 16));

        btnIniciar = new JButton("Iniciar Carrera");
        btnIniciar.addActionListener(e -> iniciarSimulacion());

        getContentPane().add(labelStatus);
        getContentPane().add(btnIniciar);
        setLocationRelativeTo(null);
    }

    private void iniciarSimulacion() {
        btnIniciar.setEnabled(false);

        hiloBajo = new Contar(200, "Bajo");
        hiloBajo.setPriority(Thread.MIN_PRIORITY);

        hiloAlto = new Contar(0, "Alto");
        hiloAlto.setPriority(Thread.MAX_PRIORITY);

        hiloBajo.start();
        hiloAlto.start();

        Timer timerUI = new Timer(30, null);
        timerUI.addActionListener(e -> {
            labelStatus.setText("<html>Bajo: " + hiloBajo.getContar() +
                    "<br>Alto: " + hiloAlto.getContar() + "</html>");

            if (hiloAlto.getContar() >= hiloBajo.getContar()) {
                hiloBajo.detener();
                hiloAlto.detener();
                timerUI.stop();
                btnIniciar.setEnabled(true);
                labelStatus.setText("ALCANZADO! Final en: " + hiloAlto.getContar());
            }
        });
        timerUI.start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SchThread().setVisible(true));
    }
}

class Contar extends Thread {
    private int contador;
    private volatile boolean corriendo = true;

    public Contar(int inicio, String nombre) {
        this.contador = inicio;
        this.setName(nombre);
    }

    public int getContar() {
        return contador;
    }

    public void detener() {
        corriendo = false;
    }

    @Override
    public void run() {
        while (corriendo) {
            double d = 0;
            for (int i = 0; i < 10000; i++) {
                d = Math.atan(Math.sqrt(i));
            }
            
            contador++;
        }
    }
}
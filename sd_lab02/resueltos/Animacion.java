import java.awt.*;
import java.applet.Applet;
import java.awt.event.*; // Para poder cerrar la ventana

public class Animacion extends Applet implements Runnable {
    Image imagenes[];
    MediaTracker tracker;
    int indice = 0;
    Thread animacion;
    int maxAncho, maxAlto;
    Image offScrImage; 
    Graphics offScrGC;
    boolean cargado = false;

    public void init() {
        tracker = new MediaTracker(this);
        maxAncho = 100;
        maxAlto = 100;
        imagenes = new Image[36];

        // Intentamos crear el buffer
        try {
            offScrImage = createImage(maxAncho, maxAlto);
            if (offScrImage != null) {
                offScrGC = offScrImage.getGraphics();
                offScrGC.setColor(Color.lightGray);
                offScrGC.fillRect(0, 0, maxAncho, maxAlto);
            }
            resize(maxAncho, maxAlto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Carga de imágenes corregida para evitar el NullPointerException
        for (int i = 0; i < 36; i++) {
            String fichero = "Tierra" + (i + 1) + ".gif";
            
            // Si getDocumentBase es null (porque no hay navegador), usamos Toolkit
            if (getDocumentBase() != null) {
                imagenes[i] = getImage(getDocumentBase(), fichero);
            } else {
                imagenes[i] = Toolkit.getDefaultToolkit().getImage(fichero);
            }
            
            tracker.addImage(imagenes[i], i);
        }

        try {
            tracker.waitForAll();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        cargado = true;
    }

    public void paint(Graphics g) {
        // Inicialización de emergencia si offScrImage es null
        if (offScrImage == null) {
            offScrImage = createImage(maxAncho, maxAlto);
            if (offScrImage != null) offScrGC = offScrImage.getGraphics();
        }
        
        if (cargado && offScrImage != null) {
            g.drawImage(offScrImage, 0, 0, this);
        }
    }

    public void start() {
        animacion = new Thread(this);
        animacion.start();
    }

    public void run() {
        Thread thActual = Thread.currentThread();
        while (animacion != null && animacion == thActual) {
            if (cargado && offScrGC != null && tracker.checkID(indice)) {
                offScrGC.setColor(Color.lightGray);
                offScrGC.fillRect(0, 0, maxAncho, maxAlto);
                offScrGC.drawImage(imagenes[indice], 0, 0, this);
                indice++;
                if (indice >= imagenes.length) indice = 0;
            }
            try {
                Thread.sleep(200); // Antes decía .sep()
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            repaint();
        }
    }

    // USAMOS java.awt.Frame EN LUGAR DE javax.swing.JFrame
    public static void main(String[] args) {
        Frame ventana = new Frame("Laboratorio 2 - AWT Puro");
        Animacion applet = new Animacion();

        ventana.add(applet);
        ventana.setSize(120, 140);
        
        // En AWT, las ventanas no se cierran solas, hay que añadir este código:
        ventana.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });

        ventana.setVisible(true);

        // Disparamos el ciclo de vida manual
        applet.init();
        applet.start();
    }
}
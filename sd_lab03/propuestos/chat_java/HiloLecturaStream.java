// HiloLecturaStream.java

public class HiloLecturaStream implements Runnable {

    VentanaChat padre;

    public HiloLecturaStream(VentanaChat padre) {
        this.padre = padre;
    }

    public void run() {
        while (true) {
            if (padre.conexion == null) break;

            Mensj msg = padre.conexion.recibeMensaje();
            if (msg == null) continue;

            if (msg.comando.equals("Desconectar")) {
                padre.agregarMensajeSistema("✗ Un usuario se ha desconectado");
                break;
            }

            // El texto viene como "NombreUsuario|mensaje"
            String[] partes = msg.texto.split("\\|", 2);
            if (partes.length == 2) {
                String remitente = partes[0];
                String texto     = partes[1];
                // No mostrar los propios mensajes (ya se muestran al enviar)
                if (!remitente.equals(padre.nombreUsuario)) {
                    padre.mostrarMensajeRecibido(remitente, texto);
                }
            }
        }
    }
}
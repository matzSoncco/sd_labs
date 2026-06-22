import java.net.*;
import java.io.*;

public class Conex {
    private static final String IP_GRUPO   = "224.0.0.1";
    private static final int    BUFFER_MAX = 65507;

    MulticastSocket socket = null;
    InetAddress grupo  = null;
    int puerto;
    boolean correcto = false;

    public Conex(int puerto) {
        this.puerto = puerto;
        try {
            grupo  = InetAddress.getByName(IP_GRUPO);
            socket = new MulticastSocket(puerto);
            socket.joinGroup(grupo);
            correcto = true;
            System.out.println("Conex: Unido al grupo " + IP_GRUPO + ":" + puerto);
        } catch (IOException e) {
            System.err.println("Error creando MulticastSocket: " + e);
        }
    }

    public void enviaMensaje(Mensj mensajeAEnviar) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(baos);
            oos.writeObject(mensajeAEnviar);
            oos.flush();
            byte[] datos = baos.toByteArray();
            DatagramPacket paquete = new DatagramPacket(datos, datos.length, grupo, puerto);
            socket.send(paquete);
        } catch (IOException e) {
            System.err.println("Error enviando mensaje: " + e);
        }
    }

    public Mensj recibeMensaje() {
        try {
            byte[] buffer = new byte[BUFFER_MAX];
            DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);
            socket.receive(paquete);
            ByteArrayInputStream bais = new ByteArrayInputStream(paquete.getData(), 0, paquete.getLength());
            ObjectInputStream ois = new ObjectInputStream(bais);
            return (Mensj) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error recibiendo mensaje: " + e);
            return null;
        }
    }

    public void cerrar() {
        try {
            if (socket != null) {
                socket.leaveGroup(grupo);
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("Error cerrando socket: " + e);
        }
    }
}
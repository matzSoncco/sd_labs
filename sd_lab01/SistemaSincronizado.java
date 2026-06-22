import java.util.*;

/**
 * Representa un nodo dentro del sistema distribuido.
 * Cada nodo mantiene un reloj físico (para algoritmos de sincronización externa/interna)
 * y un reloj lógico (para el algoritmo de Lamport).
 */
class Nodo {
    /** Identificador del nodo. */
    String nombre;
    
    /** Tiempo del reloj físico, utilizado en los algoritmos de Berkeley y Cristian. */
    int relojFisico;
    
    /** Tiempo del reloj lógico, utilizado en el algoritmo de Lamport. */
    int relojLogico;

    /**
     * Constructor que inicializa un nodo con su nombre y un tiempo físico inicial.
     * El reloj lógico se inicializa en 0.
     *
     * @param nombre        Identificador del nodo.
     * @param tiempoInicial Valor inicial del reloj físico.
     */
    Nodo(String nombre, int tiempoInicial) {
        this.nombre = nombre;
        this.relojFisico = tiempoInicial;
        this.relojLogico = 0;
    }

    /** Imprime por consola el estado actual de los relojes del nodo. */
    void imprimirEstado() {
        System.out.println(nombre + " -> [Fisico: " + relojFisico + " | Logico: " + relojLogico + "]");
    }
}

/**
 * Clase principal que demuestra tres algoritmos de sincronización en sistemas distribuidos:
 * Algoritmo de Cristian (sincronización externa con un servidor UTC)
 * Algoritmo de Berkeley (sincronización interna dentro del clúster)
 * Algoritmo de Lamport (establecimiento de orden lógico mediante mensajes)
 */
public class SistemaSincronizado {

    /**
     * Método principal que ejecuta la simulación:
     * Crea tres nodos con tiempos físicos divergentes
     * Aplica el algoritmo de Cristian para sincronizar el maestro con un servidor UTC
     * Aplica el algoritmo de Berkeley para igualar los relojes físicos de todos los nodos
     * Simula el envío de un mensaje entre nodos para demostrar el algoritmo de Lamport
     * Muestra el estado final de los relojes
     *
     * @param args Argumentos de línea de comandos (no utilizados).
     */
    public static void main(String[] args) {
        // Creación de nodos con diferentes tiempos físicos (simulando deriva temporal)
        Nodo maestro = new Nodo("Maestro", 10);
        Nodo nodoA = new Nodo("Nodo_A", 14);
        Nodo nodoB = new Nodo("Nodo_B", 8);
        List<Nodo> cluster = Arrays.asList(maestro, nodoA, nodoB);

        System.out.println("=== ESTADO INICIAL (Con deriva) ===");
        cluster.forEach(Nodo::imprimirEstado);

        // -------------- ALGORITMO DE CRISTIAN (Sincronización externa) --------------
        System.out.println("\n--- Ejecutando Cristian (Sinc. Externa) ---");
        int tiempoServidorUTC = 20;          // Tiempo devuelto por el servidor externo
        int latenciaRed = 2;                 // RTT simulado (Round Trip Time)

        // Ajuste del maestro: T = T_server + (RTT/2)
        maestro.relojFisico = tiempoServidorUTC + (latenciaRed / 2);
        System.out.println("Maestro sincronizado con UTC. Nuevo tiempo: " + maestro.relojFisico);

        // -------------- ALGORITMO DE BERKELEY (Sincronización interna) --------------
        System.out.println("\n--- Ejecutando Berkeley (Sinc. Interna) ---");
        int sumaTiempos = 0;
        for (Nodo n : cluster) {
            sumaTiempos += n.relojFisico;
        }
        int promedioPrometido = sumaTiempos / cluster.size();
        System.out.println("Promedio del cluster calculado: " + promedioPrometido);

        // Ajuste de cada nodo hacia el promedio
        for (Nodo n : cluster) {
            int ajuste = promedioPrometido - n.relojFisico;
            n.relojFisico += ajuste;
            System.out.println(n.nombre + " ajustado por " + ajuste);
        }

        // -------------- ALGORITMO DE LAMPORT (Orden lógico) --------------
        System.out.println("\n--- Ejecutando Lamport (Evento de Mensajería) ---");

        // Evento interno en Nodo_A
        nodoA.relojLogico++;
        System.out.println("Nodo_A genera evento interno. T_Logico: " + nodoA.relojLogico);

        // Nodo_A envía un mensaje a Nodo_B, adjuntando su timestamp actual
        int tiempoEnviado = nodoA.relojLogico;
        System.out.println("Nodo_A envia mensaje a Nodo_B con Timestamp: " + tiempoEnviado);

        // Nodo_B recibe el mensaje y actualiza su reloj lógico: L = max(L_local, L_recibido) + 1
        nodoB.relojLogico = Math.max(nodoB.relojLogico, tiempoEnviado) + 1;
        System.out.println("Nodo_B recibe mensaje. Nuevo T_Logico: " + nodoB.relojLogico);

        System.out.println("\n=== ESTADO FINAL (Sincronizado y Ordenado) ===");
        cluster.forEach(Nodo::imprimirEstado);
    }
}
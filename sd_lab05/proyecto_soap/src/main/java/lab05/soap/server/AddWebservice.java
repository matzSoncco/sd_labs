package lab05.soap.server;

import javax.xml.ws.Endpoint;

public class AddWebservice {

    public static void main(String[] args) throws Exception {
        String url = "http://localhost:8080/addnumbers";

        System.out.println("==============================================");
        System.out.println("  LABORATORIO 05 - Servicio Web SOAP (JAX-WS)");
        System.out.println("==============================================");
        System.out.println("Publicando servicio en: " + url);

        Endpoint endpoint = Endpoint.publish(url, new AddNumbersImpl());

        System.out.println("Servicio publicado correctamente.");
        System.out.println("WSDL disponible en: " + url + "?wsdl");
        System.out.println("Para detener: presione Ctrl+C");
        System.out.println("----------------------------------------------");

        // Mantener vivo el servidor hasta Ctrl+C
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nDeteniendo servicio...");
            endpoint.stop();
            System.out.println("Servicio detenido.");
        }));

        Thread.currentThread().join();
    }
}

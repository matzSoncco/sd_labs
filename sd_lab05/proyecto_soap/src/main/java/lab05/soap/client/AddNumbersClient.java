package lab05.soap.client;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Cliente SOAP que envia mensajes HTTP manualmente (sin stubs generados).
 * Esto permite ejecutar el cliente sin necesitar wsimport previo.
 * El servidor debe estar corriendo antes de ejecutar este cliente.
 */
public class AddNumbersClient {

    private static final String ENDPOINT = "http://localhost:8080/addnumbers";
    private static final String NAMESPACE = "http://lab05.soap.server/";

    public static void main(String[] args) throws Exception {
        System.out.println("==============================================");
        System.out.println("  LABORATORIO 05 - Cliente SOAP (JAX-WS)");
        System.out.println("==============================================");

        // Caso 1: suma exitosa
        System.out.println("\n[CASO 1] Llamando addNumbers(10, 20)...");
        String respuesta1 = llamarSoap("addNumbers", 10, 20);
        System.out.println("Respuesta SOAP:\n" + respuesta1);
        System.out.println("Resultado extraido: " + extraerResultado(respuesta1, "resultado"));

        // Caso 2: suma exitosa distinta
        System.out.println("\n[CASO 2] Llamando addNumbers(100, 250)...");
        String respuesta2 = llamarSoap("addNumbers", 100, 250);
        System.out.println("Respuesta SOAP:\n" + respuesta2);
        System.out.println("Resultado extraido: " + extraerResultado(respuesta2, "resultado"));

        // Caso 3: numero negativo (debe lanzar SOAP Fault)
        System.out.println("\n[CASO 3] Llamando addNumbers(-10, 20) - debe devolver SOAP Fault...");
        String respuesta3 = llamarSoap("addNumbers", -10, 20);
        System.out.println("Respuesta SOAP:\n" + respuesta3);

        // Caso 4: multiplicacion
        System.out.println("\n[CASO 4] Llamando multiplicarNumeros(7, 8)...");
        String respuesta4 = llamarSoapMultiplicar(7, 8);
        System.out.println("Respuesta SOAP:\n" + respuesta4);
        System.out.println("Resultado extraido: " + extraerResultado(respuesta4, "resultado"));

        System.out.println("\n==============================================");
        System.out.println("  Pruebas finalizadas.");
        System.out.println("==============================================");
    }

    private static String llamarSoap(String operacion, int n1, int n2) throws Exception {
        // Los elementos hijo (numero1, numero2) son locales: sin prefijo de namespace
        String soapBody = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
            "<soapenv:Envelope " +
            "xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" " +
            "xmlns:lab=\"" + NAMESPACE + "\">" +
            "<soapenv:Header/>" +
            "<soapenv:Body>" +
            "<lab:" + operacion + ">" +
            "<numero1>" + n1 + "</numero1>" +
            "<numero2>" + n2 + "</numero2>" +
            "</lab:" + operacion + ">" +
            "</soapenv:Body>" +
            "</soapenv:Envelope>";

        return enviarPeticion(soapBody, NAMESPACE + operacion);
    }

    private static String llamarSoapMultiplicar(int n1, int n2) throws Exception {
        String soapBody = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
            "<soapenv:Envelope " +
            "xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" " +
            "xmlns:lab=\"" + NAMESPACE + "\">" +
            "<soapenv:Header/>" +
            "<soapenv:Body>" +
            "<lab:multiplicarNumeros>" +
            "<numero1>" + n1 + "</numero1>" +
            "<numero2>" + n2 + "</numero2>" +
            "</lab:multiplicarNumeros>" +
            "</soapenv:Body>" +
            "</soapenv:Envelope>";

        return enviarPeticion(soapBody, NAMESPACE + "multiplicarNumeros");
    }

    private static String enviarPeticion(String soapEnvelope, String soapAction) throws Exception {
        URL url = new URL(ENDPOINT);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "text/xml; charset=UTF-8");
        conn.setRequestProperty("SOAPAction", "\"" + soapAction + "\"");

        try (OutputStream os = conn.getOutputStream()) {
            os.write(soapEnvelope.getBytes(StandardCharsets.UTF_8));
        }

        int status = conn.getResponseCode();
        java.io.InputStream stream = conn.getErrorStream();
        if (stream == null) stream = conn.getInputStream();
        BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));

        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line).append("\n");
        }
        reader.close();
        return sb.toString();
    }

    private static String extraerResultado(String xml, String tag) {
        String open = "<" + tag + ">";
        String close = "</" + tag + ">";
        int start = xml.indexOf(open);
        int end = xml.indexOf(close);
        if (start == -1 || end == -1) return "(no encontrado en respuesta)";
        return xml.substring(start + open.length(), end);
    }
}

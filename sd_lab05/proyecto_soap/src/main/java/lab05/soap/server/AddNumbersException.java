package lab05.soap.server;

import javax.xml.ws.WebFault;

@WebFault(name = "AddNumbersException", targetNamespace = "http://lab05.soap.server/")
public class AddNumbersException extends Exception {
    private String detail;

    public AddNumbersException(String message, String detail) {
        super(message);
        this.detail = detail;
    }

    public String getDetail() {
        return detail;
    }

    // Requerido por JAX-WS para serializar el fault en el sobre SOAP
    public String getFaultInfo() {
        return detail;
    }
}

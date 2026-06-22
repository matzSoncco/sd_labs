package lab05.soap.server;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebResult;
import javax.jws.WebService;
import javax.jws.soap.SOAPBinding;

@WebService(
    serviceName  = "AddNumbersService",
    portName     = "AddNumbersPort",
    targetNamespace = "http://lab05.soap.server/"
)
@SOAPBinding(style = SOAPBinding.Style.DOCUMENT)
public class AddNumbersImpl {

    @WebMethod(operationName = "addNumbers")
    @WebResult(name = "resultado")
    public int addNumbers(
            @WebParam(name = "numero1") int number1,
            @WebParam(name = "numero2") int number2)
            throws AddNumbersException {

        System.out.printf("[SERVIDOR] Recibida peticion: addNumbers(%d, %d)%n", number1, number2);

        if (number1 < 0 || number2 < 0) {
            String msg = "No se pueden sumar numeros negativos: " + number1 + ", " + number2;
            System.out.println("[SERVIDOR] Error: " + msg);
            throw new AddNumbersException("Numero negativo", msg);
        }

        int resultado = number1 + number2;
        System.out.printf("[SERVIDOR] Resultado: %d%n", resultado);
        return resultado;
    }

    @WebMethod(operationName = "multiplicarNumeros")
    @WebResult(name = "resultado")
    public int multiplicarNumeros(
            @WebParam(name = "numero1") int number1,
            @WebParam(name = "numero2") int number2) {

        System.out.printf("[SERVIDOR] Recibida peticion: multiplicarNumeros(%d, %d)%n", number1, number2);
        int resultado = number1 * number2;
        System.out.printf("[SERVIDOR] Resultado: %d%n", resultado);
        return resultado;
    }
}

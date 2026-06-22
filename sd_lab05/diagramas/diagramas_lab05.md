# Laboratorio 05 — Diagramas (Mermaid)

Pegar cada bloque en https://mermaid.live para visualizar.

---

## 1. Diagrama de Arquitectura General

```mermaid
graph TB
    subgraph CLIENTES["Clientes"]
        C1["Cliente Java SOAP\nAddNumbersClient.java"]
        C2["Browser / curl\nREST Client"]
        C3["Postman / curl\nPOST /calcular"]
    end

    subgraph SERVIDOR_SOAP["Servidor SOAP — Java JAX-WS — puerto 8080"]
        SW["AddWebservice.java\nEndpoint.publish"]
        SI["AddNumbersImpl.java\nanotacion WebService"]
        WSDL[("WSDL generado\nauto por JAX-WS")]
        SW --> SI
        SW --> WSDL
    end

    subgraph SERVIDOR_REST["Servidor REST — Python Flask — puerto 5000"]
        FA["app.py"]
        R1["GET /sumar/n1/n2"]
        R2["GET /multiplicar/n1/n2"]
        R3["POST /calcular"]
        R4["GET /historial"]
        FA --> R1
        FA --> R2
        FA --> R3
        FA --> R4
    end

    C1 -->|SOAP XML sobre HTTP POST| SW
    C2 -->|HTTP GET con path params| FA
    C3 -->|HTTP POST con JSON body| FA

    style SERVIDOR_SOAP fill:#dae8fc,stroke:#6c8ebf
    style SERVIDOR_REST fill:#d5e8d4,stroke:#82b366
    style CLIENTES fill:#fff2cc,stroke:#d6b656
```

---

## 2. Diagrama de Secuencia — SOAP (caso exitoso y con error)

```mermaid
sequenceDiagram
    autonumber
    participant Cliente as AddNumbersClient
    participant JAX as JAX-WS Runtime
    participant Impl as AddNumbersImpl

    Note over Cliente,Impl: Caso 1 - Suma exitosa

    Cliente->>JAX: POST /addnumbers SOAP Envelope num1=10 num2=20
    JAX->>JAX: deserializa envelope extrae parametros
    JAX->>Impl: addNumbers(10, 20)
    Impl->>Impl: valida numeros positivos OK calcula 30
    Impl-->>JAX: return 30
    JAX->>JAX: serializa SOAP Response
    JAX-->>Cliente: HTTP 200 SOAP Envelope resultado 30

    Note over Cliente,Impl: Caso 2 - Numero negativo genera SOAP Fault

    Cliente->>JAX: POST /addnumbers SOAP Envelope num1=-10 num2=20
    JAX->>Impl: addNumbers(-10, 20)
    Impl->>Impl: valida numero negativo ERROR
    Impl-->>JAX: throws AddNumbersException
    JAX->>JAX: serializa SOAP Fault
    JAX-->>Cliente: HTTP 500 SOAP Fault faultstring Numero negativo
```

---

## 3. Diagrama de Secuencia — REST Flask (GET y POST)

```mermaid
sequenceDiagram
    autonumber
    participant C1 as Browser o curl
    participant C2 as curl POST
    participant Flask as Flask app.py 5000
    participant Hist as historial

    Note over C1,Hist: GET /sumar/10/20

    C1->>Flask: GET /sumar/10/20
    Flask->>Flask: sumar(10,20) valida positivos resultado=30
    Flask->>Hist: append operacion suma resultado 30
    Flask-->>C1: HTTP 200 JSON operacion suma resultado 30

    Note over C1,Hist: GET /sumar/-5/10 devuelve error

    C1->>Flask: GET /sumar/-5/10
    Flask->>Flask: valida numero negativo abort 400
    Flask-->>C1: HTTP 400 JSON error No se permiten negativos

    Note over C2,Hist: POST /calcular con JSON body

    C2->>Flask: POST /calcular body num1=7 num2=8 operacion=multiplicacion
    Flask->>Flask: calcular 7 por 8 igual 56
    Flask->>Hist: append operacion multiplicacion resultado 56
    Flask-->>C2: HTTP 200 JSON operacion multiplicacion resultado 56

    Note over C1,Hist: GET /historial

    C1->>Flask: GET /historial
    Flask->>Hist: consulta lista
    Hist-->>Flask: lista de operaciones
    Flask-->>C1: HTTP 200 JSON total 2 operaciones lista
```

---

## 4. Diagrama de Componentes — Proyecto SOAP Maven

```mermaid
graph LR
    subgraph proyecto_soap["proyecto_soap Maven"]
        POM["pom.xml\ndependencia jaxws-rt 2.3.7"]

        subgraph server["paquete lab05.soap.server"]
            AWS["AddWebservice.java\nmain Endpoint.publish"]
            AI["AddNumbersImpl.java\nanotacion WebService"]
            AE["AddNumbersException.java\nanotacion WebFault"]
            AWS --> AI
            AI --> AE
        end

        subgraph client["paquete lab05.soap.client"]
            AC["AddNumbersClient.java\nHttpURLConnection SOAP"]
        end

        POM --> AWS
        POM --> AC
    end

    JaxWS["JAX-WS RT\ncom.sun.xml.ws:jaxws-rt:2.3.7"]
    POM --> JaxWS
    AC -->|HTTP POST SOAP envelope| AWS
```

---

## 5. Diagrama de Componentes — Proyecto Flask REST

```mermaid
graph LR
    subgraph proyecto_rest["proyecto_rest_flask"]
        APP["app.py\nFlask app"]
        REQ["requirements.txt\nflask 3.0.3"]

        subgraph rutas["Rutas registradas"]
            R0["GET raiz"]
            R1["GET /hello/nombre"]
            R2["GET /sumar/n1/n2"]
            R3["GET /multiplicar/n1/n2"]
            R4["POST /calcular"]
            R5["GET /historial"]
        end

        APP --> R0
        APP --> R1
        APP --> R2
        APP --> R3
        APP --> R4
        APP --> R5
        REQ --> APP
    end

    Browser["Browser / curl / Postman"]
    Browser -->|HTTP GET o POST JSON| APP
```

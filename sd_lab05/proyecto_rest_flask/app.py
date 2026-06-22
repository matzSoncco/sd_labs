from flask import Flask, jsonify, request, abort

app = Flask(__name__)

# -------------------------------------------------------
# Laboratorio 05 - Servicio Web REST (equivalente SOAP)
# Basado en: https://github.com/matdoering/minimal-flask-example
# -------------------------------------------------------

# Datos en memoria para simular una "base de datos" de operaciones
historial = []


@app.route("/", methods=["GET"])
def index():
    return jsonify({
        "servicio": "Lab05 REST API",
        "endpoints": [
            "GET  /sumar/<num1>/<num2>",
            "GET  /multiplicar/<num1>/<num2>",
            "POST /calcular  (body: {num1, num2, operacion})",
            "GET  /historial",
            "GET  /hello/<nombre>",
        ]
    })


@app.route("/hello/<nombre>", methods=["GET"])
def hello(nombre):
    """Endpoint basico del minimal-flask-example."""
    return jsonify({"mensaje": f"Hola, {nombre}!"})


@app.route("/sumar/<int:num1>/<int:num2>", methods=["GET"])
def sumar(num1, num2):
    """Suma dos numeros via parametros en la URL (path params)."""
    if num1 < 0 or num2 < 0:
        abort(400, description="No se permiten numeros negativos.")

    resultado = num1 + num2
    entrada = {"operacion": "suma", "num1": num1, "num2": num2, "resultado": resultado}
    historial.append(entrada)

    return jsonify(entrada), 200


@app.route("/multiplicar/<int:num1>/<int:num2>", methods=["GET"])
def multiplicar(num1, num2):
    """Multiplica dos numeros via path params."""
    resultado = num1 * num2
    entrada = {"operacion": "multiplicacion", "num1": num1, "num2": num2, "resultado": resultado}
    historial.append(entrada)
    return jsonify(entrada), 200


@app.route("/calcular", methods=["POST"])
def calcular():
    """
    Calcula una operacion enviada en el body JSON.
    Body esperado: { "num1": 10, "num2": 5, "operacion": "suma" }
    Operaciones: suma, resta, multiplicacion, division
    """
    datos = request.get_json()
    if not datos:
        abort(400, description="Body JSON requerido.")

    num1 = datos.get("num1")
    num2 = datos.get("num2")
    operacion = datos.get("operacion", "suma")

    if num1 is None or num2 is None:
        abort(400, description="Se requieren 'num1' y 'num2'.")

    if operacion == "suma":
        resultado = num1 + num2
    elif operacion == "resta":
        resultado = num1 - num2
    elif operacion == "multiplicacion":
        resultado = num1 * num2
    elif operacion == "division":
        if num2 == 0:
            abort(400, description="Division por cero no permitida.")
        resultado = num1 / num2
    else:
        abort(400, description=f"Operacion '{operacion}' no soportada.")

    respuesta = {
        "operacion": operacion,
        "num1": num1,
        "num2": num2,
        "resultado": resultado
    }
    historial.append(respuesta)
    return jsonify(respuesta), 200


@app.route("/historial", methods=["GET"])
def ver_historial():
    """Devuelve todas las operaciones realizadas en esta sesion."""
    return jsonify({"total": len(historial), "operaciones": historial}), 200


@app.errorhandler(400)
def bad_request(e):
    return jsonify({"error": "Bad Request", "detalle": str(e.description)}), 400


@app.errorhandler(404)
def not_found(e):
    return jsonify({"error": "Not Found", "detalle": str(e.description)}), 404


if __name__ == "__main__":
    print("==============================================")
    print("  LABORATORIO 05 - Servicio Web REST (Flask)")
    print("==============================================")
    print("Servidor corriendo en: http://localhost:5000")
    print("Ejemplos de uso:")
    print("  GET  http://localhost:5000/sumar/10/20")
    print("  GET  http://localhost:5000/multiplicar/7/8")
    print("  GET  http://localhost:5000/hello/Max")
    print("  POST http://localhost:5000/calcular")
    print("       Body: {\"num1\": 10, \"num2\": 5, \"operacion\": \"division\"}")
    print("----------------------------------------------")
    app.run(debug=True, port=5000)

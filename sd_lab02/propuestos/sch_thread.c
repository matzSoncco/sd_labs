#include <stdio.h>
#include <stdlib.h>
#include <pthread.h>
#include <math.h>
#include <unistd.h>
#include <stdbool.h>
#include <sched.h>

/**
 * Estructura para pasar datos a la función del hilo.
 * Cada hilo mantiene su contador, un indicador de ejecución y su nombre.
 */
typedef struct {
    int contador;           // Contador que incrementa el hilo
    volatile bool corriendo; // Bandera de control (volátil para evitar optimizaciones)
    char* nombre;          // Identificador del hilo (solo para depuración)
} ContarData;

/**
 * Función que ejecuta cada hilo.
 * Realiza un trabajo pesado (cálculo de arco tangente y raíz cuadrada)
 * para simular carga de CPU, e incrementa su contador en cada iteración.
 *
 * @param arg Puntero a la estructura ContarData del hilo.
 * @return NULL (siempre).
 */
void* funcion_contar(void* arg) {
    ContarData* data = (ContarData*)arg;
    
    while (data->corriendo) {
        // Carga computacional artificial: calcular atan(sqrt(i)) 10000 veces
        double d = 0;
        for (int i = 0; i < 10000; i++) {
            d = atan(sqrt(i));
        }
        (void)d; // Evita advertencia del compilador por variable no usada
        data->contador++; // Incremento del contador del hilo
    }
    return NULL;
}

/**
 * Configura la prioridad de un hilo utilizando la política Round Robin (SCHED_RR).
 * Esta llamada generalmente requiere permisos de superusuario (sudo).
 *
 * @param thread    Identificador del hilo a modificar.
 * @param prioridad Prioridad numérica (en Linux, entre 1 y 99, siendo mayor núm. mayor prioridad).
 */
void establecer_prioridad(pthread_t thread, int prioridad) {
    struct sched_param param;
    param.sched_priority = prioridad;
    if (pthread_setschedparam(thread, SCHED_RR, &param) != 0) {
        perror("Error al establecer prioridad (¿ejecutaste con sudo?)");
    }
}

int main() {
    pthread_t hiloAlto, hiloBajo;
    ContarData dataAlto = {0, true, "Alto"};   // Contador inicial 0
    ContarData dataBajo = {200, true, "Bajo"}; // Contador inicial 200 (ventaja artificial)

    printf("Iniciando carrera de prioridades en C...\n");

    // Crear ambos hilos (ambos ejecutan la misma función)
    pthread_create(&hiloBajo, NULL, funcion_contar, &dataBajo);
    pthread_create(&hiloAlto, NULL, funcion_contar, &dataAlto);

    // Se asigna prioridad menor (10) al hilo "Bajo" y mayor (50) al "Alto"
    // En SCHED_RR, prioridades más altas reciben más tiempo de CPU.
    establecer_prioridad(hiloBajo, 10);
    establecer_prioridad(hiloAlto, 50);

    // Bucle de monitoreo: mientras el contador del hilo alto no alcance al del bajo,
    // se imprime el estado actual cada 30 ms.
    while (dataAlto.contador < dataBajo.contador) {
        printf("\rBajo: %d | Alto: %d", dataBajo.contador, dataAlto.contador);
        fflush(stdout);   // Fuerza la salida inmediata
        usleep(30000);    // Pausa de 30 ms para no saturar la consola
    }

    // Detener ambos hilos cambiando la bandera de control
    dataAlto.corriendo = false;
    dataBajo.corriendo = false;

    // Esperar a que los hilos terminen correctamente
    pthread_join(hiloAlto, NULL);
    pthread_join(hiloBajo, NULL);

    printf("\nALCANZADO! Final en: %d\n", dataAlto.contador);

    return 0;
}
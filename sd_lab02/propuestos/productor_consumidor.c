#include <stdio.h>
#include <stdlib.h>
#include <pthread.h>
#include <unistd.h>
#include <stdbool.h>

/**
 * Estructura que implementa un buffer de un solo elemento (CubbyHole)
 * con sincronización mediante exclusión mutua y variables de condición.
 * Es el equivalente en C al patrón monitor de Java.
 */
typedef struct
{
    int contents;          // Valor almacenado en el hueco
    bool available;        // Indica si hay un valor disponible para consumir
    pthread_mutex_t mutex; // Mutex para proteger el acceso a los campos
    pthread_cond_t cond;   // Variable de condición para esperar cambios de estado
} CubbyHole;

/**
 * Inicializa la estructura CubbyHole.
 * Debe llamarse antes de usar cualquier otra función.
 *
 * @param c Puntero al CubbyHole a inicializar.
 */
void cubby_init(CubbyHole *c)
{
    c->available = false;
    pthread_mutex_init(&c->mutex, NULL);
    pthread_cond_init(&c->cond, NULL);
}

/**
 * Extrae un valor del CubbyHole.
 * Si no hay ningún valor disponible, el hilo se bloquea hasta que el productor
 * ponga un valor.
 *
 * @param c Puntero al CubbyHole.
 * @return El valor extraído.
 */
int cubby_get(CubbyHole *c)
{
    pthread_mutex_lock(&c->mutex);

    // Espera mientras el hueco esté vacío (available == false)
    while (!c->available)
    {
        pthread_cond_wait(&c->cond, &c->mutex);
    }

    // Consume el valor
    c->available = false;
    int value = c->contents;
    // Notifica a todos los hilos en espera (principalmente al productor)
    pthread_cond_broadcast(&c->cond);

    pthread_mutex_unlock(&c->mutex);
    return value;
}

/**
 * Introduce un valor en el CubbyHole.
 * Si ya hay un valor no consumido, el hilo se bloquea hasta que el consumidor
 * lo retire.
 *
 * @param c     Puntero al CubbyHole.
 * @param value Valor a almacenar.
 */
void cubby_put(CubbyHole *c, int value)
{
    pthread_mutex_lock(&c->mutex);

    // Espera mientras el hueco esté ocupado (available == true)
    while (c->available)
    {
        pthread_cond_wait(&c->cond, &c->mutex);
    }

    // Produce el valor
    c->contents = value;
    c->available = true;
    pthread_cond_broadcast(&c->cond);

    pthread_mutex_unlock(&c->mutex);
}

/**
 * Función ejecutada por el hilo productor.
 * Genera 10 números (del 0 al 9) y los coloca en el CubbyHole,
 * con una pausa aleatoria entre cada inserción.
 *
 * @param arg Puntero al CubbyHole compartido.
 * @return NULL.
 */
void *productor(void *arg)
{
    CubbyHole *c = (CubbyHole *)arg;
    for (int i = 0; i < 10; i++)
    {
        cubby_put(c, i);
        printf("Productor #1 pone: %d\n", i);
        usleep((rand() % 100) * 1000); // Pausa entre 0 y 99 ms
    }
    return NULL;
}

/**
 * Función ejecutada por el hilo consumidor.
 * Extrae 10 valores del CubbyHole y los imprime,
 * con una pausa aleatoria entre cada extracción.
 *
 * @param arg Puntero al CubbyHole compartido.
 * @return NULL.
 */
void *consumidor(void *arg)
{
    CubbyHole *c = (CubbyHole *)arg;
    int value;
    for (int i = 0; i < 10; i++)
    {
        value = cubby_get(c);
        printf("Consumidor #1 obtiene: %d\n", value);
        usleep((rand() % 100) * 1000);
    }
    return NULL;
}

int main()
{
    CubbyHole c;
    cubby_init(&c);
    pthread_t thread_p, thread_c;

    printf("Iniciando simulación Productor-Consumidor en C...\n");

    pthread_create(&thread_p, NULL, productor, &c);
    pthread_create(&thread_c, NULL, consumidor, &c);

    pthread_join(thread_p, NULL);
    pthread_join(thread_c, NULL);

    // Liberar recursos de sincronización
    pthread_mutex_destroy(&c.mutex);
    pthread_cond_destroy(&c.cond);

    return 0;
}
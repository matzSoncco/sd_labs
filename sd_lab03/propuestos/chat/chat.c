#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <pthread.h>
#include <arpa/inet.h>
#include <sys/socket.h>
#include "mensaje.h"

int configurar_multicast(const char *ip_grupo, int puerto, struct sockaddr_in *addr_destino);

/**
 * hilo_escucha
 * ------------
 * Hilo que corre en segundo plano recibiendo mensajes UDP del grupo
 * Multicast e imprimiéndolos en pantalla sin interrumpir al usuario.
 *
 * Parámetro: puntero al file descriptor del socket (int*)
 */
void *hilo_escucha(void *arg)
{
    int sockfd = *((int *)arg);
    Mensaje msg_recibido;
    struct sockaddr_in remitente;
    socklen_t len = sizeof(remitente);

    while (1)
    {
        /* Bloqueante: espera hasta que llegue un datagrama */
        int n = recvfrom(sockfd, &msg_recibido, sizeof(Mensaje), 0,
                         (struct sockaddr *)&remitente, &len);
        if (n > 0)
        {
            /* \r sobreescribe el prompt "> " para que el mensaje
               aparezca en una línea limpia                        */
            printf("\r[%s]: %s\n> ", msg_recibido.remitente, msg_recibido.texto);
            fflush(stdout);
        }
    }
    return NULL;
}

/**
 * main
 * ----
 * Punto de entrada. Espera un argumento: el número de puerto.
 * Flujo: pedir nombre → configurar red → lanzar hilo escucha → bucle de envío.
 */
int main(int argc, char *argv[])
{
    if (argc != 2)
    {
        printf("Uso: %s <Puerto>\n", argv[0]);
        return 1;
    }

    int puerto = atoi(argv[1]);
    char *ip_grupo = "224.0.0.1"; /* IP reservada para Multicast local */
    struct sockaddr_in addr_destino;

    /* 1. Pedir nombre de usuario */
    char mi_nombre[MAX_NOMBRE];
    printf("Ingresa tu nombre de usuario: ");
    fgets(mi_nombre, MAX_NOMBRE, stdin);
    mi_nombre[strcspn(mi_nombre, "\n")] = 0; /* Eliminar el '\n' de fgets */

    /* 2. Configurar socket Multicast (definido en red.c) */
    int sockfd = configurar_multicast(ip_grupo, puerto, &addr_destino);
    printf("Conectado en puerto %d. Escribe 'salir' para terminar.\n\n", puerto);

    /* 3. Lanzar hilo de escucha en segundo plano */
    pthread_t hilo_id;
    pthread_create(&hilo_id, NULL, hilo_escucha, &sockfd);

    /* 4. Bucle de envío: leer teclado y transmitir al grupo */
    Mensaje msg_enviar;
    strcpy(msg_enviar.remitente, mi_nombre);

    while (1)
    {
        printf("> ");
        fgets(msg_enviar.texto, MAX_TEXTO, stdin);

        if (strncmp(msg_enviar.texto, "salir", 5) == 0)
        {
            break;
        }

        sendto(sockfd, &msg_enviar, sizeof(Mensaje), 0,
               (struct sockaddr *)&addr_destino, sizeof(addr_destino));
    }

    /* 5. Cerrar socket al salir */
    close(sockfd);
    printf("Te has desconectado.\n");
    return 0;
}
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <arpa/inet.h>
#include <netinet/in.h>
#include <sys/socket.h>

/**
 * configurar_multicast
 * --------------------
 * Crea un socket UDP, lo enlaza al puerto dado y lo une
 * al grupo Multicast indicado por ip_grupo.
 *
 * Parámetros:
 *   ip_grupo      - Dirección IP del grupo Multicast
 *   puerto        - Puerto UDP a usar
 *   addr_destino  - Se rellena con la dirección de destino para sendto()
 *
 * Retorna el file descriptor del socket, o termina el proceso en error.
 */
int configurar_multicast(const char *ip_grupo, int puerto, struct sockaddr_in *addr_destino)
{
    int sockfd;
    struct sockaddr_in addr_local;
    struct ip_mreq mreq;
    int opt = 1;

    /* 1. Crear socket UDP */
    if ((sockfd = socket(AF_INET, SOCK_DGRAM, 0)) < 0)
    {
        perror("Error creando socket");
        exit(1);
    }

    /* 2. Permitir que múltiples instancias compartan el mismo puerto */
    setsockopt(sockfd, SOL_SOCKET, SO_REUSEADDR, &opt, sizeof(opt));

    /* 3. Enlazar el socket al puerto local en todas las interfaces */
    memset(&addr_local, 0, sizeof(addr_local));
    addr_local.sin_family = AF_INET;
    addr_local.sin_addr.s_addr = htonl(INADDR_ANY);
    addr_local.sin_port = htons(puerto);

    if (bind(sockfd, (struct sockaddr *)&addr_local, sizeof(addr_local)) < 0)
    {
        perror("Error en bind");
        exit(1);
    }

    /* 4. Unirse al grupo Multicast en la interfaz por defecto */
    mreq.imr_multiaddr.s_addr = inet_addr(ip_grupo);
    mreq.imr_interface.s_addr = htonl(INADDR_ANY);
    if (setsockopt(sockfd, IPPROTO_IP, IP_ADD_MEMBERSHIP, &mreq, sizeof(mreq)) < 0)
    {
        perror("Error uniendose al grupo multicast");
        exit(1);
    }

    /* 5. Guardar la dirección de destino para usar en sendto() */
    memset(addr_destino, 0, sizeof(*addr_destino));
    addr_destino->sin_family = AF_INET;
    addr_destino->sin_addr.s_addr = inet_addr(ip_grupo);
    addr_destino->sin_port = htons(puerto);

    return sockfd;
}
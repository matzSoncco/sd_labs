#ifndef MENSAJE_H
#define MENSAJE_H

#define MAX_TEXTO 512
#define MAX_NOMBRE 50

typedef struct {
    char remitente[MAX_NOMBRE];
    char texto[MAX_TEXTO];
} Mensaje;

#endif
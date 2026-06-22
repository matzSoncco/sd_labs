# Variables de compilación
CC = gcc
CFLAGS = -Wall -g
LIBS = -lpthread

# Nombre del ejecutable
TARGET = pc_sim

# Regla por defecto
all: $(TARGET)

$(TARGET): productor_consumidor.c
	$(CC) $(CFLAGS) -o $(TARGET) productor_consumidor.c $(LIBS)

# Regla para limpiar archivos generados
clean:
	rm -f $(TARGET)

# Regla para ejecutar
run: all
	./$(TARGET)
CC = gcc
CFLAGS = -Wall -g
LDFLAGS = -lpthread
TARGET = chat_app

OBJS = chat.o red.o

PUERTO = 3000

default: $(TARGET)

$(TARGET): $(OBJS)
	$(CC) $(CFLAGS) -o $(TARGET) $(OBJS) $(LDFLAGS)

chat.o: chat.c mensaje.h
	$(CC) $(CFLAGS) -c chat.c

red.o: red.c mensaje.h
	$(CC) $(CFLAGS) -c red.c

run: $(TARGET)
	./$(TARGET) $(PUERTO)

clean:
	rm -f *.o $(TARGET)
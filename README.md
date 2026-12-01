# Adivina el número por TCP

El **servidor** piensa un número secreto entre 1 y 100 y el **cliente** intenta adivinarlo.
Por cada intento el servidor responde con una pista (mayor / menor) hasta que se acierta,
y al final dice en cuántos intentos se ha conseguido. El servidor atiende a varios clientes
a la vez (un hilo por cliente, cada uno con su propio número secreto).

## Compilar

```bash
javac -d out src/*.java
```

## Ejecutar

Terminal 1 (servidor, puerto 5000 por defecto):

```bash
java -cp out ServidorTCP
```

Terminal 2 (cliente):

```bash
java -cp out ClienteTCP localhost 5000
```

## Protocolo (una línea de texto por mensaje)

| Dirección          | Mensaje                     | Significado                         |
|--------------------|-----------------------------|-------------------------------------|
| Servidor → cliente | `BIENVENIDO <texto>`        | Al conectarse                       |
| Cliente → servidor | `<número>`                  | Un intento                          |
| Servidor → cliente | `MAYOR <texto>`             | El secreto es mayor que el intento  |
| Servidor → cliente | `MENOR <texto>`             | El secreto es menor que el intento  |
| Servidor → cliente | `ERROR <texto>`             | Entrada no válida (no cuenta)       |
| Servidor → cliente | `ACIERTO <texto>`           | Acertado; se cierra la conexión     |

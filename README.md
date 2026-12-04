# La cena de los filósofos – Semaphore

Tarea 7 de PSP (Programación multihilo). Solución en Java al problema de la cena de los filósofos usando `java.util.concurrent.Semaphore`.

Autor: Alejandro Sastre

## Estructura

| Clase | Descripción |
|-------|-------------|
| `src/CenaFilosofos.java` | Clase principal: crea la mesa, lanza un hilo por filósofo, espera a que terminen y muestra un resumen. |
| `src/Filosofo.java` | Filósofo (`Runnable`): alterna PENSANDO → HAMBRIENTO → COMIENDO un número de rondas. |
| `src/Mesa.java` | Recursos compartidos: semáforos de los tenedores, semáforo camarero, contadores y salida por consola. |

## Compilar y ejecutar

```bash
javac -encoding UTF-8 -d out src/*.java
java -Dstdout.encoding=UTF-8 -cp out CenaFilosofos          # 5 filósofos, 5 comidas cada uno
java -Dstdout.encoding=UTF-8 -cp out CenaFilosofos 7 10     # 7 filósofos, 10 comidas cada uno
```

(`-Dstdout.encoding=UTF-8` solo sirve para que las tildes salgan bien en la consola de Windows.)

## Estrategia de sincronización

### 1. Exclusión mutua – un `Semaphore` por tenedor

Cada tenedor es `new Semaphore(1, true)`. Con un único permiso, solo un filósofo puede hacer `acquire()` a la vez; el vecino que lo quiera se queda bloqueado hasta el `release()`. Así un tenedor nunca está en manos de dos filósofos.

Además, la clase `Mesa` guarda qué filósofo tiene cada tenedor y lanza una excepción si alguien coge un tenedor ocupado. Esta comprobación nunca salta, lo que confirma la exclusión mutua.

Los otros recursos compartidos (contador de comidas, array de dueños y la salida por consola) están protegidos con métodos `synchronized`, así no hay condiciones de carrera ni líneas mezcladas en la salida.

### 2. Sin interbloqueo – semáforo "camarero" con N-1 permisos

El interbloqueo clásico ocurre cuando los N filósofos cogen a la vez su tenedor izquierdo y esperan para siempre por el derecho (espera circular).

Para evitarlo, antes de coger tenedores cada filósofo pide permiso a un camarero: `new Semaphore(N - 1, true)`. Como mucho hay **N-1 filósofos** intentando comer a la vez. Con N-1 filósofos y N tenedores, por el principio del palomar al menos uno de ellos consigue sus **dos** tenedores, come y los suelta, y así los demás pueden avanzar. Nunca se cierra el ciclo de espera circular, por lo que no hay interbloqueo.

### 3. Sin inanición – semáforos justos (`fairness = true`)

Todos los semáforos se crean con `new Semaphore(n, true)`. Un semáforo justo entrega los permisos en orden FIFO: el hilo que lleva más tiempo esperando es el siguiente en conseguirlo. Por eso:

- Un filósofo que espera al camarero entra cuando le toque, sin que otros se cuelen indefinidamente.
- Un filósofo que espera un tenedor lo recibe en cuanto su vecino lo suelte, aunque ese vecino quiera volver a comer enseguida.

Así ningún filósofo se queda sin comer de forma indefinida. El resumen final lo comprueba: todos los filósofos completan sus comidas.

### 4. `acquire()` / `release()` emparejados con `finally`

```java
mesa.pedirSitio();                 // camarero.acquire()
try {
    mesa.cogerTenedor(id, izq);    // tenedores[izq].acquire()
    try {
        mesa.cogerTenedor(id, der);
        try {
            // comer
        } finally { mesa.soltarTenedor(id, der); }
    } finally { mesa.soltarTenedor(id, izq); }
} finally { mesa.liberarSitio(); } // camarero.release()
```

Cada `release()` está en un `finally` justo después de su `acquire()`, así que aunque el hilo se interrumpa se devuelven siempre los permisos y no quedan tenedores bloqueados.

## Ejemplo de salida

```
[21:25:24.184] Filósofo 0 está HAMBRIENTO (quiere los tenedores 0 y 1)
[21:25:24.184] Filósofo 0 coge el tenedor izquierdo 0
[21:25:24.262] Filósofo 0 coge el tenedor derecho 1
[21:25:24.262] Filósofo 0 está COMIENDO con los tenedores 0 y 1 (comida nº 3)
[21:25:24.742] Filósofo 0 suelta el tenedor derecho 1
[21:25:24.742] Filósofo 0 suelta el tenedor izquierdo 0
[21:25:24.742] Filósofo 0 está PENSANDO
...
===== RESUMEN DE LA CENA =====
Filósofo 0: 5 comidas
Filósofo 1: 5 comidas
Filósofo 2: 5 comidas
Filósofo 3: 5 comidas
Filósofo 4: 5 comidas
Todos los filósofos han comido: sin interbloqueo ni inanición.
```

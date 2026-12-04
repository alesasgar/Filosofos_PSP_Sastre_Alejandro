import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Semaphore;

/**
 * Mesa compartida por los filósofos.
 *
 * Contiene todos los recursos compartidos y la lógica de sincronización:
 *
 *  - tenedores[i]: un Semaphore con 1 permiso por cada tenedor. Al tener un
 *    único permiso funciona como un cerrojo: solo un filósofo puede tener
 *    el tenedor a la vez (EXCLUSIÓN MUTUA).
 *
 *  - camarero: un Semaphore con N-1 permisos. Un filósofo debe pedir permiso
 *    al camarero antes de intentar coger tenedores. Como como máximo N-1
 *    filósofos pueden estar "sentados intentando comer" a la vez, nunca se
 *    pueden coger los N tenedores izquierdos al mismo tiempo, así que siempre
 *    hay al menos un filósofo que consigue sus dos tenedores (SIN INTERBLOQUEO).
 *
 *  - Todos los semáforos se crean con fairness = true (new Semaphore(n, true)).
 *    Un semáforo justo atiende a los hilos en orden FIFO de llegada, por lo que
 *    un filósofo que espera no puede ser adelantado indefinidamente por sus
 *    vecinos (SIN INANICIÓN).
 */
public class Mesa {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private final int numFilosofos;
    private final Semaphore[] tenedores;
    private final Semaphore camarero;

    /** Filósofo que tiene cada tenedor (-1 = libre). Solo se usa para comprobar la exclusión mutua. */
    private final int[] duenoTenedor;
    /** Veces que ha comido cada filósofo. Protegido por el monitor de la mesa (synchronized). */
    private final int[] comidas;

    public Mesa(int numFilosofos) {
        this.numFilosofos = numFilosofos;
        this.tenedores = new Semaphore[numFilosofos];
        this.duenoTenedor = new int[numFilosofos];
        this.comidas = new int[numFilosofos];

        for (int i = 0; i < numFilosofos; i++) {
            // 1 permiso -> tenedor libre; fairness = true -> orden FIFO
            tenedores[i] = new Semaphore(1, true);
            duenoTenedor[i] = -1;
        }
        // N-1 permisos: nunca se sientan todos a la vez -> no hay espera circular
        this.camarero = new Semaphore(numFilosofos - 1, true);
    }

    /** Tenedor a la izquierda del filósofo id. */
    public int tenedorIzquierdo(int id) {
        return id;
    }

    /** Tenedor a la derecha del filósofo id. */
    public int tenedorDerecho(int id) {
        return (id + 1) % numFilosofos;
    }

    /** Pide permiso al camarero para sentarse a intentar comer. */
    public void pedirSitio() throws InterruptedException {
        camarero.acquire();
    }

    /** Devuelve el permiso al camarero. */
    public void liberarSitio() {
        camarero.release();
    }

    /** Coge un tenedor (bloquea hasta que esté libre). */
    public void cogerTenedor(int idFilosofo, int tenedor) throws InterruptedException {
        tenedores[tenedor].acquire();
        marcarDueno(idFilosofo, tenedor);
    }

    /** Suelta un tenedor que el filósofo tiene en la mano. */
    public void soltarTenedor(int idFilosofo, int tenedor) {
        desmarcarDueno(idFilosofo, tenedor);
        tenedores[tenedor].release();
    }

    /**
     * Comprobación de seguridad: si al coger un tenedor ya tuviera dueño,
     * se habría violado la exclusión mutua. Con el semáforo nunca debe ocurrir.
     */
    private synchronized void marcarDueno(int idFilosofo, int tenedor) {
        if (duenoTenedor[tenedor] != -1) {
            throw new IllegalStateException("¡Exclusión mutua violada! Tenedor " + tenedor
                    + " lo tiene ya el filósofo " + duenoTenedor[tenedor]);
        }
        duenoTenedor[tenedor] = idFilosofo;
    }

    private synchronized void desmarcarDueno(int idFilosofo, int tenedor) {
        if (duenoTenedor[tenedor] == idFilosofo) {
            duenoTenedor[tenedor] = -1;
        }
    }

    /** Suma una comida al contador del filósofo (acceso protegido). */
    public synchronized int registrarComida(int idFilosofo) {
        return ++comidas[idFilosofo];
    }

    public synchronized int getComidas(int idFilosofo) {
        return comidas[idFilosofo];
    }

    public int getNumFilosofos() {
        return numFilosofos;
    }

    /**
     * Escribe una traza por consola. Es synchronized para que las líneas de
     * distintos hilos no se mezclen (la salida también es un recurso compartido).
     */
    public synchronized void log(String mensaje) {
        System.out.println("[" + LocalTime.now().format(HORA) + "] " + mensaje);
    }
}

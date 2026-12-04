/**
 * Clase principal: problema de la cena de los filósofos con java.util.concurrent.Semaphore.
 *
 * Estrategia de sincronización (ver Mesa):
 *  - Exclusión mutua: cada tenedor es un Semaphore(1, true).
 *  - Interbloqueo:    semáforo "camarero" con N-1 permisos.
 *  - Inanición:       todos los semáforos son justos (fairness = true, orden FIFO).
 */
public class CenaFilosofos {

    private static final int NUM_FILOSOFOS = 5;
    private static final int RONDAS = 3;

    public static void main(String[] args) throws InterruptedException {
        Mesa mesa = new Mesa(NUM_FILOSOFOS);
        Thread[] hilos = new Thread[NUM_FILOSOFOS];

        mesa.log("Empieza la cena: " + NUM_FILOSOFOS + " filósofos, " + RONDAS + " comidas cada uno.");

        for (int i = 0; i < NUM_FILOSOFOS; i++) {
            hilos[i] = new Thread(new Filosofo(i, mesa, RONDAS), "Filosofo-" + i);
            hilos[i].start();
        }

        for (Thread hilo : hilos) {
            hilo.join();
        }

        mesa.log("Fin de la cena");
    }
}

import java.util.concurrent.Semaphore;

/**
 * Clase principal de la cena de los filósofos.
 */
public class CenaFilosofos {

    private static final int NUM_FILOSOFOS = 5;
    private static final int RONDAS = 3;

    public static void main(String[] args) throws InterruptedException {
        // Un tenedor entre cada dos filósofos, cada uno con 1 permiso
        Semaphore[] tenedores = new Semaphore[NUM_FILOSOFOS];
        for (int i = 0; i < NUM_FILOSOFOS; i++) {
            tenedores[i] = new Semaphore(1);
        }

        // Camarero con N-1 permisos para evitar el interbloqueo:
        // si como mucho hay N-1 filósofos intentando comer con N tenedores,
        // al menos uno siempre consigue los dos tenedores y puede comer
        Semaphore camarero = new Semaphore(NUM_FILOSOFOS - 1);

        Thread[] hilos = new Thread[NUM_FILOSOFOS];
        for (int i = 0; i < NUM_FILOSOFOS; i++) {
            hilos[i] = new Thread(new Filosofo(i, RONDAS, tenedores, camarero));
            hilos[i].start();
        }

        for (Thread hilo : hilos) {
            hilo.join();
        }

        System.out.println("Fin de la cena");
    }
}

/**
 * Clase principal de la cena de los filósofos.
 */
public class CenaFilosofos {

    private static final int NUM_FILOSOFOS = 5;
    private static final int RONDAS = 3;

    public static void main(String[] args) throws InterruptedException {
        Thread[] hilos = new Thread[NUM_FILOSOFOS];

        for (int i = 0; i < NUM_FILOSOFOS; i++) {
            hilos[i] = new Thread(new Filosofo(i, RONDAS));
            hilos[i].start();
        }

        for (Thread hilo : hilos) {
            hilo.join();
        }

        System.out.println("Fin de la cena");
    }
}

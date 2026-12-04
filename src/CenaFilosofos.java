/**
 * Clase principal: problema de la cena de los filósofos con java.util.concurrent.Semaphore.
 *
 * Estrategia de sincronización (ver Mesa):
 *  - Exclusión mutua: cada tenedor es un Semaphore(1, true).
 *  - Interbloqueo:    semáforo "camarero" con N-1 permisos.
 *  - Inanición:       todos los semáforos son justos (fairness = true, orden FIFO).
 *
 * Uso: java CenaFilosofos [numFilosofos] [rondas]
 */
public class CenaFilosofos {

    public static void main(String[] args) throws InterruptedException {
        int numFilosofos = args.length > 0 ? Integer.parseInt(args[0]) : 5;
        int rondas = args.length > 1 ? Integer.parseInt(args[1]) : 5;

        if (numFilosofos < 2) {
            System.out.println("Hacen falta al menos 2 filósofos.");
            return;
        }

        Mesa mesa = new Mesa(numFilosofos);
        Thread[] hilos = new Thread[numFilosofos];

        mesa.log("Empieza la cena: " + numFilosofos + " filósofos, " + rondas + " comidas cada uno.");

        for (int i = 0; i < numFilosofos; i++) {
            hilos[i] = new Thread(new Filosofo(i, mesa, rondas), "Filosofo-" + i);
            hilos[i].start();
        }

        // Esperamos a que todos terminen
        for (Thread hilo : hilos) {
            hilo.join();
        }

        // Resumen: si todos han comido sus rondas, no ha habido interbloqueo ni inanición
        System.out.println();
        System.out.println("===== RESUMEN DE LA CENA =====");
        boolean todosComieron = true;
        for (int i = 0; i < numFilosofos; i++) {
            int c = mesa.getComidas(i);
            System.out.println("Filósofo " + i + ": " + c + " comidas");
            if (c != rondas) {
                todosComieron = false;
            }
        }
        System.out.println(todosComieron
                ? "Todos los filósofos han comido: sin interbloqueo ni inanición."
                : "ATENCIÓN: algún filósofo no ha comido todas sus rondas.");
    }
}

import java.util.Random;
import java.util.concurrent.Semaphore;

/**
 * Filósofo de la cena. Cada filósofo es un hilo que alterna entre pensar y comer.
 * Para comer necesita los dos tenedores que tiene a los lados.
 */
public class Filosofo implements Runnable {

    private final int id;
    private final int rondas;
    private final Semaphore tenedorIzq;
    private final Semaphore tenedorDer;
    private final Semaphore camarero;
    private final int numIzq;
    private final int numDer;
    private final Random random = new Random();

    public Filosofo(int id, int rondas, Semaphore[] tenedores, Semaphore camarero) {
        this.id = id;
        this.rondas = rondas;
        this.camarero = camarero;
        // El tenedor izquierdo tiene el mismo número que el filósofo
        // y el derecho es el siguiente (el último comparte con el 0)
        this.numIzq = id;
        this.numDer = (id + 1) % tenedores.length;
        this.tenedorIzq = tenedores[numIzq];
        this.tenedorDer = tenedores[numDer];
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < rondas; i++) {
                pensar();
                comer();
            }
            System.out.println("Filósofo " + id + " ha terminado de cenar");
        } catch (InterruptedException e) {
            System.out.println("Filósofo " + id + " interrumpido");
        }
    }

    private void pensar() throws InterruptedException {
        System.out.println("Filósofo " + id + " está PENSANDO");
        Thread.sleep(200 + random.nextInt(400));
    }

    private void comer() throws InterruptedException {
        System.out.println("Filósofo " + id + " está HAMBRIENTO");

        // Antes de coger los tenedores pide permiso al camarero.
        // El camarero solo deja intentar comer a N-1 filósofos a la vez
        camarero.acquire();
        try {
            // Cada tenedor es un semáforo de 1 permiso, así que solo
            // un filósofo puede tenerlo a la vez
            tenedorIzq.acquire();
            try {
                System.out.println("Filósofo " + id + " coge el tenedor " + numIzq);
                tenedorDer.acquire();
                try {
                    System.out.println("Filósofo " + id + " coge el tenedor " + numDer);

                    System.out.println("Filósofo " + id + " está COMIENDO");
                    Thread.sleep(200 + random.nextInt(300));
                } finally {
                    // Los release van en finally para que, aunque el hilo se
                    // interrumpa comiendo, nunca se quede un tenedor sin soltar
                    System.out.println("Filósofo " + id + " suelta el tenedor " + numDer);
                    tenedorDer.release();
                }
            } finally {
                System.out.println("Filósofo " + id + " suelta el tenedor " + numIzq);
                tenedorIzq.release();
            }
        } finally {
            camarero.release();
        }
    }
}

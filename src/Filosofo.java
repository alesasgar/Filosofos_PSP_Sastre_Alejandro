import java.util.Random;

/**
 * Filósofo de la cena. Cada filósofo es un hilo que alterna entre pensar y comer.
 */
public class Filosofo implements Runnable {

    private final int id;
    private final int rondas;
    private final Random random = new Random();

    public Filosofo(int id, int rondas) {
        this.id = id;
        this.rondas = rondas;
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
        // TODO: coger los tenedores antes de comer
        System.out.println("Filósofo " + id + " está COMIENDO");
        Thread.sleep(200 + random.nextInt(300));
    }
}

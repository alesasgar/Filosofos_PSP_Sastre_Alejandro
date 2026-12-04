import java.util.concurrent.ThreadLocalRandom;

/**
 * Un filósofo es un hilo que alterna entre PENSANDO, HAMBRIENTO y COMIENDO
 * un número fijo de veces (rondas).
 *
 * Protocolo para comer:
 *   1. Pedir sitio al camarero (semáforo con N-1 permisos).
 *   2. Coger el tenedor izquierdo.
 *   3. Coger el tenedor derecho.
 *   4. Comer.
 *   5. Soltar los tenedores y devolver el sitio al camarero.
 *
 * Cada acquire() tiene su release() en un bloque finally, de forma que si el
 * hilo se interrumpe a mitad nunca se queda un tenedor ni un permiso del
 * camarero sin devolver.
 */
public class Filosofo implements Runnable {

    private final int id;
    private final Mesa mesa;
    private final int rondas;

    public Filosofo(int id, Mesa mesa, int rondas) {
        this.id = id;
        this.mesa = mesa;
        this.rondas = rondas;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < rondas; i++) {
                pensar();
                comer();
            }
            mesa.log(nombre() + " ha terminado de cenar (" + mesa.getComidas(id) + " comidas).");
        } catch (InterruptedException e) {
            mesa.log(nombre() + " ha sido interrumpido.");
            Thread.currentThread().interrupt();
        }
    }

    private void pensar() throws InterruptedException {
        mesa.log(nombre() + " está PENSANDO");
        Thread.sleep(ThreadLocalRandom.current().nextInt(200, 600));
    }

    private void comer() throws InterruptedException {
        int izq = mesa.tenedorIzquierdo(id);
        int der = mesa.tenedorDerecho(id);

        mesa.log(nombre() + " está HAMBRIENTO (quiere los tenedores " + izq + " y " + der + ")");

        // 1. Permiso del camarero: como mucho N-1 filósofos compiten por los tenedores
        mesa.pedirSitio();
        try {
            // 2. Tenedor izquierdo
            mesa.cogerTenedor(id, izq);
            try {
                mesa.log(nombre() + " coge el tenedor izquierdo " + izq);

                // 3. Tenedor derecho
                mesa.cogerTenedor(id, der);
                try {
                    mesa.log(nombre() + " coge el tenedor derecho " + der);

                    // 4. Comer
                    int n = mesa.registrarComida(id);
                    mesa.log(nombre() + " está COMIENDO con los tenedores " + izq + " y " + der
                            + " (comida nº " + n + ")");
                    Thread.sleep(ThreadLocalRandom.current().nextInt(200, 500));
                } finally {
                    mesa.log(nombre() + " suelta el tenedor derecho " + der);
                    mesa.soltarTenedor(id, der);
                }
            } finally {
                mesa.log(nombre() + " suelta el tenedor izquierdo " + izq);
                mesa.soltarTenedor(id, izq);
            }
        } finally {
            // 5. Devolver el sitio al camarero
            mesa.liberarSitio();
        }
    }

    private String nombre() {
        return "Filósofo " + id;
    }
}

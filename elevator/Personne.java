package elevator;

import java.awt.Color;
import java.util.concurrent.atomic.AtomicInteger;

public class Personne implements Runnable {

    private static final AtomicInteger counter =
            new AtomicInteger(0);

    private static final Color[] COLORS = {
            Color.RED,
            Color.BLUE,
            new Color(0, 160, 0),
            Color.ORANGE,
            Color.MAGENTA,
            Color.CYAN,
            new Color(139, 69, 19),
            new Color(128, 0, 128)
    };

    private final int id;
    private final int etageDepart;
    private final int etageDestination;
    private final Color couleur;

    private volatile boolean dansAscenseur = false;
    private volatile boolean arrivee = false;

    public Personne(int etageDepart,
                    int etageDestination) {

        this.id = counter.incrementAndGet();
        this.etageDepart = etageDepart;
        this.etageDestination = etageDestination;

        this.couleur =
                COLORS[(id - 1) % COLORS.length];
    }

    public int getId() {
        return id;
    }

    public int getEtageDepart() {
        return etageDepart;
    }

    public int getEtageDestination() {
        return etageDestination;
    }

    public Color getCouleur() {
        return couleur;
    }

    public boolean isDansAscenseur() {
        return dansAscenseur;
    }

    public boolean isArrivee() {
        return arrivee;
    }

    public void setDansAscenseur(boolean b) {
        this.dansAscenseur = b;
    }

    public void setArrivee(boolean b) {
        this.arrivee = b;
    }

    public boolean veutMonter() {
        return etageDestination > etageDepart;
    }

    public synchronized void notifierArrivee() {
        arrivee = true;
        notifyAll();
    }

    @Override
    public void run() {

        synchronized (this) {

            while (!arrivee) {

                try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }

    @Override
    public String toString() {

        return "P"
                + id
                + "("
                + etageDepart
                + "->"
                + etageDestination
                + ")";
    }
}
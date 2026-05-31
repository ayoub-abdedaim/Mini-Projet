package elevator;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;

public class Ascenseur implements Runnable {

    public static final int CAPACITE_MAX = 4;
    public static final int NB_ETAGES = 5;

    private final Etage[] etages;

    private volatile int etageActuel = 0;
    private volatile boolean montee = true;
    private volatile boolean running = true;

    private final List<Personne> cabine = new ArrayList<>();

    private final Semaphore capacite =
            new Semaphore(CAPACITE_MAX, true);

    private final Object lock = new Object();

    private SimulationGUI gui;

    private final List<String> journal =
            new ArrayList<>();

    public Ascenseur(Etage[] etages) {
        this.etages = etages;
    }

    public void setGui(SimulationGUI gui) {
        this.gui = gui;
    }

    @Override
    public void run() {
        while (running) {
            try {
                // 1. Déposer les passagers dont c'est la destination
                deposerPassagers();

                // 2. Décider de la direction selon les appels
                deciderDirection();

                // 3. Embarquer les personnes allant dans la bonne direction
                embarquerPersonnes();

                if (gui != null) {
                    gui.rafraichir();
                }

                // 4. Se déplacer si nécessaire
                if (doitSeDeplacer()) {
                    Thread.sleep(800); // Temps avant départ

                    if (montee) {
                        etageActuel++;
                    } else {
                        etageActuel--;
                    }

                    logEvent("Ascenseur → Étage " + etageActuel + (montee ? " ↑" : " ↓"));

                    if (gui != null) {
                        gui.rafraichir();
                    }

                    Thread.sleep(600); // Temps de trajet
                } else {
                    logEvent("Ascenseur en attente à l'étage " + etageActuel);
                    synchronized (lock) {
                        lock.wait();
                    }
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private synchronized void deposerPassagers() {

        List<Personne> sortants =
                new ArrayList<>();

        for (Personne p : cabine) {

            if (p.getEtageDestination()
                    == etageActuel) {

                sortants.add(p);
            }
        }

        for (Personne p : sortants) {

            cabine.remove(p);

            capacite.release();

            p.setDansAscenseur(false);

            p.notifierArrivee();

            logEvent(
                    "P" + p.getId()
                            + " descend à l'étage "
                            + etageActuel
            );
        }
    }

    private synchronized void embarquerPersonnes() {

        Etage etage = etages[etageActuel];

        List<Personne> candidats =
                etage.getPersonnesDirection(montee);

        for (Personne p : candidats) {

            if (!capacite.tryAcquire()) {
                break;
            }

            etage.retirerPersonne(p);

            cabine.add(p);

            p.setDansAscenseur(true);

            logEvent(
                    "P" + p.getId()
                            + " embarque à l'étage "
                            + etageActuel
                            + " → destination "
                            + p.getEtageDestination()
            );
        }
    }

    private synchronized void deciderDirection() {
        if (etageActuel == NB_ETAGES - 1) {
            montee = false;
        } else if (etageActuel == 0) {
            montee = true;
        } else {
            if (montee) {
                if (!aDemandeAuDessus() && !etages[etageActuel].hasDemande(true)) {
                    if (aDemandeEnDessous() || etages[etageActuel].hasDemande(false)) {
                        montee = false;
                    }
                }
            } else {
                if (!aDemandeEnDessous() && !etages[etageActuel].hasDemande(false)) {
                    if (aDemandeAuDessus() || etages[etageActuel].hasDemande(true)) {
                        montee = true;
                    }
                }
            }
        }
    }

    private boolean aDemandeAuDessus() {
        for (Personne p : cabine) {
            if (p.getEtageDestination() > etageActuel) return true;
        }
        for (int i = etageActuel + 1; i < NB_ETAGES; i++) {
            if (!etages[i].isEmpty()) return true;
        }
        return false;
    }

    private boolean aDemandeEnDessous() {
        for (Personne p : cabine) {
            if (p.getEtageDestination() < etageActuel) return true;
        }
        for (int i = etageActuel - 1; i >= 0; i--) {
            if (!etages[i].isEmpty()) return true;
        }
        return false;
    }

    private boolean doitSeDeplacer() {
        if (!cabine.isEmpty()) return true;
        return aDemandeAuDessus() || aDemandeEnDessous();
    }

    public void reveillerAscenseur() {

        synchronized (lock) {

            lock.notifyAll();
        }
    }

    public synchronized List<Personne> getCabine() {
        return new ArrayList<>(cabine);
    }

    public int getEtageActuel() {
        return etageActuel;
    }

    public boolean isMontee() {
        return montee;
    }

    public void stop() {

        running = false;

        synchronized (lock) {
            lock.notifyAll();
        }
    }

    private synchronized void logEvent(
            String message) {

        journal.add(message);

        if (journal.size() > 200) {
            journal.remove(0);
        }

        if (gui != null) {
            gui.ajouterLog(message);
        }
    }

    public List<String> getJournal() {
        return new ArrayList<>(journal);
    }
}
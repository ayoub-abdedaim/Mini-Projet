package elevator;

import java.util.Random;

public class Immeuble {

    private final Etage[] etages;
    private final Ascenseur ascenseur;

    private Thread generateurThread;

    private volatile boolean generating = true;

    private SimulationGUI gui;

    public Immeuble() {

        etages = new Etage[Ascenseur.NB_ETAGES];

        for (int i = 0; i < Ascenseur.NB_ETAGES; i++) {
            etages[i] = new Etage(i);
        }

        ascenseur = new Ascenseur(etages);
    }

    public void setGui(SimulationGUI gui) {
        this.gui = gui;
        ascenseur.setGui(gui);
    }

    public void demarrer() {

        generating = true;

        // Thread ascenseur
        Thread threadAscenseur =
                new Thread(ascenseur,
                        "Thread-Ascenseur");

        threadAscenseur.setDaemon(true);
        threadAscenseur.start();

        // Générateur de personnes
        generateurThread = new Thread(() -> {

            Random rand = new Random();

            int personnesCreees = 0;

            while (generating && personnesCreees < 50) {

                try {

                    // Nouvelle personne toutes les 1.5 à 3 sec
                    Thread.sleep(
                            1500 + rand.nextInt(1500)
                    );

                    int depart =
                            rand.nextInt(
                                    Ascenseur.NB_ETAGES
                            );

                    int destination;

                    do {

                        destination =
                                rand.nextInt(
                                        Ascenseur.NB_ETAGES
                                );

                    } while (destination == depart);

                    Personne p =
                            new Personne(
                                    depart,
                                    destination
                            );

                    // Ajout dans la file
                    etages[depart]
                            .ajouterPersonne(p);

                    // Réveiller l'ascenseur
                    ascenseur.reveillerAscenseur();

                    // Thread personne
                    Thread tp =
                            new Thread(
                                    p,
                                    "Thread-Personne-"
                                            + p.getId()
                            );

                    tp.setDaemon(true);
                    tp.start();

                    if (gui != null) {

                        gui.ajouterLog(
                                "Nouvelle personne P"
                                        + p.getId()
                                        + " : étage "
                                        + depart
                                        + " → "
                                        + destination
                        );

                        gui.rafraichir();
                    }

                    personnesCreees++;

                } catch (InterruptedException e) {

                    Thread.currentThread()
                            .interrupt();

                    return;
                }
            }

        }, "Thread-Generateur");

        generateurThread.setDaemon(true);
        generateurThread.start();
    }

    public void arreter() {

        generating = false;

        if (generateurThread != null) {
            generateurThread.interrupt();
        }

        ascenseur.stop();
    }

    public Etage[] getEtages() {
        return etages;
    }

    public Ascenseur getAscenseur() {
        return ascenseur;
    }
}
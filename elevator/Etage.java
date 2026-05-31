package elevator;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class Etage {

    private final int numero;
    private final Queue<Personne> fileAttente;

    public Etage(int numero) {
        this.numero = numero;
        this.fileAttente = new LinkedList<>();
    }

    public int getNumero() {
        return numero;
    }

    public synchronized void ajouterPersonne(Personne p) {
        fileAttente.offer(p);
        notifyAll();
    }

    public synchronized List<Personne> getPersonnesDirection(boolean montee) {

        List<Personne> result = new ArrayList<>();

        for (Personne p : fileAttente) {

            boolean bonneDirection =
                    (montee && p.getEtageDestination() > numero)
                            ||
                            (!montee && p.getEtageDestination() < numero);

            if (bonneDirection) {
                result.add(p);
            }
        }

        return result;
    }

    public synchronized boolean retirerPersonne(Personne p) {
        return fileAttente.remove(p);
    }

    public synchronized List<Personne> getFileAttente() {
        return new ArrayList<>(fileAttente);
    }

    public synchronized boolean hasDemande(boolean montee) {

        for (Personne p : fileAttente) {

            if (montee &&
                    p.getEtageDestination() > numero) {
                return true;
            }

            if (!montee &&
                    p.getEtageDestination() < numero) {
                return true;
            }
        }

        return false;
    }

    public synchronized boolean isEmpty() {
        return fileAttente.isEmpty();
    }

    public synchronized int tailleFile() {
        return fileAttente.size();
    }

    @Override
    public String toString() {
        return "Etage " + numero +
                " [attente=" +
                fileAttente.size() +
                "]";
    }
}
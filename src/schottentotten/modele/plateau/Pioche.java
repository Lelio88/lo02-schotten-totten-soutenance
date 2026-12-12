package schottentotten.modele.plateau;

import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.exceptions.PiocheException;
/**
 * Pile de cartes face cachée dans laquelle les joueurs piochent.
 *
 * <p>La pioche copie les cartes qu'on lui confie : la collection d'origine reste libre d'évoluer
 * sans effet sur la pioche. Le générateur aléatoire est injecté pour que le mélange soit
 * reproductible dans les tests et les parties sauvegardées.</p>
 */
public class Pioche implements Serializable{

    /** Cartes restantes ; le sommet de la pile est la tête de la file. */
    private final Deque<Carte> cartes;

    /** Source d'aléa utilisée par {@link #melanger()}. */
    private final Random alea;

    /**
     * Crée une pioche dans l'ordre donné (la première carte est au sommet).
     *
     * @param cartes cartes de la pioche, de la première à la dernière à tirer
     * @param alea générateur aléatoire utilisé pour mélanger
     */
    public Pioche(final Collection<? extends Carte> cartes, final Random alea) {
        this.cartes = new ArrayDeque<>(Objects.requireNonNull(cartes, "cartes"));
        this.alea = Objects.requireNonNull(alea, "alea");
    }

    /**
     * Crée une pioche dans l'ordre donné, avec un générateur aléatoire neuf.
     *
     * @param cartes cartes de la pioche, de la première à la dernière à tirer
     */
    public Pioche(final Collection<? extends Carte> cartes) {
        this(cartes, new Random());
    }

    /** Mélange les cartes restantes. */
    public void melanger() {
        final List<Carte> restantes = new ArrayList<>(cartes);
        Collections.shuffle(restantes, alea);
        cartes.clear();
        cartes.addAll(restantes);
    }

    /**
     * Retire et rend la carte du sommet de la pioche.
     *
     * @return la carte tirée
     * @throws PiocheException si la pioche est vide
     */
    public Carte tirerCarte() throws PiocheException {
        if (cartes.isEmpty()) {
            throw new PiocheException("La pioche est vide");
        }
        return cartes.removeFirst();
    }

    /**
     * Remet une carte sous la pioche : ce sera la dernière à être tirée.
     *
     * @param carte carte à remettre
     */
    public void remettreSous(final Carte carte) {
        cartes.addLast(Objects.requireNonNull(carte, "carte"));
    }

    /**
     * Indique si la pioche est épuisée.
     *
     * @return {@code true} s'il ne reste aucune carte
     */
    public boolean estVide() {
        return cartes.isEmpty();
    }

    /**
     * Donne le nombre de cartes restantes.
     *
     * @return le nombre de cartes dans la pioche
     */
    public int getNombreCartes() {
        return cartes.size();
    }
}

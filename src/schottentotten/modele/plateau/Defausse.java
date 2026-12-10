package schottentotten.modele.plateau;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import schottentotten.modele.cartes.Carte;
import java.io.Serializable;
/**
 * Pile des cartes défaussées, conservées dans l'ordre où elles ont été jetées.
 *
 * <p>La liste exposée est en lecture seule : seule {@link #defausser(Carte)} fait évoluer la
 * défausse.</p>
 */
public class Defausse implements Serializable{

    /** Cartes défaussées, de la plus ancienne à la plus récente. */
    private final List<Carte> cartes = new ArrayList<>();

    /** Crée une défausse vide. */
    public Defausse() {
        // Aucune initialisation : la liste des cartes est déjà vide.
    }

    /**
     * Ajoute une carte au-dessus de la défausse.
     *
     * @param carte carte à défausser
     */
    public void defausser(final Carte carte) {
        cartes.add(Objects.requireNonNull(carte, "carte"));
    }

    /**
     * Donne les cartes défaussées.
     *
     * @return une vue en lecture seule, de la plus ancienne à la plus récente
     */
    public List<Carte> getCartes() {
        return Collections.unmodifiableList(cartes);
    }
}

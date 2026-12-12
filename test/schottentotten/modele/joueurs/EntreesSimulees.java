package schottentotten.modele.joueurs;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Entrées simulées d'un joueur humain : une file de réponses et la liste des messages reçus. */
final class EntreesSimulees implements EntreesJoueur {

    /** Réponses restant à donner, dans l'ordre. */
    private final Deque<Integer> reponses = new ArrayDeque<>();

    /** Messages affichés au joueur. */
    private final List<String> messages = new ArrayList<>();

    /**
     * Prépare les réponses du joueur.
     *
     * @param valeurs réponses, dans l'ordre où le joueur est interrogé
     */
    EntreesSimulees(final int... valeurs) {
        for (final int valeur : valeurs) {
            reponses.add(valeur);
        }
    }

    @Override
    public void afficher(final String message) {
        messages.add(message);
    }

    @Override
    public int lireEntier() {
        return reponses.removeFirst();
    }

    /**
     * Indique si une réponse a été donnée à chaque question posée.
     *
     * @return {@code true} si toutes les réponses préparées ont servi
     */
    boolean toutesLesReponsesOntServi() {
        return reponses.isEmpty();
    }

    /**
     * Indique si un message affiché contient un extrait.
     *
     * @param extrait texte recherché
     * @return {@code true} si un message le contient
     */
    boolean afficheUnMessageContenant(final String extrait) {
        return messages.stream().anyMatch(m -> m.contains(extrait));
    }
}

package schottentotten.modele.plateau;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.cartes.Couleur;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.partie.Partie;

/** Tests de {@link Revendication}. */
class RevendicationTest {

    /** Joueur minimal, suffisant pour distinguer les deux côtés d'une borne. */
    private static final class JoueurDeTest extends Joueur {
        JoueurDeTest(final String nom) {
            super(nom);
        }

        @Override
        public void jouerTour(final Partie partie) {
            // Sans effet : ces tests ne jouent pas de tour.
        }
    }

    private Borne borne;
    private Joueur alice;
    private Joueur bruno;

    @BeforeEach
    void creerBorne() throws Exception {
        borne = new Borne(1);
        alice = new JoueurDeTest("Alice");
        bruno = new JoueurDeTest("Bruno");
    }

    private void poser(final Joueur joueur, final Couleur couleur, final int... forces) {
        for (final int force : forces) {
            borne.ajouterCarte(new CarteClan("test", couleur, force), joueur);
        }
    }

    /** Toutes les cartes Clan du jeu, sauf celles qui sont déjà sur la borne. */
    private List<CarteClan> cartesRestantes() {
        final List<CarteClan> restantes = new ArrayList<>();
        for (final Couleur couleur : Couleur.values()) {
            for (int force = 1; force <= 9; force++) {
                final int forceCourante = force;
                final boolean dejaPosee = List.of(alice, bruno).stream()
                        .flatMap(j -> borne.getCartesJoueur(j).stream())
                        .map(c -> (CarteClan) c)
                        .anyMatch(c -> c.getCouleur() == couleur && c.getForce() == forceCourante);
                if (!dejaPosee) {
                    restantes.add(new CarteClan("restante", couleur, force));
                }
            }
        }
        return restantes;
    }

    @Test
    void deuxCotesCompletsLeGagnantPeutRevendiquer() throws Exception {
        poser(alice, Couleur.ROUGE, 3, 4, 5);
        poser(bruno, Couleur.BLEU, 1, 5, 9);

        assertTrue(Revendication.estPossible(borne, alice, bruno, cartesRestantes()));
    }

    @Test
    void deuxCotesCompletsLePerdantNePeutPasRevendiquer() throws Exception {
        poser(alice, Couleur.ROUGE, 3, 4, 5);
        poser(bruno, Couleur.BLEU, 1, 5, 9);

        assertFalse(Revendication.estPossible(borne, bruno, alice, cartesRestantes()));
    }

    @Test
    void sansCoteCompletOnNeRevendiquePas() throws Exception {
        poser(alice, Couleur.ROUGE, 7, 8);

        assertFalse(Revendication.estPossible(borne, alice, bruno, cartesRestantes()));
    }

    @Test
    void uneBorneDejaRevendiqueeNeLEstPasDeNouveau() throws Exception {
        poser(alice, Couleur.ROUGE, 7, 8, 9);
        borne.revendiquer(bruno);

        assertFalse(Revendication.estPossible(borne, alice, bruno, cartesRestantes()));
    }

    @Test
    void uneSuiteCouleurAuPlusHautNePeutPasEtreBattueMemeSansCartesAdverses() throws Exception {
        poser(alice, Couleur.ROUGE, 7, 8, 9);

        assertTrue(Revendication.estPossible(borne, alice, bruno, cartesRestantes()));
    }

    @Test
    void uneFormationFaiblePeutEncoreEtreBattueDoncOnNeRevendiquePas() throws Exception {
        poser(alice, Couleur.ROUGE, 1, 2, 4);

        assertFalse(Revendication.estPossible(borne, alice, bruno, cartesRestantes()));
    }

    @Test
    void laPreuveNeSAppuieQueSurLesCartesRestantes() throws Exception {
        borne.ajouterCarte(new CarteClan("test", Couleur.ROUGE, 3), alice);
        borne.ajouterCarte(new CarteClan("test", Couleur.BLEU, 4), alice);
        borne.ajouterCarte(new CarteClan("test", Couleur.VERT, 5), alice);
        borne.ajouterCarte(new CarteClan("test", Couleur.JAUNE, 6), bruno);
        borne.ajouterCarte(new CarteClan("test", Couleur.MAUVE, 6), bruno);
        final List<CarteClan> peuDeCartes = List.of(new CarteClan("restante", Couleur.ORANGE, 8));
        final List<CarteClan> brelanPossible = List.of(
                new CarteClan("restante", Couleur.ORANGE, 8), new CarteClan("restante", Couleur.ROUGE, 6));

        assertTrue(Revendication.estPossible(borne, alice, bruno, peuDeCartes));
        assertFalse(Revendication.estPossible(borne, alice, bruno, brelanPossible));
    }

    @Test
    void uneEgaliteParfaiteProfiteAuJoueurQuiACompleteEnPremier() throws Exception {
        poser(alice, Couleur.ROUGE, 7, 8, 9);
        poser(bruno, Couleur.BLEU, 7, 8, 9);

        assertTrue(Revendication.estPossible(borne, alice, bruno, cartesRestantes()));
        assertFalse(Revendication.estPossible(borne, bruno, alice, cartesRestantes()));
    }
}

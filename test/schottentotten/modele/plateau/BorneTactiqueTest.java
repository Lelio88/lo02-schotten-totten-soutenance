package schottentotten.modele.plateau;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.cartes.Couleur;
import schottentotten.modele.cartes.ModeCombat;
import schottentotten.modele.cartes.Ruse;
import schottentotten.modele.cartes.TroupeElite;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.partie.Partie;

/** Tests des cartes Tactique sur une {@link Borne} : troupes d'élite et modes de combat. */
class BorneTactiqueTest {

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
    void creerBorne() {
        borne = new Borne(1);
        alice = new JoueurDeTest("Alice");
        bruno = new JoueurDeTest("Bruno");
    }

    private void poser(final Joueur joueur, final Couleur couleur, final int... forces) {
        for (final int force : forces) {
            borne.ajouterCarte(new CarteClan("test", couleur, force), joueur);
        }
    }

    @Test
    void unJokerPrendLaCouleurEtLaForceQueLeJoueurLuiDonne() throws Exception {
        poser(alice, Couleur.ROUGE, 3, 4);
        borne.ajouterCarte(new TroupeElite("Joker", Couleur.ROUGE, 5), alice);
        poser(bruno, Couleur.BLEU, 9, 8, 1);

        assertSame(alice, borne.evaluerGagnant());
    }

    @Test
    void unEspionSeComporteCommeUneCarteDeForceSept() throws Exception {
        poser(alice, Couleur.ROUGE, 7, 7);
        final TroupeElite espion = new TroupeElite("Espion");
        espion.setCouleur(Couleur.BLEU);
        borne.ajouterCarte(espion, alice);
        poser(bruno, Couleur.ROUGE, 1, 2, 4);

        assertSame(alice, borne.evaluerGagnant());
    }

    @Test
    void uneTroupeNonConfigureeNEstPasJouable() {
        assertFalse(new TroupeElite("Joker").estJouableSurBorne(borne, alice));
    }

    @Test
    void uneTroupeConfigureeEstJouable() {
        assertTrue(new TroupeElite("Joker", Couleur.ROUGE, 5).estJouableSurBorne(borne, alice));
    }

    @Test
    void colinMaillardIgnoreLesCombinaisons() throws Exception {
        borne.setModeCombat(ModeCombat.colinMaillard());
        poser(alice, Couleur.ROUGE, 1, 2, 3);
        poser(bruno, Couleur.BLEU, 9, 8, 1);

        assertSame(bruno, borne.evaluerGagnant());
    }

    @Test
    void combatDeBoueDemandeQuatreCartesParCote() throws Exception {
        borne.setModeCombat(ModeCombat.combatDeBoue());
        poser(alice, Couleur.ROUGE, 1, 2, 3);

        assertFalse(borne.estPleine(alice));
        assertEquals(4, borne.getCapacite());
        poser(alice, Couleur.ROUGE, 4);
        assertTrue(borne.estPleine(alice));
        assertFalse(borne.ajouterCarte(new CarteClan("test", Couleur.ROUGE, 5), alice));
    }

    @Test
    void combatDeBoueSurUnCoteDejaCompletRedonneLaMainAuPremierQuiCompleteQuatre()
            throws Exception {
        poser(alice, Couleur.ROUGE, 1, 2, 3);
        borne.setModeCombat(ModeCombat.combatDeBoue());
        poser(bruno, Couleur.BLEU, 5, 6, 7, 8);
        poser(alice, Couleur.ROUGE, 4);

        assertSame(bruno, borne.getPremierJoueurComplet());
    }

    @Test
    void uneBorneNAccepteQuUnSeulModeDeCombat() {
        borne.setModeCombat(ModeCombat.colinMaillard());

        assertThrows(IllegalStateException.class,
                () -> borne.setModeCombat(ModeCombat.combatDeBoue()));
    }

    @Test
    void uneBorneRevendiqueeRefuseUnModeDeCombat() throws Exception {
        borne.revendiquer(alice);

        assertThrows(IllegalStateException.class,
                () -> borne.setModeCombat(ModeCombat.colinMaillard()));
    }

    @Test
    void lesModesDeCombatNeSePosentPasSurUnCote() {
        assertFalse(borne.ajouterCarte(ModeCombat.colinMaillard(), alice));
        assertFalse(borne.ajouterCarte(new Ruse(Ruse.Type.BANSHEE), alice));
    }

    @Test
    void unModeDeCombatEstJouableUneSeuleFoisParBorne() {
        final ModeCombat mode = ModeCombat.colinMaillard();
        assertTrue(mode.estJouableSurBorne(borne, alice));

        borne.setModeCombat(mode);

        assertFalse(ModeCombat.combatDeBoue().estJouableSurBorne(borne, alice));
        assertSame(mode, borne.getModeCombat());
    }
}

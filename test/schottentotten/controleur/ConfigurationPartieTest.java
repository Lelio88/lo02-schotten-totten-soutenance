package schottentotten.controleur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import schottentotten.controleur.ConfigurationPartie.Comportement;
import schottentotten.controleur.ConfigurationPartie.Mode;
import schottentotten.modele.joueurs.EntreesJoueur;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.joueurs.JoueurPhysique;
import schottentotten.modele.joueurs.JoueurVirtuel;

/** Tests de la configuration de départ : quels joueurs elle crée. */
class ConfigurationPartieTest {

    /** Entrées sans effet : ces tests ne jouent aucun tour. */
    private static final EntreesJoueur ENTREES = new EntreesJoueur() {
        @Override
        public void afficher(final String message) {
            // Sans effet.
        }

        @Override
        public int lireEntier() {
            return 0;
        }
    };

    private static ConfigurationPartie nouvelle(final Mode mode) {
        return ConfigurationPartie.nouvelle(mode, "Alice", "Bruno", Comportement.AGRESSIF,
                Comportement.DEFENSIF, true, false);
    }

    @Test
    void unJoueurContreUnBotCreeUnHumainPuisUnBot() {
        final Joueur[] joueurs = nouvelle(Mode.JOUEUR_CONTRE_BOT).creerJoueurs(ENTREES);

        assertTrue(joueurs[0] instanceof JoueurPhysique);
        assertEquals("Alice", joueurs[0].getNom());
        assertTrue(joueurs[1] instanceof JoueurVirtuel);
        assertEquals("Bot", joueurs[1].getNom());
    }

    @Test
    void deuxJoueursCreentDeuxHumains() {
        final Joueur[] joueurs = nouvelle(Mode.JOUEUR_CONTRE_JOUEUR).creerJoueurs(ENTREES);

        assertTrue(joueurs[0] instanceof JoueurPhysique);
        assertTrue(joueurs[1] instanceof JoueurPhysique);
        assertEquals("Bruno", joueurs[1].getNom());
    }

    @Test
    void deuxBotsCreentDeuxJoueursVirtuelsNommes() {
        final Joueur[] joueurs = nouvelle(Mode.BOT_CONTRE_BOT).creerJoueurs(ENTREES);

        assertTrue(joueurs[0] instanceof JoueurVirtuel);
        assertTrue(joueurs[1] instanceof JoueurVirtuel);
        assertEquals("Bot 1", joueurs[0].getNom());
        assertEquals("Bot 2", joueurs[1].getNom());
    }

    @Test
    void unNomVideRecoitUnNomParDefaut() {
        final ConfigurationPartie configuration = ConfigurationPartie.nouvelle(
                Mode.JOUEUR_CONTRE_JOUEUR, "  ", null, Comportement.DEFENSIF,
                Comportement.DEFENSIF, false, false);

        final Joueur[] joueurs = configuration.creerJoueurs(ENTREES);

        assertEquals("Joueur 1", joueurs[0].getNom());
        assertEquals("Joueur 2", joueurs[1].getNom());
    }

    @Test
    void lesOptionsSontConservees() {
        final ConfigurationPartie configuration = nouvelle(Mode.BOT_CONTRE_BOT);

        assertTrue(configuration.isVarianteTactique());
        assertFalse(configuration.isExtensions());
        assertFalse(configuration.isChargement());
    }

    @Test
    void laConfigurationDeChargementLeSignale() {
        assertTrue(ConfigurationPartie.chargement().isChargement());
    }
}

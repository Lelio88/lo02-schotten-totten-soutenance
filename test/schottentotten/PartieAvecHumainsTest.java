package schottentotten;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import schottentotten.controleur.ControleurPartie;
import schottentotten.modele.joueurs.EntreesAutomatiques;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.joueurs.JoueurPhysique;
import schottentotten.modele.joueurs.JoueurVirtuel;
import schottentotten.modele.joueurs.StrategieDefensive;
import schottentotten.modele.joueurs.StrategieOffensive;
import schottentotten.modele.partie.EvenementPartie;
import schottentotten.modele.partie.Partie;
import schottentotten.persistance.GestionSauvegarde;

/** Parties entières jouées par des humains simulés, avec la boucle de {@link Main}. */
class PartieAvecHumainsTest {

    private Joueur jouer(final Joueur premier, final Joueur second, final boolean tactique,
            final boolean extensions) throws Exception {
        final ControleurPartie controleur = new ControleurPartie(Partie.getInstance());
        final AtomicInteger tours = new AtomicInteger();
        controleur.ajouterObservateur((p, e) -> {
            if (e == EvenementPartie.TOUR_TERMINE) {
                tours.incrementAndGet();
            }
        });
        controleur.demarrer(premier, second, tactique, extensions);
        final Joueur vainqueur = Main.jouerPartie(controleur);
        assertTrue(tours.get() > 0);
        return vainqueur;
    }

    private static JoueurPhysique humain(final String nom) {
        final JoueurPhysique joueur = new JoueurPhysique(nom, null);
        joueur.setEntrees(new EntreesAutomatiques(joueur));
        return joueur;
    }

    @RepeatedTest(20)
    void unHumainContreUnBotJoueJusquAuBout() {
        assertDoesNotThrow(() -> jouer(humain("Humain"),
                new JoueurVirtuel("Bot", new StrategieOffensive()), false, false));
    }

    @RepeatedTest(20)
    void unHumainContreUnBotAvecVarianteEtExtensionsJoueJusquAuBout() {
        assertDoesNotThrow(() -> jouer(humain("Humain"),
                new JoueurVirtuel("Bot", new StrategieDefensive()), true, true));
    }

    @RepeatedTest(20)
    void deuxHumainsJouentJusquAuBout() {
        assertDoesNotThrow(() -> jouer(humain("Alice"), humain("Bob"), false, false));
    }

    @Test
    void uneVictoireEstDesigneeQuandLaPartieSeTermineNormalement() throws Exception {
        Joueur vainqueur = null;
        for (int essai = 0; essai < 20 && vainqueur == null; essai++) {
            vainqueur = jouer(humain("Alice"), humain("Bob"), false, false);
        }
        assertNotNull(vainqueur, "sur vingt parties, au moins une désigne un vainqueur");
    }

    @Test
    void uneSauvegardeDuHumainSeChargeEtLaPartieSeTermine(@TempDir final Path dossier)
            throws Exception {
        final JoueurPhysique alice = humain("Alice");
        final ControleurPartie controleur = new ControleurPartie(Partie.getInstance());
        controleur.demarrer(alice, new JoueurVirtuel("Bot", new StrategieOffensive()), false, false);
        for (int tour = 0; tour < 6; tour++) {
            controleur.jouerTour();
        }
        final String fichier = new File(dossier.toFile(), "partie.ser").getPath();
        GestionSauvegarde.sauvegarder(Partie.getInstance(), fichier);

        GestionSauvegarde.charger(fichier);

        for (final Joueur joueur : controleur.getPartie().getJoueurs()) {
            if (joueur instanceof JoueurPhysique) {
                ((JoueurPhysique) joueur).setEntrees(new EntreesAutomatiques((JoueurPhysique) joueur));
            }
        }
        assertDoesNotThrow(() -> Main.jouerPartie(controleur));
    }
}

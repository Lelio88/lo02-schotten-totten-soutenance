package schottentotten.persistance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import schottentotten.controleur.ControleurPartie;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.cartes.CarteCombattante;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.joueurs.JoueurVirtuel;
import schottentotten.modele.joueurs.StrategieDefensive;
import schottentotten.modele.joueurs.StrategieOffensive;
import schottentotten.modele.partie.EvenementPartie;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;

/** Tests de la sauvegarde et du chargement d'une partie. */
class GestionSauvegardeTest {

    /** Nombre de tours joués avant de sauvegarder : la partie est en cours. */
    private static final int TOURS_AVANT_SAUVEGARDE = 6;

    @TempDir
    Path dossier;

    private static ControleurPartie demarrerPartie() throws Exception {
        final ControleurPartie controleur = new ControleurPartie(Partie.getInstance());
        controleur.demarrer(new JoueurVirtuel("Bot 1", new StrategieOffensive()),
                new JoueurVirtuel("Bot 2", new StrategieDefensive()), true, true);
        return controleur;
    }

    private static String decrire(final Carte carte) {
        if (carte instanceof CarteCombattante) {
            final CarteCombattante c = (CarteCombattante) carte;
            return carte.getNom() + ":" + c.getCouleur() + ":" + c.getForce();
        }
        return carte.getNom();
    }

    /** Photographie lisible de la partie : deux parties égales ont la même photographie. */
    private static List<String> photographier(final Partie partie) {
        final List<String> photo = new ArrayList<>();
        photo.add("actuel=" + partie.getJoueurActuel().getNom());
        photo.add("pioche=" + partie.getPioche().getNombreCartes());
        photo.add("piocheTactique=" + partie.getPiocheTactique().getNombreCartes());
        for (final Joueur joueur : partie.getJoueurs()) {
            final List<String> main = new ArrayList<>();
            joueur.getMain().forEach(c -> main.add(decrire(c)));
            photo.add(joueur.getNom() + " main=" + main
                    + " tactiques=" + partie.nombreTactiquesJouees(joueur));
        }
        for (final Borne borne : partie.getBornes()) {
            final StringBuilder ligne = new StringBuilder("borne " + borne.getNumero());
            ligne.append(" mode=").append(borne.getModeCombat() == null
                    ? "-" : borne.getModeCombat().getNom());
            ligne.append(" par=").append(borne.getRevendiqueePar() == null
                    ? "-" : borne.getRevendiqueePar().getNom());
            for (final Joueur joueur : partie.getJoueurs()) {
                final List<String> cartes = new ArrayList<>();
                borne.getCartesJoueur(joueur).forEach(c -> cartes.add(decrire(c)));
                ligne.append(' ').append(joueur.getNom()).append(cartes);
            }
            photo.add(ligne.toString());
        }
        return photo;
    }

    @RepeatedTest(10)
    void unePartieSauvegardeeEtRechargeeEstIdentique() throws Exception {
        final ControleurPartie controleur = demarrerPartie();
        for (int i = 0; i < TOURS_AVANT_SAUVEGARDE; i++) {
            controleur.jouerTour();
        }
        final String fichier = dossier.resolve("partie.ser").toString();
        final List<String> avant = photographier(controleur.getPartie());

        controleur.sauvegarder(fichier);
        demarrerPartie();
        controleur.charger(fichier);

        assertEquals(avant, photographier(controleur.getPartie()));
    }

    @Test
    void unePartieRechargeeSeJoueJusquAuBout() throws Exception {
        final ControleurPartie controleur = demarrerPartie();
        for (int i = 0; i < TOURS_AVANT_SAUVEGARDE; i++) {
            controleur.jouerTour();
        }
        final String fichier = dossier.resolve("partie.ser").toString();
        controleur.sauvegarder(fichier);
        demarrerPartie();
        controleur.charger(fichier);

        schottentotten.Main.jouerPartie(controleur);

        assertTrue(controleur.getPartie().getVainqueur() != null
                || controleur.getPartie().getPioche().estVide());
    }

    @Test
    void lesVuesRestentBrancheesApresUnChargement() throws Exception {
        final ControleurPartie controleur = demarrerPartie();
        final String fichier = dossier.resolve("partie.ser").toString();
        controleur.sauvegarder(fichier);
        final AtomicInteger initialisations = new AtomicInteger();
        controleur.ajouterObservateur((p, e) -> {
            if (e == EvenementPartie.PARTIE_INITIALISEE) {
                initialisations.incrementAndGet();
            }
        });

        controleur.charger(fichier);

        assertEquals(1, initialisations.get());
    }

    @Test
    void unFichierAbsentEstRefuse() throws Exception {
        demarrerPartie();
        final String absent = dossier.resolve("absent.ser").toString();

        assertThrows(IOException.class, () -> GestionSauvegarde.charger(absent));
    }
}

package schottentotten.modele.partie;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.cartes.Couleur;
import schottentotten.modele.exceptions.CoupInvalideException;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.plateau.Borne;
import schottentotten.modele.plateau.Defausse;
import schottentotten.modele.plateau.Pioche;
import schottentotten.modele.exceptions.PiocheException;
import schottentotten.modele.exceptions.RevendicationInvalideException;
import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.plateau.Revendication;

/**
 * Partie de Schotten Totten : plateau, pioche, défausse, joueurs et déroulement des tours.
 *
 * <p>Patron Singleton : il n'existe qu'une partie à la fois, obtenue par {@link #getInstance()}.
 * Choix non évident : une nouvelle partie réinitialise l'instance existante
 * ({@link #initialiserPartie(Joueur, Joueur)}) au lieu d'en créer une autre, ce qui garde la
 * partie accessible de partout sans la transmettre.</p>
 *
 * <p>Invariants : une fois initialisée, la partie compte {@value #NOMBRE_BORNES} bornes et deux
 * joueurs distincts ; ce package ne connaît aucune vue.</p>
 *
 * <p>Patron Observer : les vues s'abonnent par {@link #ajouterObservateur(ObservateurPartie)} et
 * reçoivent un {@link EvenementPartie} après chaque changement. Les abonnés survivent à une
 * nouvelle partie : une vue reste branchée d'une partie à l'autre.</p>
 */
public final class Partie {

    /** Nombre de bornes de la frontière. */
    public static final int NOMBRE_BORNES = 9;

    /** Nombre de cartes en main au début de la partie. */
    public static final int CARTES_EN_MAIN = 6;

    /** Nombre de bornes qui font gagner, où qu'elles soient. */
    public static final int BORNES_POUR_GAGNER = 5;

    /** Nombre de bornes adjacentes qui font gagner. */
    public static final int BORNES_ADJACENTES_POUR_GAGNER = 3;

    /** Force de la plus faible carte Clan. */
    private static final int FORCE_MIN = 1;

    /** Force de la plus forte carte Clan. */
    private static final int FORCE_MAX = 9;

    /** Instance unique, créée au premier appel de {@link #getInstance()}. */
    private static Partie instance;

    /** Bornes de la frontière, de la première à la dernière. */
    private List<Borne> bornes = new ArrayList<>();

    /** Les cinquante-quatre cartes Clan de la partie, posées ou non. */
    private List<CarteClan> cartesClan = new ArrayList<>();

    /** Pioche de la partie, absente tant qu'elle n'est pas initialisée. */
    private Pioche pioche;

    /** Défausse de la partie, absente tant qu'elle n'est pas initialisée. */
    private Defausse defausse;

    /** Les deux joueurs, dans l'ordre de jeu. */
    private List<Joueur> joueurs = new ArrayList<>();

    /** Joueur dont c'est le tour, absent tant que la partie n'est pas initialisée. */
    private Joueur joueurActuel;

    /** Vues abonnées ; liste à copie à l'écriture, car un abonné peut se retirer en réagissant. */
    private final List<ObservateurPartie> observateurs = new CopyOnWriteArrayList<>();

    /** Constructeur privé : seule {@link #getInstance()} crée la partie. */
    private Partie() {
        // Rien à initialiser : l'état est posé par initialiserPartie.
    }

    /**
     * Donne l'unique partie, en la créant au premier appel.
     *
     * @return la partie
     */
    public static synchronized Partie getInstance() {
        if (instance == null) {
            instance = new Partie();
        }
        return instance;
    }

    /**
     * Prépare une nouvelle partie : bornes vides, pioche mélangée des cartes Clan, défausse vide,
     * {@value #CARTES_EN_MAIN} cartes par joueur. Le premier joueur commence.
     *
     * @param premier joueur qui commence
     * @param second autre joueur
     * @throws NullPointerException si un joueur est absent
     * @throws IllegalArgumentException si les joueurs sont identiques ou ont déjà des cartes en main
     */
    public void initialiserPartie(final Joueur premier, final Joueur second) throws PiocheException{
        Objects.requireNonNull(premier, "premier");
        Objects.requireNonNull(second, "second");
        if (premier == second) {
            throw new IllegalArgumentException("Une partie se joue avec deux joueurs différents");
        }
        if (!premier.getMain().isEmpty() || !second.getMain().isEmpty()) {
            throw new IllegalArgumentException("Les joueurs doivent commencer avec une main vide");
        }
        bornes = new ArrayList<>();
        for (int numero = 1; numero <= NOMBRE_BORNES; numero++) {
            bornes.add(new Borne(numero));
        }
        cartesClan = creerCartesClan();
        pioche = new Pioche(cartesClan);
        pioche.melanger();
        defausse = new Defausse();
        joueurs = new ArrayList<>(List.of(premier, second));
        for (int i = 0; i < CARTES_EN_MAIN; i++) {
            for (final Joueur joueur : joueurs) {
                joueur.piocher(pioche);
            }
        }
        joueurActuel = premier;
        notifier(EvenementPartie.PARTIE_INITIALISEE);
    }

    /**
     * Fait jouer le joueur actuel, puis donne la main à l'autre joueur si la partie continue.
     *
     * @throws IllegalStateException si la partie n'est pas initialisée
     */
    public void jouerTour() throws SchottenTottenException{
        if (joueurActuel == null) {
            throw new IllegalStateException("La partie n'est pas initialisée");
        }
        joueurActuel.jouerTour(this);
        if (verifierFinPartie()) {
            notifier(EvenementPartie.PARTIE_TERMINEE);
        } else {
            changerJoueur();
            notifier(EvenementPartie.TOUR_TERMINE);
        }
    }

    /** Donne la main à l'autre joueur. */
    public void changerJoueur() {
        joueurActuel = joueurs.get(0) == joueurActuel ? joueurs.get(1) : joueurs.get(0);
    }

    /**
     * Indique si la partie est terminée.
     *
     * @return {@code true} si un joueur possède {@value #BORNES_POUR_GAGNER} bornes ou
     *         {@value #BORNES_ADJACENTES_POUR_GAGNER} bornes adjacentes
     */
    public boolean verifierFinPartie() {
        return getVainqueur() != null;
    }

    /**
     * Revendique une borne pour un joueur si les règles le permettent.
     *
     * @param borne borne visée
     * @param joueur joueur qui revendique
     * @return {@code true} si la borne lui est attribuée, {@code false} si la revendication est
     *         refusée (la borne reste inchangée)
     * @throws RevendicationInvalideException si la borne ne peut être évaluée ou attribuée
     * @throws IllegalArgumentException si le joueur ne participe pas à la partie
     * @throws IllegalStateException si la partie n'est pas initialisée
     */
    public boolean revendiquerBorne(final Borne borne, final Joueur joueur)
            throws RevendicationInvalideException {
        if (joueurActuel == null) {
            throw new IllegalStateException("La partie n'est pas initialisée");
        }
        if (!joueurs.contains(joueur)) {
            throw new IllegalArgumentException("Ce joueur ne participe pas à la partie");
        }
        final Joueur adversaire = joueurs.get(0) == joueur ? joueurs.get(1) : joueurs.get(0);
        if (!Revendication.estPossible(borne, joueur, adversaire, cartesNonPosees())) {
            return false;
        }
        borne.revendiquer(joueur);
        notifier(EvenementPartie.BORNE_REVENDIQUEE);
        return true;
    }

    /**
     * Pose une carte de la main d'un joueur sur une borne, puis prévient les vues.
     *
     * @param joueur joueur qui pose la carte
     * @param carte carte à poser, qui doit être dans sa main
     * @param borne borne visée
     * @throws CoupInvalideException si le coup est refusé (carte absente de la main, non jouable
     *         ici, côté plein ou borne revendiquée) ; la partie reste inchangée
     * @throws IllegalStateException si la partie n'est pas initialisée
     */
    public void poserCarte(final Joueur joueur, final Carte carte, final Borne borne)
            throws CoupInvalideException {
        if (joueurActuel == null) {
            throw new IllegalStateException("La partie n'est pas initialisée");
        }
        joueur.jouerCarte(carte, borne);
        notifier(EvenementPartie.CARTE_POSEE);
    }

    /**
     * Abonne une vue aux changements de la partie.
     *
     * @param observateur vue à prévenir
     * @throws NullPointerException si l'observateur est absent
     */
    public void ajouterObservateur(final ObservateurPartie observateur) {
        observateurs.add(Objects.requireNonNull(observateur, "observateur"));
    }

    /**
     * Désabonne une vue ; sans effet si elle n'était pas abonnée.
     *
     * @param observateur vue à ne plus prévenir
     */
    public void retirerObservateur(final ObservateurPartie observateur) {
        observateurs.remove(observateur);
    }

    /**
     * Prévient les vues abonnées d'un changement.
     *
     * @param evenement nature du changement
     */
    private void notifier(final EvenementPartie evenement) {
        for (final ObservateurPartie observateur : observateurs) {
            observateur.miseAJour(this, evenement);
        }
    }

    /**
     * Désigne le vainqueur de la partie.
     *
     * @return le joueur qui a gagné, ou {@code null} si la partie continue
     */
    public Joueur getVainqueur() {
        for (final Joueur joueur : joueurs) {
            if (possedeAssezDeBornes(joueur) || possedeBornesAdjacentes(joueur)) {
                return joueur;
            }
        }
        return null;
    }

    /**
     * Donne les bornes de la frontière.
     *
     * @return une vue en lecture seule des bornes, de la première à la dernière
     */
    public List<Borne> getBornes() {
        return Collections.unmodifiableList(bornes);
    }

    /**
     * Donne la pioche.
     *
     * @return la pioche, ou {@code null} si la partie n'est pas initialisée
     */
    public Pioche getPioche() {
        return pioche;
    }

    /**
     * Donne la défausse.
     *
     * @return la défausse, ou {@code null} si la partie n'est pas initialisée
     */
    public Defausse getDefausse() {
        return defausse;
    }

    /**
     * Donne les deux joueurs.
     *
     * @return une vue en lecture seule des joueurs, dans l'ordre de jeu
     */
    public List<Joueur> getJoueurs() {
        return Collections.unmodifiableList(joueurs);
    }

    /**
     * Donne le joueur dont c'est le tour.
     *
     * @return le joueur actuel, ou {@code null} si la partie n'est pas initialisée
     */
    public Joueur getJoueurActuel() {
        return joueurActuel;
    }

    /**
     * Crée les cartes Clan du jeu : chaque couleur avec chaque force.
     *
     * @return les cartes, rangées par couleur puis par force
     */
    private static List<CarteClan> creerCartesClan() {
        final List<CarteClan> cartes = new ArrayList<>();
        for (final Couleur couleur : Couleur.values()) {
            for (int force = FORCE_MIN; force <= FORCE_MAX; force++) {
                cartes.add(new CarteClan(couleur + " " + force, couleur, force));
            }
        }
        return cartes;
    }

    /**
     * Donne les cartes Clan qui ne sont posées sur aucune borne, main des joueurs comprise.
     *
     * @return ces cartes, dans l'ordre de création
     */
    private List<CarteClan> cartesNonPosees() {
        final Set<Carte> posees = Collections.newSetFromMap(new IdentityHashMap<>());
        for (final Borne borne : bornes) {
            for (final Joueur joueur : joueurs) {
                posees.addAll(borne.getCartesJoueur(joueur));
            }
        }
        return cartesClan.stream().filter(c -> !posees.contains(c)).collect(Collectors.toList());
    }

    private boolean possedeAssezDeBornes(final Joueur joueur) {
        return bornes.stream().filter(b -> b.getRevendiqueePar() == joueur).count()
                >= BORNES_POUR_GAGNER;
    }

    private boolean possedeBornesAdjacentes(final Joueur joueur) {
        int suite = 0;
        for (final Borne borne : bornes) {
            suite = borne.getRevendiqueePar() == joueur ? suite + 1 : 0;
            if (suite >= BORNES_ADJACENTES_POUR_GAGNER) {
                return true;
            }
        }
        return false;
    }
}

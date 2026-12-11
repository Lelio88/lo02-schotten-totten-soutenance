package schottentotten.modele.partie;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.cartes.CartePillage;
import schottentotten.modele.cartes.CarteEchange;
import schottentotten.modele.cartes.CarteTactique;
import schottentotten.modele.cartes.ModeCombat;
import schottentotten.modele.cartes.Ruse;
import schottentotten.modele.cartes.TroupeElite;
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
import schottentotten.modele.cartes.CarteExtension;
import java.io.Serializable;

/**
 * Partie de Schotten Totten : plateau, pioche, défausse, joueurs et déroulement
 * des tours.
 *
 * <p>
 * Patron Singleton : il n'existe qu'une partie à la fois, obtenue par
 * {@link #getInstance()}.
 * Choix non évident : une nouvelle partie réinitialise l'instance existante
 * ({@link #initialiserPartie(Joueur, Joueur)}) au lieu d'en créer une autre, ce
 * qui garde la
 * partie accessible de partout sans la transmettre.
 * </p>
 *
 * <p>
 * Invariants : une fois initialisée, la partie compte {@value #NOMBRE_BORNES}
 * bornes et deux
 * joueurs distincts ; ce package ne connaît aucune vue.
 * </p>
 *
 * <p>
 * Patron Observer : les vues s'abonnent par
 * {@link #ajouterObservateur(ObservateurPartie)} et
 * reçoivent un {@link EvenementPartie} après chaque changement. Les abonnés
 * survivent à une
 * nouvelle partie : une vue reste branchée d'une partie à l'autre.
 * </p>
 */
public final class Partie implements Serializable {

    /** Nombre de bornes de la frontière. */
    public static final int NOMBRE_BORNES = 9;

    /** Nombre de cartes en main au début de la partie. */
    public static final int CARTES_EN_MAIN = 6;

    /** Nombre de cartes en main au début d'une partie avec la variante tactique. */
    public static final int CARTES_EN_MAIN_TACTIQUE = 7;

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

    /** Pioche des cartes Tactique, vide si la variante tactique n'est pas jouée. */
    private Pioche piocheTactique;

    /**
     * Nombre de cartes Tactique jouées par chaque joueur depuis le début de la
     * partie.
     */
    private final Map<Joueur, Integer> tactiquesJouees = new HashMap<>();

    /** Défausse de la partie, absente tant qu'elle n'est pas initialisée. */
    private Defausse defausse;

    /** Les deux joueurs, dans l'ordre de jeu. */
    private List<Joueur> joueurs = new ArrayList<>();

    /**
     * Joueur dont c'est le tour, absent tant que la partie n'est pas initialisée.
     */
    private Joueur joueurActuel;

    /**
     * Vues abonnées ; liste à copie à l'écriture, car un abonné peut se retirer en
     * réagissant.
     */
    private final transient List<ObservateurPartie> observateurs = new CopyOnWriteArrayList<>();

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
     * Prépare une nouvelle partie : bornes vides, pioche mélangée des cartes Clan,
     * défausse vide,
     * {@value #CARTES_EN_MAIN} cartes par joueur. Le premier joueur commence.
     *
     * @param premier joueur qui commence
     * @param second  autre joueur
     * @throws PiocheException          si la pioche ne suffit pas à distribuer les
     *                                  mains
     * @throws NullPointerException     si un joueur est absent
     * @throws IllegalArgumentException si les joueurs sont identiques ou ont déjà
     *                                  des cartes en main
     */
    public void initialiserPartie(final Joueur premier, final Joueur second) throws PiocheException {
        initialiserPartie(premier, second, false);
    }

    /**
     * Prépare une nouvelle partie, avec ou sans la variante tactique.
     *
     * <p>
     * Avec la variante, les dix cartes Tactique forment une seconde pioche et
     * chaque joueur
     * reçoit {@value #CARTES_EN_MAIN_TACTIQUE} cartes Clan au lieu de
     * {@value #CARTES_EN_MAIN}.
     * </p>
     *
     * @param premier          joueur qui commence
     * @param second           autre joueur
     * @param varianteTactique {@code true} pour jouer avec les cartes Tactique
     * @throws PiocheException          si la pioche ne suffit pas à distribuer les
     *                                  mains
     * @throws NullPointerException     si un joueur est absent
     * @throws IllegalArgumentException si les joueurs sont identiques ou ont déjà
     *                                  des cartes en main
     */
    public void initialiserPartie(final Joueur premier, final Joueur second,
            final boolean varianteTactique) throws PiocheException {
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
        piocheTactique = new Pioche(varianteTactique ? creerCartesTactique() : List.of());
        piocheTactique.melanger();
        tactiquesJouees.clear();
        final int cartesEnMain = varianteTactique ? CARTES_EN_MAIN_TACTIQUE : CARTES_EN_MAIN;
        for (int i = 0; i < cartesEnMain; i++) {
            for (final Joueur joueur : joueurs) {
                joueur.piocher(pioche);
            }
        }
        joueurActuel = premier;
        notifier(EvenementPartie.PARTIE_INITIALISEE);
    }

    /**
     * Prépare une nouvelle partie, avec ou sans la variante tactique et les cartes d'extension.
     *
     * <p>Les extensions ajoutent à la pioche deux cartes Pillage et deux cartes Échange, puis la
     * pioche est de nouveau mélangée.</p>
     *
     * @param premier joueur qui commence
     * @param second autre joueur
     * @param varianteTactique {@code true} pour jouer avec les cartes Tactique
     * @param avecExtensions {@code true} pour ajouter les cartes d'extension à la pioche
     * @throws PiocheException si la pioche ne suffit pas à distribuer les mains
     */
    public void initialiserPartie(final Joueur premier, final Joueur second,
            final boolean varianteTactique, final boolean avecExtensions) throws PiocheException {
        initialiserPartie(premier, second, varianteTactique);
        if (avecExtensions) {
            List<Carte> cartes = new ArrayList<>();
            while (!pioche.estVide()) {
                cartes.add(pioche.tirerCarte());
            }
            cartes.add(new CartePillage());
            cartes.add(new CartePillage());
            cartes.add(new CarteEchange());
            cartes.add(new CarteEchange());
            pioche = new Pioche(cartes);
            pioche.melanger();
        }
    }

    /**
     * Fait jouer le joueur actuel, puis donne la main à l'autre joueur si la partie
     * continue.
     *
     * @throws SchottenTottenException si le tour du joueur échoue
     * @throws IllegalStateException si la partie n'est pas initialisée
     */
    public void jouerTour() throws SchottenTottenException {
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
     * @return {@code true} si un joueur possède {@value #BORNES_POUR_GAGNER} bornes
     *         ou
     *         {@value #BORNES_ADJACENTES_POUR_GAGNER} bornes adjacentes
     */
    public boolean verifierFinPartie() {
        return getVainqueur() != null;
    }

    /**
     * Revendique une borne pour un joueur si les règles le permettent.
     *
     * @param borne  borne visée
     * @param joueur joueur qui revendique
     * @return {@code true} si la borne lui est attribuée, {@code false} si la
     *         revendication est
     *         refusée (la borne reste inchangée)
     * @throws RevendicationInvalideException si la borne ne peut être évaluée ou
     *                                        attribuée
     * @throws IllegalArgumentException       si le joueur ne participe pas à la
     *                                        partie
     * @throws IllegalStateException          si la partie n'est pas initialisée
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
     * @param carte  carte à poser, qui doit être dans sa main
     * @param borne  borne visée
     * @throws CoupInvalideException si le coup est refusé (carte absente de la
     *                               main, non jouable
     *                               ici, côté plein ou borne revendiquée) ; la
     *                               partie reste inchangée
     * @throws IllegalStateException si la partie n'est pas initialisée
     */
    public void poserCarte(final Joueur joueur, final Carte carte, final Borne borne)
            throws CoupInvalideException {
        if (joueurActuel == null) {
            throw new IllegalStateException("La partie n'est pas initialisée");
        }
        if (carte instanceof CarteExtension) {
            jouerExtension(joueur, (CarteExtension) carte, borne);
        } else if (carte instanceof CarteTactique) {
            jouerTactique(joueur, (CarteTactique) carte, borne);
        } else {
            joueur.jouerCarte(carte, borne);
        }
        notifier(EvenementPartie.CARTE_POSEE);
    }

    private void jouerExtension(final Joueur joueur, final CarteExtension carte, final Borne borne)
            throws CoupInvalideException {
        if (borne == null || !joueur.getMain().contains(carte)
                || !carte.estJouableSurBorne(borne, joueur)) {
            throw new CoupInvalideException("Impossible de jouer " + carte.getNom() + ".");
        }
        try {
            carte.appliquerEffet(this, joueur, adversaireDe(joueur));
        } catch (CoupInvalideException e) {
            throw e;
        } catch (SchottenTottenException e) {
            throw new CoupInvalideException(e.getMessage());
        }
        joueur.getMain().remove(carte);
        defausse.defausser(carte);
    }

    /**
     * Joue une carte Tactique : une troupe d'élite se pose comme une carte Clan, un
     * mode de combat
     * reste à côté de la borne et une ruse agit puis rejoint la défausse.
     *
     * @param joueur joueur qui joue la carte
     * @param carte  carte Tactique de sa main
     * @param borne  borne visée (pour une ruse, celle où se trouve la carte visée)
     * @throws CoupInvalideException si le coup est refusé ; la partie reste
     *                               inchangée
     */
    private void jouerTactique(final Joueur joueur, final CarteTactique carte, final Borne borne)
            throws CoupInvalideException {
        if (!peutJouerTactique(joueur)) {
            throw new CoupInvalideException(
                    joueur.getNom() + " a déjà joué plus de cartes Tactique que son adversaire.");
        }
        if (carte instanceof TroupeElite) {
            joueur.jouerCarte(carte, borne);
        } else {
            jouerModeOuRuse(joueur, carte, borne);
        }
        tactiquesJouees.merge(joueur, 1, Integer::sum);
    }

    /**
     * Joue un mode de combat ou une ruse de la main d'un joueur.
     *
     * @param joueur joueur qui joue la carte
     * @param carte  mode de combat ou ruse
     * @param borne  borne visée
     * @throws CoupInvalideException si la carte n'est pas en main ou n'est pas
     *                               jouable
     */
    private void jouerModeOuRuse(final Joueur joueur, final CarteTactique carte, final Borne borne)
            throws CoupInvalideException {
        if (borne == null || !joueur.getMain().contains(carte)
                || !carte.estJouableSurBorne(borne, joueur)) {
            throw new CoupInvalideException("Impossible de jouer " + carte.getNom() + ".");
        }
        try {
            carte.appliquerEffet(borne, this);
        } catch (CoupInvalideException e) {
            throw e;
        } catch (SchottenTottenException e) {
            throw new CoupInvalideException(e.getMessage());
        }
        joueur.getMain().remove(carte);
        if (carte instanceof Ruse) {
            defausse.defausser(carte);
        }
    }

    /**
     * Indique si un joueur peut encore jouer une carte Tactique : il n'en a jamais joué plus que
     * son adversaire.
     *
     * @param joueur joueur concerné
     * @return {@code true} si une carte Tactique lui est permise
     */
    public boolean peutJouerTactique(final Joueur joueur) {
        return nombreTactiquesJouees(joueur) <= nombreTactiquesJouees(adversaireDe(joueur));
    }

    /**
     * Donne le nombre de cartes Tactique qu'un joueur a jouées.
     *
     * @param joueur joueur concerné
     * @return ce nombre, zéro au début de la partie
     */
    public int nombreTactiquesJouees(final Joueur joueur) {
        return tactiquesJouees.getOrDefault(joueur, 0);
    }

    /**
     * Donne la pioche des cartes Tactique.
     *
     * @return la pioche, vide si la variante tactique n'est pas jouée, ou
     *         {@code null} si la
     *         partie n'est pas initialisée
     */
    public Pioche getPiocheTactique() {
        return piocheTactique;
    }

    private Joueur adversaireDe(final Joueur joueur) {
        return joueurs.get(0) == joueur ? joueurs.get(1) : joueurs.get(0);
    }

    /**
     * Crée les dix cartes Tactique du jeu.
     *
     * @return deux jokers, un espion, un porte-bouclier, deux modes de combat et
     *         quatre ruses
     */
    private static List<CarteTactique> creerCartesTactique() {
        final List<CarteTactique> cartes = new ArrayList<>();
        cartes.add(new TroupeElite("Joker"));
        cartes.add(new TroupeElite("Joker"));
        cartes.add(new TroupeElite("Espion"));
        cartes.add(new TroupeElite("Porte-Bouclier"));
        cartes.add(ModeCombat.colinMaillard());
        cartes.add(ModeCombat.combatDeBoue());
        for (final Ruse.Type type : Ruse.Type.values()) {
            cartes.add(new Ruse(type));
        }
        return cartes;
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
     * Donne les cartes Clan qui ne sont posées sur aucune borne, main des joueurs
     * comprise.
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
        return bornes.stream().filter(b -> b.getRevendiqueePar() == joueur).count() >= BORNES_POUR_GAGNER;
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

    /**
     * Recopie l'état d'une autre partie dans celle-ci, en gardant les vues abonnées. Sert au
     * chargement d'une sauvegarde : le Singleton garde son instance.
     *
     * @param autre partie dont l'état est repris, par exemple lue dans une sauvegarde
     */
    public void restaurer(final Partie autre) {
        this.bornes = autre.bornes;
        this.cartesClan = autre.cartesClan;
        this.pioche = autre.pioche;
        this.piocheTactique = autre.piocheTactique;
        this.tactiquesJouees.clear();
        this.tactiquesJouees.putAll(autre.tactiquesJouees);
        this.defausse = autre.defausse;
        this.joueurs = autre.joueurs;
        this.joueurActuel = autre.joueurActuel;
        notifier(EvenementPartie.PARTIE_INITIALISEE);
    }
}

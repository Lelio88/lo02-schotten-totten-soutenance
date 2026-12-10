package schottentotten.modele.joueurs;

import java.util.ArrayList;
import java.util.List;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.exceptions.CoupInvalideException;
import schottentotten.modele.exceptions.PiocheException;
import schottentotten.modele.exceptions.RevendicationInvalideException;
import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;
import schottentotten.modele.plateau.Pioche;
import java.io.Serializable;
public abstract class Joueur implements Serializable {

    private String nom;
    private int score;
    private List<Carte> main;

    protected Joueur(String n) {
        this.nom = n;
        this.score = 0;
        this.main = new ArrayList<>();
    }

    public String getNom() {
        return this.nom;
    }

    public int getScore() {
        return this.score;
    }

    public void setScore(int s) {
        this.score = s;
    }

    public List<Carte> getMain() {
        return this.main;
    }

    public abstract void jouerTour(Partie p) throws SchottenTottenException;

    public void jouerCarte(Carte c, Borne b) throws CoupInvalideException {
        if (c == null || b == null) {
            throw new CoupInvalideException("La carte et la borne ne peuvent pas être nulles.");
        }
        if (!this.main.contains(c)) {
            throw new CoupInvalideException("La carte " + c.getNom() + " n'est pas dans la main de " + this.nom + ".");
        }
        if (!c.estJouableSurBorne(b, this) || !b.ajouterCarte(c, this)) {
            throw new CoupInvalideException("Impossible de poser " + c.getNom() + " sur la borne " + b.getNumero() + ".");
        }
        this.main.remove(c);
    }

    public void piocher(Pioche p) throws PiocheException {
        if (p == null) {
            throw new PiocheException("Impossible de piocher : la pioche est nulle.");
        }
        if (!p.estVide()) {
            this.main.add(p.tirerCarte());
        }
    }

    public void revendiquerBorne(Borne b) throws RevendicationInvalideException {
        if (b == null) {
            throw new RevendicationInvalideException("La borne à revendiquer ne peut pas être nulle.");
        }
        if (b.evaluerGagnant() != this) {
            throw new RevendicationInvalideException(this.nom + " ne remporte pas la borne " + b.getNumero() + ".");
        }
        b.revendiquer(this);
    }
}
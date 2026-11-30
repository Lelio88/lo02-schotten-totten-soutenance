package schottentotten.modele.joueurs;
import java.util.ArrayList;
import java.util.List;
//import schottentotten.modele.plateau.Borne;
//import schottentotten.modele.partie.Partie;
//import schottentotten.modele.plateau.Pioche;
import schottentotten.modele.cartes.* ;
public abstract class Joueur {
    private String nom;
    private int score;
    private List<Carte> main;

    protected Joueur(String n){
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

    public abstract void jouerTour(Partie p);

    public void jouerCarte(Carte c, Borne b){
        //A faire après borne
    }

    public void piocher(Pioche p){
        //A faire après Pioche
    }

    public void revendiquerBorne(Borne b){
        //A faire apres Borne
    }
}

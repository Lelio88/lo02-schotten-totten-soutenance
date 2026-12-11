package schottentotten.persistance;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import schottentotten.modele.partie.Partie;

/**
 * Sauvegarde et chargement d'une partie par sérialisation Java.
 *
 * <p>Classe utilitaire : elle n'a que des méthodes statiques et ne s'instancie pas.</p>
 */
public class GestionSauvegarde {

    /** Classe utilitaire : aucune instance. */
    private GestionSauvegarde() {
    }

    /**
     * Écrit la partie dans un fichier.
     *
     * @param partie  partie à sauvegarder
     * @param fichier chemin du fichier de sauvegarde
     * @throws IOException si le fichier ne peut pas être écrit
     */
    public static void sauvegarder(Partie partie, String fichier) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fichier))) {
            out.writeObject(partie);
        }
    }

    /**
     * Lit une partie sauvegardée et la restaure dans la partie en cours.
     *
     * @param fichier chemin du fichier de sauvegarde
     * @throws IOException            si le fichier est absent ou illisible
     * @throws ClassNotFoundException si le fichier ne contient pas une partie
     */
    public static void charger(String fichier) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(fichier))) {
            Partie partieChargee = (Partie) in.readObject();
            Partie.getInstance().restaurer(partieChargee);
        }
    }
}

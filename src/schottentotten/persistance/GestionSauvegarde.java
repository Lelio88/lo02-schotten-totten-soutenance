package schottentotten.persistance;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import schottentotten.modele.partie.Partie;

public class GestionSauvegarde {

    private GestionSauvegarde() {
    }


    public static void sauvegarder(Partie partie, String fichier) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fichier))) {
            out.writeObject(partie);
        }
    }

    public static void charger(String fichier) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(fichier))) {
            Partie partieChargee = (Partie) in.readObject();
            Partie.getInstance().restaurer(partieChargee);
        }
    }
}

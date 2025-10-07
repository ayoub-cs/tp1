package presentation;

import dao.IDao;
import metier.IMetier;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Method;

public class Presentation2 {
    public static void main(String[] args) throws Exception {
        // Charger config.txt depuis le dossier resources via le class loader
        InputStream input = Presentation2.class.getClassLoader().getResourceAsStream("config.txt");
        if (input == null) {
            throw new RuntimeException("Fichier config.txt introuvable dans resources !");
        }

        BufferedReader reader = new BufferedReader(new InputStreamReader(input));
        String daoClassName = reader.readLine();       // première ligne : DAO
        String metierClassName = reader.readLine();    // deuxième ligne : Métier
        reader.close();

        // Chargement dynamique des classes
        Class<?> cDao = Class.forName(daoClassName);
        IDao dao = (IDao) cDao.getDeclaredConstructor().newInstance();

        Class<?> cMetier = Class.forName(metierClassName);
        IMetier metier = (IMetier) cMetier.getDeclaredConstructor().newInstance();

        // Injection de la DAO dans le Métier via réflexion
        Method setDaoMethod = cMetier.getMethod("setDao", IDao.class);
        setDaoMethod.invoke(metier, dao);

        // Invocation d'une méthode sur l'instance de Métier et affichage du résultat
        System.out.println("Résultats = " + metier.calcul());
    }
}

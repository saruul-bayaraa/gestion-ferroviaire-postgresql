package com.uca;

import static spark.Spark.exception;
import static spark.Spark.get;
import static spark.Spark.halt;
import static spark.Spark.port;
import static spark.Spark.post;
import static spark.Spark.staticFiles;

import java.util.List;

import com.uca.dao.ArretDAO;
import com.uca.dao.ConnectionPool;
import com.uca.dao.DBInitializer;
import com.uca.dao.DepartDAO;
import com.uca.dao.LigneDAO;
import com.uca.dao.TrainDAO;
import com.uca.entity.Arret;
import com.uca.entity.Ligne;
import com.uca.entity.Train;
import com.uca.entity.Depart;
import com.uca.gui.ArretGUI;
import com.uca.gui.DepartGUI;
import com.uca.gui.IndexGUI;
import com.uca.gui.LigneGUI;
import com.uca.gui.TrainGUI;


public class StartServer {

    /**
     * Classe principale du serveur Spark
     * pour plus d'info : http://sparkjava.com/documentation
     */
    public static void main(String[] args) {

        //Configuration de Spark
        staticFiles.location("/static/");
        port(8081);

        // initialisation du pool de connections
        ConnectionPool.init();
        
        // Création de la base de données, si besoin
        DBInitializer.init();

        /**
         * Définition des routes
         */

        // index de l'application
        get("/", (req, res) -> {
                return IndexGUI.getIndex();
        });

        //page listant les lignes
        get("/ligne",(req, res) -> {
                return LigneGUI.list(LigneDAO.getInstance().getAll());
        });

        // page listant les trains
        get("/train", (req, res) -> {
                return TrainGUI.list(TrainDAO.getInstance().getAll());
        });

        // page listant les arrets
        get("/arret", (req, res) -> {
            int noLigne = Integer.parseInt(req.queryParams("noligne"));
            int rang = ArretDAO.getMaxRang(noLigne) + 1;
            List<Arret> arrets = ArretDAO.getInstance().getArretsByLigne(noLigne);
            return ArretGUI.list(arrets,rang, noLigne);
        });

        // page listant les départs d'un train de numéro n
        get("/arret", (req, res) -> {
            int notrain = Integer.parseInt(req.queryParams("notrain"));
            List<Depart> departs = DepartDAO.getInstance().getDepartsByTrain(notrain);
            return DepartGUI.list(departs, notrain);
        });


        
        // requête pour l'ajout d'une nouvelle ligne
        post("/ligne", (req, res) -> {
                Integer noligne = 0;
                String nom = "";

                try {
                    noligne = new Integer(req.queryParams("noligne"));
                    nom = req.queryParams("nom");
                } catch (Exception e) {
                    halt(400, "un paramètre est manquant ou n'est pas au bon format");
                }

                LigneDAO.getInstance().add(new Ligne(noligne, nom));

                return LigneGUI.list(LigneDAO.getInstance().getAll());
            });

        // requête pour l'ajout d'un nouveau train
        post("/train", (req, res) -> {
                Integer notrain = 0;
                String type = "";

                try {
                    notrain = new Integer(req.queryParams("notrain"));
                    type = req.queryParams("type");
                } catch (Exception e) {
                    // en cas d'erreur de lecture des paramètre de la requête HTTP,
                    // on retourne une erreur HTTP 400 
                    halt(400, "un paramètre est manquant ou n'est pas au bon format");
                }

                TrainDAO.getInstance().add(new Train(notrain, type));

                return TrainGUI.list(TrainDAO.getInstance().getAll());
            });

        // requête pour l'ajout d'un nouvel arret
        post("/arret", (req, res) -> {
                Integer noligne = 0;
                String ville = "";
                Integer rang = 0;
                float chrono = 0;

                try {
                    noligne = Integer.parseInt(req.queryParams("noligne"));
                    rang = Integer.parseInt(req.queryParams("rang"));
                    ville = req.queryParams("ville");
                    chrono = Float.parseFloat(req.queryParams("chrono"));
                } catch (Exception e) {
                    // en cas d'erreur de lecture des paramètre de la requête HTTP,
                    // on retourne une erreur HTTP 400 
                    halt(400, "un paramètre est manquant ou n'est pas au bon format");
                }

                ArretDAO.getInstance().add(new Arret(noligne, rang, ville, chrono));

                return ArretGUI.list(ArretDAO.getInstance().getArretsByLigne(noligne), ArretDAO.getMaxRang(noligne)+1, noligne);
            });

        // requête pour l'ajout d'un nouveau depart
        post("/depart", (req, res) -> {
                Integer noligne = 0;
                Integer notrain = 0;
                float heure = 0;

                try {
                    noligne = Integer.parseInt(req.queryParams("noligne"));
                    notrain = Integer.parseInt(req.queryParams("notrain"));
                    heure = Float.parseFloat(req.queryParams("heure"));
                } catch (Exception e) {
                    // en cas d'erreur de lecture des paramètre de la requête HTTP,
                    // on retourne une erreur HTTP 400 
                    halt(400, "un paramètre est manquant ou n'est pas au bon format");
                }

                DepartDAO.getInstance().add(new Depart(noligne, heure, notrain));

                return DepartGUI.list(DepartDAO.getInstance().getDepartsByTrain(notrain),  notrain);
            });

        get("/ligne/ajout", (req, res) -> {
             return LigneGUI.add();
            });
        // page du formulaire pour l'ajout d'un nouveau train
        get("/train/ajout", (req, res) -> {
                return TrainGUI.add();
            });
        // page du formulaire pour l'ajout d'un nouvel arret
        get("/arret/ajout", (req, res) -> {
                int noligne = Integer.parseInt(req.queryParams("noligne"));
                int rang = Integer.parseInt(req.queryParams("rang"));
                return ArretGUI.add(noligne, rang);
            });
        // page du formulaire pour l'ajout d'un nouveau depart
        get("/depart/ajout", (req, res) -> {
            int notrain = Integer.parseInt(req.queryParams("notrain"));
            float heure = Float.parseFloat(req.queryParams("heure"));
            return DepartGUI.add(heure, notrain);
        });




        post("/ligne/supprimer", (req, res) -> {
                int noligne = Integer.parseInt(req.queryParams("noligne"));
                LigneDAO.delete(noligne);
                res.redirect("/ligne");
                return "";
            });
        // requête pour la suppression d'un train 
        post("/train/supprimer", (req, res) -> {
                int notrain = Integer.parseInt(req.queryParams("notrain"));
                TrainDAO.delete(notrain);
                // une fois le train supprimé,
                // on redirige le client sur la page listant les trains avec une redirection temporaire
                res.redirect("/train");
                return "";
            });
        // requête pour la suppression d'un arret
        post("/arret/supprimer", (req, res) -> {
                int noligne = Integer.parseInt(req.queryParams("noligne"));
                int rang = Integer.parseInt(req.queryParams("rang"));
                ArretDAO.delete(noligne, rang);
                res.redirect("/arret?noligne=" + noligne);
                return "";
            });
        // requête pour la suppression d'un départ
        post("/depart/supprimer", (req, res) -> {
                int noligne = Integer.parseInt(req.queryParams("noligne"));
                int notrain = Integer.parseInt(req.queryParams("notrain"));
                float heure = Float.parseFloat(req.queryParams("heure"));
                DepartDAO.delete(noligne, heure, notrain);
                res.redirect("/depart?notrain=" + notrain);
                return "";
            });

        // gestion des exceptions InvalidInputException
        // Cette exception est levée quand un paramètre d'une requête est invalide
        exception(InvalidInputException.class, (exception, req, res) -> {
                // On retourne le code HTTP 400 signifiant une erreur dans la requête du client
                // plus d'info : https://fr.wikipedia.org/wiki/Liste_des_codes_HTTP
                res.status(400);

                // On précise ici le corps de la page retournée
                // avec le message stocké dans l'exception
                res.body("Invalid input: " + exception.getMessage());
            });
    }
}

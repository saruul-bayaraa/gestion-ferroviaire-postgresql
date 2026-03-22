package com.uca.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.uca.InvalidInputException;
import com.uca.entity.Arret;

/**
 * Classe permettant de gérer toutes les opérations liées aux arrêts de la base de données.
 * Les opérations incluent la récupération des arrêts d'une ligne, l'ajout et la suppression d'un arrêt.
 */
public class ArretDAO extends AbstractDAO<Arret> {
    
    private final static ArretDAO INSTANCE = new ArretDAO();

    protected ArretDAO() {
        super("ARRET");
    }

    public static ArretDAO getInstance() {
        return INSTANCE;
    }

    public Arret getFromResultSet( ResultSet rs ) throws SQLException {
        return new Arret(rs.getInt("noligne"), rs.getInt("rang"), rs.getString("ville"), rs.getFloat("chrono"));
    }

    // Récupérations de tous les arrêts d'une ligne
    public List<Arret> getArretsByLigne( int noligne ) throws SQLException, InvalidInputException {
        return super.getSelectStar(String.format("SELECT * FROM ARRET WHERE NoLigne = %d ORDER BY rang;", noligne));
    }

    // Récupérer le rang maximum pour l'ajout d'arret dans l'ordre
    public static int getMaxRang(int noligne) throws SQLException {
        Connection connection = ConnectionPool.getConnection();

        int max = -1;

        try {
            PreparedStatement preparedStatement = connection.prepareStatement("SELECT max(rang) as max FROM Arret WHERE NoLigne = ? ;");
            preparedStatement.setInt(1, noligne);
            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                max = resultSet.getInt("max");
            }
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }
        connection.commit();
        ConnectionPool.releaseConnection(connection);

        return max;
    }

    // Suppression d'un arrêt
    public static void delete(int noligne, int rang) throws SQLException {
        Connection connection = ConnectionPool.getConnection();
        /**
         * Nécessité d'une isolation assez stricte pour empêcher l'accès à la donnée qui se fait supprimée.
         */
        connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        connection.setAutoCommit(false);
        try {
            PreparedStatement preparedStatement = connection.prepareStatement("DELETE FROM arret WHERE NoLigne = ? AND rang = ?;");
            preparedStatement.setInt(1, noligne);
            preparedStatement.setInt(2, rang);
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            // dès qu'une exception SQL est levée, il faut annuler la transaction
            connection.rollback();
            // on propage l'exception
            throw e;
        }
        
        connection.commit();
        ConnectionPool.releaseConnection(connection);
    }

    /*
     * Insère un nouvel arret 
     */
    public void add(Arret arret) throws SQLException, InvalidInputException {
        Connection connection = ConnectionPool.getConnection();
        try {
            // Début de la transaction (niveau d'isolation SERIALIZABLE pour assurer la cohérence entre les données)
            connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            connection.setAutoCommit(false);
    
            // Détermination du rang maximal pour la ligne spécifiée
            int rangMax = getMaximumRangForLigne(connection, arret.getNoLigne());
    
            // Mise à jour des rangs existants si nécessaire
            updateRangs(connection, arret.getNoLigne(), arret.getRang(), rangMax);
    
            // Insertion du nouvel arrêt
            insertArret(connection, arret);
    
            // Validation de la transaction
            connection.commit();
            
        } catch (SQLException e) {
            // En cas d'erreur, annulation de la transaction
            connection.rollback();
    
            String sqlState = e.getSQLState();
    
            if (sqlState.equalsIgnoreCase("23505")) {
                String message = String.format("L'arrêt au rang %d de la ligne %d existe déjà.", arret.getRang(),arret.getNoLigne());
                throw new InvalidInputException(message);
            }
            throw e;
        } finally {
            // Libération des ressources et retour de la connexion au pool
            connection.setAutoCommit(true);
            ConnectionPool.releaseConnection(connection);
        }
    }
    
    private int getMaximumRangForLigne(Connection connection, int noLigne) throws SQLException {
        PreparedStatement prepareStatement = connection.prepareStatement("SELECT MAX(rang) AS maxRang FROM Arret WHERE NoLigne = ?;");
        prepareStatement.setInt(1, noLigne);
        ResultSet resultSet = prepareStatement.executeQuery();
        if (resultSet.next()) {
            return resultSet.getInt("maxRang");
        }
        return 0;
    }
    
    private void updateRangs(Connection connection, int noLigne, int newRang, int rangMax) throws SQLException {
        PreparedStatement prepareStatement = connection.prepareStatement("UPDATE Arret SET rang = rang + 1 WHERE NoLigne = ? AND rang >= ?;");
        prepareStatement.setInt(1, noLigne);
        prepareStatement.setInt(2, newRang);
        prepareStatement.executeUpdate();
    }
    
    private void insertArret(Connection connection, Arret arret) throws SQLException {
        PreparedStatement addStatement = connection.prepareStatement("INSERT INTO Arret(NoLigne, rang, ville, chrono) VALUES (?, ?, ?, ?);");
        addStatement.setInt(1, arret.getNoLigne());
        addStatement.setInt(2, arret.getRang());
        addStatement.setString(3, arret.getVille());
        addStatement.setFloat(4, arret.getChrono());
        addStatement.executeUpdate();
    }
    

    

}

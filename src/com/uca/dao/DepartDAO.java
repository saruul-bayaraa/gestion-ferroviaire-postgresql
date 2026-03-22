package com.uca.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.uca.InvalidInputException;
import com.uca.entity.Depart;

public class DepartDAO extends AbstractDAO<Depart> {

    private final static DepartDAO INSTANCE = new DepartDAO();
    
    protected DepartDAO() {
        super("ARRET");
    }

    public static DepartDAO getInstance() {
        return INSTANCE;
    }

    public Depart getFromResultSet( ResultSet rs ) throws SQLException {
        return new Depart(rs.getInt("noligne"), rs.getFloat("heure"), rs.getInt("notrain"));
    }

    // Récupération de tous les départs d'un train
    public List<Depart> getDepartsByTrain( int notrain ) throws SQLException, InvalidInputException {
        return super.getSelectStar(String.format("SELECT * FROM DEPART WHERE NoTrain = %d;", notrain));
    }

    // Suppression d'un arrêt
    public static void delete(int noligne, float heure, int notrain) throws SQLException {
        Connection connection = ConnectionPool.getConnection();

        try {
            PreparedStatement preparedStatement = connection.prepareStatement("DELETE FROM depart WHERE NoLigne = ? AND Heure = ? AND rang = ?;");
            preparedStatement.setInt(1, noligne);
            preparedStatement.setFloat(2, heure);
            preparedStatement.setInt(3, notrain);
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

    /**
     * Ajout d'un départ
     * @param depart Instance de Depart
     * @throws SQLException
     * @throws InvalidInputException
     */
    public void add(Depart depart) throws SQLException, InvalidInputException {
        Connection connection = ConnectionPool.getConnection();
        try {
            // Début de la transaction
            connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            connection.setAutoCommit(false);
        
            // Insertion du nouvel arrêt
            insertDepart(connection, depart);
    
            // Validation de la transaction
            connection.commit();

        } catch (SQLException e) {
            // En cas d'erreur, annulation de la transaction
            connection.rollback();
    
            String sqlState = e.getSQLState();
    
            if (sqlState.equalsIgnoreCase("23505")) {
                String message = String.format("Le depart à %f du train %d existe déjà.", depart.getHeure(), depart.getNotrain());
                throw new InvalidInputException(message);
            }
            throw e;

        } finally {
            // Libération des ressources et retour de la connexion au pool
            connection.setAutoCommit(true);
            ConnectionPool.releaseConnection(connection);
        }
    }
    
    private void insertDepart(Connection connection, Depart depart) throws SQLException {
        PreparedStatement addStatement = connection.prepareStatement("INSERT INTO Depart(NoLigne, Heure, NoTrain ) VALUES (?, ?, ?);");
        addStatement.setInt(1, depart.getNoligne());
        addStatement.setFloat(2, depart.getHeure());
        addStatement.setInt(3, depart.getNotrain());
        addStatement.executeUpdate();
    }
    


}

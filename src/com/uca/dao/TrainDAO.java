package com.uca.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.uca.InvalidInputException;
import com.uca.entity.Train;

/**
 * Classe permettant de modifier les trains stockés dans la table train
 * Elle est un singleton, c'est à dire une classe qui n'a qu'une seule instance
 * Plus d'info : https://fr.wikipedia.org/wiki/Singleton_(patron_de_conception)
 */
public class TrainDAO extends AbstractDAO<Train> {

    // l'unique instance de ce singleton 
    private final static TrainDAO INSTANCE = new TrainDAO();
    
    protected TrainDAO() {
        super("TRAIN");
    }

    // accès à l'instance de la classe
    public static TrainDAO getInstance() {
        return INSTANCE;
    }

    // implémentation de la méthode abstraite héritée
    // elle transforme un tuple du ResultSet en un objet Train
    public Train getFromResultSet(ResultSet rs) throws SQLException {
        return new Train(rs.getInt("notrain"), rs.getString("type"));
    }

    // insère un nouveau train
    public void add(Train train) throws SQLException, InvalidInputException {
        Connection connection = ConnectionPool.getConnection();
        connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        connection.setAutoCommit(false);
        try {

            PreparedStatement preparedStatement = connection.prepareStatement("INSERT INTO train(noTrain, type) VALUES (?, ?);");
            preparedStatement.setInt(1, train.getNoTrain());
            preparedStatement.setString(2, train.getType());
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            // dès qu'une exception SQL est levée, il faut annuler la transaction
            connection.rollback();

            // on récupère le code de l'état SQL
            // plus d'info : https://www.ibm.com/docs/en/i/7.4?topic=codes-listing-sqlstate-values
            String sqlState = ((SQLException)e).getSQLState();

            // dans le cas où c'est une erreur due à une violation de la clé primaire
            if (sqlState.equalsIgnoreCase("23505")) {
                String message = String.format("le train de numéro %s existe déjà", train.getNoTrain());
                throw new InvalidInputException(message);
            }

            throw e;
        }
        connection.commit();
        ConnectionPool.releaseConnection(connection);
    }

    public static void delete(int notrain) throws SQLException {
        Connection connection = ConnectionPool.getConnection();

        try {
            // Suppression des départs associés au train
            PreparedStatement preparedStatement = connection.prepareStatement("DELETE FROM DEPART WHERE NoTrain = ?;");
            preparedStatement.setInt(1,notrain);
            preparedStatement.executeUpdate();

            preparedStatement = connection.prepareStatement("DELETE FROM train WHERE noTrain =?;");
            preparedStatement.setInt(1, notrain);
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

}

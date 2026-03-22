package com.uca.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.uca.InvalidInputException;
import com.uca.entity.Ligne;

public class LigneDAO extends AbstractDAO<Ligne> {
    
    private final static LigneDAO INSTANCE = new LigneDAO();

    protected LigneDAO() {
        super("LIGNE");
    }

    public static LigneDAO getInstance() {
        return INSTANCE;
    }

    public Ligne getFromResultSet( ResultSet rs ) throws SQLException {
        return new Ligne(rs.getInt("noLigne"), rs.getString("nom"));
    }

    public void add(Ligne ligne) throws SQLException, InvalidInputException {
        Connection connection = ConnectionPool.getConnection();
        connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        connection.setAutoCommit(false);
        try {
            PreparedStatement preparedStatement = connection.prepareStatement("INSERT INTO ligne(noLigne, nom) VALUES (?, ?);");
            preparedStatement.setInt(1, ligne.getNoLigne());
            preparedStatement.setString(2, ligne.getNom());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            connection.rollback();
            String sqlState = ((SQLException)e).getSQLState();

            if (sqlState.equalsIgnoreCase("23505")) {
                String message = String.format("La ligne numéro %s existe déjà", ligne.getNoLigne());
                throw new InvalidInputException(message);
            }

            throw e;
        }
        connection.commit();
        ConnectionPool.releaseConnection(connection);
    }

    public static void delete(int noligne) throws SQLException {
        Connection connection = ConnectionPool.getConnection();
        connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        connection.setAutoCommit(false);
        try {
            // Suppressions des arrêts de la ligne
            PreparedStatement preparedStatement = connection.prepareStatement("DELETE FROM ARRET WHERE noLigne = ?;");
            preparedStatement.setInt(1, noligne);
            preparedStatement.executeUpdate();

            // Suppressions des départs de la lgine
            preparedStatement = connection.prepareStatement("DELETE FROM DEPART WHERE noLigne = ?;");
            preparedStatement.setInt(1, noligne);
            preparedStatement.executeUpdate();

            preparedStatement = connection.prepareStatement("DELETE FROM Ligne WHERE noLigne =?;");
            preparedStatement.setInt(1, noligne);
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

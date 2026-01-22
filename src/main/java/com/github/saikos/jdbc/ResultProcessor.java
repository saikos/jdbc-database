package com.github.saikos.jdbc;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * @author: Kostas Saidis (saiko@niovity.com)
 * Date: 4/2/2012
 */
public interface ResultProcessor<V> {
    public V process(ResultSet resultSet) throws DatabaseException;

    ResultProcessor<Boolean> resultExists = resultSet -> {
        try {
            return resultSet.next();
        }
        catch (SQLException e) {
            throw new DatabaseException(e.getMessage(), e);
        }
    };

    ResultProcessor<Long> fetchSingleLong = resultSet -> {
        try {
            if (resultSet.next()) {
                return resultSet.getLong(1);
            }
            throw new IllegalStateException("No value present");
        } catch (SQLException e) {
            throw new DatabaseException(e.getMessage(), e);
        }
    };

    ResultProcessor<String> fetchSingleString = resultSet -> {
        try {
            if (resultSet.next()) {
                return resultSet.getString(1);
            }
            throw new IllegalStateException("No value present");
        } catch (SQLException e) {
            throw new DatabaseException(e.getMessage(), e);
        }
    };
}

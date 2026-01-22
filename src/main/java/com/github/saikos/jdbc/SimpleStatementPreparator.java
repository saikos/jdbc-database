package com.github.saikos.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * @author: Kostas Saidis (saiko@niovity.com)
 * Date: 3/12/2013
 */
public class SimpleStatementPreparator implements StatementPreparator {

    protected final String query;
    protected final boolean generateKeys;
    protected final Object[] args;

    private SimpleStatementPreparator(String query, boolean generateKeys, Object... args) {
        this.query = query;
        this.generateKeys = generateKeys;
        this.args = args;
    }

    @Override
    public PreparedStatement prepare(Connection con) throws DatabaseException {
        try {
            PreparedStatement ps = con.prepareStatement(query, (generateKeys? Statement.RETURN_GENERATED_KEYS : Statement.NO_GENERATED_KEYS));
            for (int i = 0, l = args.length; i <l ; i++) {
                ps.setObject(i+1, args[i]);
            }
            return ps;
        } catch (SQLException e) {
            throw new DatabaseException(e.getMessage(), e);
        }
    }

    public static StatementPreparator newInstance(String query, Object... params) throws IllegalArgumentException {
        return new SimpleStatementPreparator(query, false, params);
    }

    public static StatementPreparator newInstanceWithGeneratedKeys(String query, Object... params) throws IllegalArgumentException{
        if (params == null)
            throw new IllegalArgumentException("Params array is null");

        return new SimpleStatementPreparator(query, true, params);
    }
}

package com.github.saikos.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BatchStatementPreparator implements StatementPreparator {

    private final String query;
    private final List<Object[]> args = new ArrayList<>();

    public BatchStatementPreparator(String query) {
        this.query = query;
    }

    void withArgs(Object... args) {
        if (args == null) {
            throw new DatabaseException("args cannot be null");
        }
        this.args.add(args);
    }

    @Override
    public PreparedStatement prepare(Connection con) throws DatabaseException {
        try {
            PreparedStatement ps = con.prepareStatement(query);
            for (Object[] argArray : args) {
                for (int i = 0, l = argArray.length; i <l ; i++) {
                    ps.setObject(i+1, argArray[i]);
                }
                ps.addBatch();
            }
            return ps;
        } catch (SQLException e) {
            throw new DatabaseException(e.getMessage(), e);
        }
    }
}

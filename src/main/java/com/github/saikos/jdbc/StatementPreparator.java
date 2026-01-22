package com.github.saikos.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;

/**
 * @author: Kostas Saidis (saiko@niovity.com)
 * Date: 15/7/2013
 */
public interface StatementPreparator {
    public PreparedStatement prepare(Connection con) throws DatabaseException;
}

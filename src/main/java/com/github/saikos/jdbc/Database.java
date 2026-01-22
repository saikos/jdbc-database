package com.github.saikos.jdbc;

import java.util.List;

/**
 * @author: Kostas Saidis (saiko@niovity.com)
 * Date: 27/3/2012
 */
public interface Database extends HasDataSource {
    
    QueryManager getQueryManager();

    String getSchema();

    Object executeSingleInsertAndGetGeneratedKey(String query) throws DatabaseException;

    int executeSingleUpdate(String query) throws DatabaseException;

    <V> V execute(String query, ResultProcessor<V> rp) throws DatabaseException;

    <V> V executePrepared(StatementPreparator preparator, ResultProcessor<V> rp) throws DatabaseException;

    int executeSinglePreparedUpdate(StatementPreparator preparator) throws DatabaseException;
    
    Object executeSinglePreparedInsertAndGetGeneratedKey(StatementPreparator preparator) throws DatabaseException;

    void executeMultiplePreparedUpdatesAsBatch(StatementPreparator preparator) throws DatabaseException;

    boolean exists(String query) throws DatabaseException;

    boolean exists(StatementPreparator preparator) throws DatabaseException;

    Integer fetchInteger(String query) throws DatabaseException;

    String fetchString(String query) throws DatabaseException;

    Long fetchLong(String query) throws DatabaseException;

    QueryManager.Batch newBatch() throws DatabaseException;
}

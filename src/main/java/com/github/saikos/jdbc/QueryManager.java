package com.github.saikos.jdbc;

import javax.sql.DataSource;
import java.util.Collection;

/**
 * @author: Kostas Saidis (saiko@niovity.com)
 * Date: 4/2/2012
 */
public interface QueryManager {

    Object executeSingleInsertAndGetGeneratedKey(String query, String schema, DataSource dataSource) throws DatabaseException;

    int executeSingleUpdate(String query, String schema, DataSource dataSource) throws DatabaseException;

    <V> V executeQuery(String query, String schema, DataSource dataSource, ResultProcessor<V> rp) throws DatabaseException;

    <V> V executePrepared(String schema, DataSource dataSource, StatementPreparator preparator, ResultProcessor<V> rp) throws DatabaseException;

    Object executeSinglePreparedInsertAndGetGeneratedKey(String schema, DataSource dataSource, StatementPreparator preparator) throws DatabaseException;
    
    int executeSinglePreparedUpdate(String schema, DataSource dataSource, StatementPreparator preparator) throws DatabaseException;

    void executeMultiplePreparedUpdatesAsBatch(String schema, DataSource dataSource, StatementPreparator preparator) throws DatabaseException;

    void executeBatch(Collection<BatchStatementPreparator> queries, String schema, DataSource dataSource) throws DatabaseException;

    void executeBatchIfNonEmpty(Collection<BatchStatementPreparator> queries, String schema, DataSource dataSource) throws DatabaseException;

    Batch newBatch(String schema, DataSource dataSource) throws DatabaseException;
    
    interface Batch {
        void add(String query, Object... args);
        void execute() throws DatabaseException;
        void executeIfNonEmpty() throws DatabaseException;
    }
}

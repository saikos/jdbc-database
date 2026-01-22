package com.github.saikos.jdbc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.util.List;

public final class DefaultDatabase implements Database {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private final DataSource dataSource;
    private final String schema;
    private final QueryManager queryManager;

    public DefaultDatabase(String schema, DataSource dataSource, QueryManager queryManager) {
        this.schema = schema;
        this.dataSource = dataSource;
        this.queryManager = queryManager;
    }

    public DefaultDatabase(String schema, DataSource dataSource) {
        this(schema, dataSource, new DefaultQueryManager());
    }

    public DataSource getDataSource() {
        return dataSource;
    }

    public QueryManager getQueryManager() {
        return queryManager;
    }

    public String getSchema() {
        return schema;
    }

    public Object executeSingleInsertAndGetGeneratedKey(String query) throws DatabaseException {
        logger.info("Executing insert: " + query);
        return queryManager.executeSingleInsertAndGetGeneratedKey(query, schema, dataSource);
    }

    public int executeSingleUpdate(String query) throws DatabaseException {
        logger.info("Executing update: " + query);
        return queryManager.executeSingleUpdate(query, schema, dataSource);
    }

    public <V> V execute(String query, ResultProcessor<V> rp) throws DatabaseException {
        logger.info("Executing query: " + query);
        return queryManager.executeQuery(query, schema, dataSource, rp);
    }

    public <V> V executePrepared(StatementPreparator preparator, ResultProcessor<V> rp) throws DatabaseException {
        logger.info("Executing prepared query: " + preparator);
        return queryManager.executePrepared(schema, dataSource, preparator, rp);
    }

    public int executeSinglePreparedUpdate(StatementPreparator preparator) throws DatabaseException {
        logger.info("Executing prepared update: " + preparator);
        return queryManager.executeSinglePreparedUpdate(schema, dataSource, preparator);
    }

    @Override
    public Object executeSinglePreparedInsertAndGetGeneratedKey(StatementPreparator preparator) throws DatabaseException {
    	return queryManager.executeSinglePreparedInsertAndGetGeneratedKey(schema, dataSource, preparator);
    }
    
    @Override
    public void executeMultiplePreparedUpdatesAsBatch(StatementPreparator preparator) throws DatabaseException {
        logger.info("Executing batch prepared update: " + preparator);
        queryManager.executeMultiplePreparedUpdatesAsBatch(schema, dataSource, preparator);
    }

    public QueryManager.Batch newBatch() throws DatabaseException {
        return queryManager.newBatch(schema, dataSource);
    }

    public boolean exists(String query) throws DatabaseException {
        return queryManager.executeQuery(query, schema, dataSource, ResultProcessor.resultExists);
    }

    @Override
    public boolean exists(StatementPreparator preparator) throws DatabaseException {
        return queryManager.executePrepared(schema, dataSource, preparator, ResultProcessor.resultExists);
    }

    public Integer fetchInteger(String query) throws DatabaseException {
        return queryManager.executeQuery(query, schema, dataSource, ResultProcessor.fetchSingleLong).intValue();
    }

    public Long fetchLong(String query) throws DatabaseException {
        return queryManager.executeQuery(query, schema, dataSource, ResultProcessor.fetchSingleLong);
    }

    public String fetchString(String query) throws DatabaseException {
        return queryManager.executeQuery(query, schema, dataSource, ResultProcessor.fetchSingleString);
    }

}

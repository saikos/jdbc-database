package com.github.saikos.jdbc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * @author: Kostas Saidis (saiko@niovity.com)
 * Date: 4/2/2012
 */
public class DefaultQueryManager implements QueryManager {

    private static final Logger logger = LoggerFactory.getLogger(DefaultQueryManager.class);
    private static final int NUMBER_OF_RETRY_ATTEMPTS = 3;
    private static final long RETRY_AFTER_MILLIS = 250;

    protected <T> T retry(String op, Supplier<T> supplier) throws DatabaseException {
        Exception lastException = null;
        for (int attempt = 1; attempt <= NUMBER_OF_RETRY_ATTEMPTS; attempt++) {
            try {
                return supplier.get();
            }
            catch(Exception e) {
                lastException = e;
                logger.debug("Error in executing the operation: " + op);
                try {
                    Thread.sleep((attempt + 1) * RETRY_AFTER_MILLIS);
                }
                catch(InterruptedException ie) {
                    logger.warn("Waking up");
                }
                logger.warn("Retrying (attempt " + attempt + " of " + NUMBER_OF_RETRY_ATTEMPTS + ")");
            }
        }
        if (lastException instanceof DatabaseException) {
            throw (DatabaseException) lastException;
        }
        else {
            throw new DatabaseException(lastException.getMessage(), lastException);
        }
    }

    public int executeSingleUpdate(String query, String schema, DataSource dataSource) throws DatabaseException {
        return retry(
        "executeSingleUpdate",
            () -> doExecuteSingleUpdate(query, schema, dataSource)
        );
    }
    
    protected int doExecuteSingleUpdate(String query, String schema, DataSource dataSource) throws DatabaseException {
        Connection con = null;
        Statement stmt = null;
        ResultSet rs = null;
        try {
            con = dataSource.getConnection();
            con.setCatalog(schema);
            stmt = con.createStatement();
            logger.debug("Executing single update: " + query);
            return stmt.executeUpdate(query);

        } catch (Exception e) {
            throw new DatabaseException(e.getMessage(), e);
        } finally {
            close(rs, stmt, con);
        }
    }

    public Object executeSingleInsertAndGetGeneratedKey(String query, String schema, DataSource dataSource) throws DatabaseException {
        return retry(
        "executeSingleInsertAndGetGeneratedKey",
            () -> doExecuteSingleInsertAndGetGeneratedKey(query, schema, dataSource)
        );
    }

    protected Object doExecuteSingleInsertAndGetGeneratedKey(String query, String schema, DataSource dataSource) throws DatabaseException {
        Connection con = null;
        Statement stmt = null;
        ResultSet rs = null;
        try {
            con = dataSource.getConnection();
            con.setCatalog(schema);
            stmt = con.createStatement();
            logger.debug("Executing single update: " + query);
            stmt.executeUpdate(query, Statement.RETURN_GENERATED_KEYS);
            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getObject(1);
            }
            else {
                return null;
            }

        } catch (Exception e) {
            throw new DatabaseException(e.getMessage(), e);
        } finally {
            close(rs, stmt, con);
        }
    }

    public <V> V executeQuery(String query, String schema, DataSource dataSource, ResultProcessor<V> rp) throws DatabaseException {
        return retry(
        "executeQuery",
            () -> doExecuteQuery(query, schema, dataSource, rp)
        );
    }

    protected <V> V doExecuteQuery(String query, String schema, DataSource dataSource, ResultProcessor<V> rp) throws DatabaseException {
        Connection con = null;
        Statement stmt = null;
        ResultSet rs = null;
        try {
            con = dataSource.getConnection();
            con.setCatalog(schema);
            stmt = con.createStatement();
            logger.debug("Executing query: " + query);
            rs = stmt.executeQuery(query);
            return rp.process(rs);
        } catch (Exception e) {
            throw new DatabaseException(e.getMessage(), e);
        } finally {
            close(rs, stmt, con);
        }
    }

    public <V> V executePrepared(String schema, DataSource dataSource, StatementPreparator preparator, ResultProcessor<V> rp) throws DatabaseException {
        return retry(
            "executePrepared",
            () -> doExecutePrepared(schema, dataSource, preparator, rp)
        );
    }

    protected <V> V doExecutePrepared(String schema, DataSource dataSource, StatementPreparator preparator, ResultProcessor<V> rp) throws DatabaseException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = dataSource.getConnection();
            conn.setCatalog(schema);

            ps = preparator.prepare(conn);

            logger.debug("Executing prepared: " + ps);
            rs = ps.executeQuery();
            return rp.process(rs);

        } catch (Exception e) {
            throw new DatabaseException(e.getMessage(), e);
        } finally {
            close(rs, ps, conn);
        }
    }

    public Object executeSinglePreparedInsertAndGetGeneratedKey(String schema, DataSource dataSource, StatementPreparator preparator) throws DatabaseException {
        return retry(
            "executeSinglePreparedInsertAndGetGeneratedKey",
            () -> doExecuteSinglePreparedInsertAndGetGeneratedKey(schema, dataSource, preparator)
        );
    }

    protected Object doExecuteSinglePreparedInsertAndGetGeneratedKey(String schema, DataSource dataSource, StatementPreparator preparator) throws DatabaseException {
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            con = dataSource.getConnection();
            con.setCatalog(schema);
            ps = preparator.prepare(con);
            logger.debug("Executing prepared insert: " + ps);
            ps.executeUpdate();
            
            rs = ps.getGeneratedKeys();
            
            if (rs.next()) {
                return rs.getObject(1);
            }
            else {
                return null;
            }

        } catch (Exception e) {
            throw new DatabaseException(e.getMessage(), e);
        } finally {
            close(rs, ps, con);
        }
    }

    public int executeSinglePreparedUpdate(String schema, DataSource dataSource, StatementPreparator preparator) throws DatabaseException {
        return retry(
            "executeSinglePreparedUpdate",
            () -> doExecuteSinglePreparedUpdate(schema, dataSource, preparator)
        );
    }

    protected int doExecuteSinglePreparedUpdate(String schema, DataSource dataSource, StatementPreparator preparator) throws DatabaseException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = dataSource.getConnection();
            conn.setCatalog(schema);

            ps = preparator.prepare(conn);

            logger.debug("Executing prepared update: " + ps);
            return ps.executeUpdate();

        } catch (Exception e) {
            throw new DatabaseException(e.getMessage(), e);
        } finally {
            close(rs, ps, conn);
        }
    }

    public void executeMultiplePreparedUpdatesAsBatch(String schema, DataSource dataSource, StatementPreparator preparator) throws DatabaseException {
        retry(
            "executeMultiplePreparedUpdatesAsBatch",
            () -> {
                doExecuteMultiplePreparedUpdatesAsBatch(schema, dataSource, preparator);
                return null;
            }
        );
    }

    protected void doExecuteMultiplePreparedUpdatesAsBatch(String schema, DataSource dataSource, StatementPreparator preparator) throws DatabaseException {
        Connection con = null;
        PreparedStatement ps = null;
        boolean errorInCommit = false;

        try {
            con = dataSource.getConnection();
            con.setAutoCommit(false);
            con.setCatalog(schema);

            ps = preparator.prepare(con);

            logger.debug("Executing batch: " + ps);
            ps.executeBatch();

            logger.debug("Committing...");
            errorInCommit = true;
            con.commit();
            logger.debug("Committed");

        }
        catch (Exception e) {
            handleException(con, e, errorInCommit);
        }
        finally {
            close(null, ps, con);
        }
    }

    public void executeBatch(Collection<BatchStatementPreparator> queries, String schema, DataSource dataSource) throws DatabaseException {
        if(queries == null || queries.isEmpty())
            throw new DatabaseException("The list of queries is empty");

        executeBatchInRetry(queries, schema, dataSource);
    }

    @Override
    public void executeBatchIfNonEmpty(Collection<BatchStatementPreparator> queries, String schema, DataSource dataSource) throws DatabaseException {
        if(queries == null || queries.isEmpty())
            return;

        executeBatchInRetry(queries, schema, dataSource);
    }

    protected void executeBatchInRetry(Collection<BatchStatementPreparator> queries, String schema, DataSource dataSource) throws DatabaseException {
        retry(
            "executeBatch",
            () -> {
                doExecuteBatch(queries, schema, dataSource);
                return null;
            }
        );

    }

    protected void doExecuteBatch(Collection<BatchStatementPreparator> queries, String schema, DataSource dataSource) throws DatabaseException {

        boolean errorInCommit = false;
        Connection con = null;
        try {
            con = dataSource.getConnection();
            con.setAutoCommit(false);
            con.setCatalog(schema);

            for (BatchStatementPreparator q : queries) {
                PreparedStatement ps = q.prepare(con);
                logger.debug("Executing batch...");
                ps.executeBatch();
            }

            logger.debug("Committing...");
            errorInCommit = true;
            con.commit();
            logger.debug("Committed");
        }
        catch (Exception e) {
            handleException(con, e, errorInCommit);
        }
        finally {
            close(null, null, con);
        }
    }

    protected void handleException(Connection con, Exception e, boolean errorInCommit) {
        logger.error(e.getMessage(), e);
        if (errorInCommit) {
            try {
                logger.debug("Rolling back...");
                con.rollback();
                logger.debug("Rolled Back");
            } catch (Exception ex) {
                logger.warn("Transaction neither committed nor rolled back: " + ex.getMessage(), ex);
            }
        }
        throw new DatabaseException(e.getMessage(), e);
    }

    public Batch newBatch(String schema, DataSource dataSource) throws DatabaseException {
        return new DefaultBatch(schema, dataSource);
    }

    protected static void close(ResultSet rs, Statement stmt, Connection con) {
        if (rs != null) {
            try {
                rs.close();
            }
            catch(Exception e) {
                logger.warn("Failed to close the result set");
            }
            finally {
                rs = null;
            }
        }
        if (stmt != null) {
            try {
                stmt.close();
            } catch (Exception e) {
                logger.warn("Failed to close the statement");
            } finally {
                stmt = null;
            }
        }
        if (con != null) {
            try {
                con.close();
            } catch (Exception e) {
                logger.warn("Failed to close the connection");
            }
            finally {
                con = null;
            }
        }
    }

    class DefaultBatch implements Batch {

        private final String schema;
        private final DataSource dataSource;
        private final Map<String, BatchStatementPreparator> preparators = new LinkedHashMap<>();

        DefaultBatch(String schema, DataSource dataSource) throws DatabaseException {
            this.schema = schema;
            this.dataSource = dataSource;
        }

        public void add(String query, Object... args) {
            BatchStatementPreparator preparator = preparators.computeIfAbsent(query, BatchStatementPreparator::new);
            if (args != null && args.length > 0) {
                preparator.withArgs(args);
            }
        }

        @Override
        public void execute() throws DatabaseException {
            DefaultQueryManager.this.executeBatch(preparators.values(), schema, dataSource);
        }

        @Override
        public void executeIfNonEmpty() throws DatabaseException {
            DefaultQueryManager.this.executeBatchIfNonEmpty(preparators.values(), schema, dataSource);
        }
    }

    private static boolean isEmpty(String s) {
        return (s == null || s.trim().isEmpty());
    }
}

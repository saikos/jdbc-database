package com.github.saikos.jdbc;

import javax.sql.DataSource;

/**
 * @author: Kostas Saidis (saiko@niovity.com)
 * Date: 11/2/2012
 */
public interface HasDataSource {
    public DataSource getDataSource();
}

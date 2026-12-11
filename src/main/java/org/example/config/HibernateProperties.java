package org.example.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class HibernateProperties {

    private final String connectionDriverClass;
    private final String connectionUrl;
    private final String connectionUsername;
    private final String connectionPassword;
    private final String showSql;
    private final String hbm2ddlAuto;
    private final String dialect;
    private final String formatSql;
    private final String currentSessionContextClass;

    public HibernateProperties(
            @Value("${db.connection.driver-class}") String connectionDriverClass,
            @Value("${db.connection.url}") String connectionUrl,
            @Value("${db.connection.username}") String connectionUsername,
            @Value("${db.connection.password}") String connectionPassword,
            @Value("${db.show-sql}") String showSql,
            @Value("${db.hbm2ddl.auto}") String hbm2ddlAuto,
            @Value("${db.dialect}") String dialect,
            @Value("${db.format-sql}") String formatSql,
            @Value("${db.current-session-context-class}") String currentSessionContextClass
    ) {
        this.connectionDriverClass = connectionDriverClass;
        this.connectionUrl = connectionUrl;
        this.connectionUsername = connectionUsername;
        this.connectionPassword = connectionPassword;
        this.showSql = showSql;
        this.hbm2ddlAuto = hbm2ddlAuto;
        this.dialect = dialect;
        this.formatSql = formatSql;
        this.currentSessionContextClass = currentSessionContextClass;
    }

    public String getConnectionDriverClass() {
        return connectionDriverClass;
    }

    public String getConnectionUrl() {
        return connectionUrl;
    }

    public String getConnectionUsername() {
        return connectionUsername;
    }

    public String getConnectionPassword() {
        return connectionPassword;
    }

    public String getShowSql() {
        return showSql;
    }

    public String getHbm2ddlAuto() {
        return hbm2ddlAuto;
    }

    public String getDialect() {
        return dialect;
    }

    public String getFormatSql() {
        return formatSql;
    }

    public String getCurrentSessionContextClass() {
        return currentSessionContextClass;
    }
}

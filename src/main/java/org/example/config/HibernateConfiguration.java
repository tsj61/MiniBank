package org.example.config;

import org.example.account.Account;
import org.example.user.User;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HibernateConfiguration {

    private final HibernateProperties hibernateProperties;

    @Autowired
    public HibernateConfiguration(HibernateProperties hibernateProperties) {
        this.hibernateProperties = hibernateProperties;
    }

    @Bean
    public SessionFactory sessionFactory() {
        org.hibernate.cfg.Configuration configuration = new org.hibernate.cfg.Configuration();

        configuration
                .addAnnotatedClass(Account.class)
                .addAnnotatedClass(User.class)
                .setProperty("hibernate.connection.driver_class", hibernateProperties.getConnectionDriverClass())
                .setProperty("hibernate.connection.url", hibernateProperties.getConnectionUrl())
                .setProperty("hibernate.connection.username", hibernateProperties.getConnectionUsername())
                .setProperty("hibernate.connection.password", hibernateProperties.getConnectionPassword())
                .setProperty("hibernate.show_sql", hibernateProperties.getShowSql())
                .setProperty("hibernate.hbm2ddl.auto", hibernateProperties.getHbm2ddlAuto())
                .setProperty("hibernate.format_sql", hibernateProperties.getFormatSql())
                .setProperty("hibernate.current_session_context_class", hibernateProperties.getCurrentSessionContextClass())
                .setProperty("hibernate.dialect", hibernateProperties.getDialect());

        return configuration.buildSessionFactory();
    }
}

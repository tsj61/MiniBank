package org.example.user;

import org.example.account.AccountService;
import org.example.helpers.TransactionHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static org.example.helpers.ValidatorHelper.validateLoginNotNullAndBlank;

@Service
public class UserService {

    private final TransactionHelper transactionHelper;
    private final AccountService accountService;

    @Autowired
    public UserService(
            TransactionHelper transactionHelper,
            AccountService accountService
    ) {
        this.transactionHelper = transactionHelper;
        this.accountService = accountService;
    }

    public User createUser(String login) {
        login = validateLogin(login);

        return createUserWithDefaultAccount(login);
    }

    public List<User> findAllUsers() {
        return transactionHelper.executeInTransaction(session -> {
            return session.createQuery("""
                                               select distinct u from User u
                                               left join fetch u.accounts a
                                               """,
                                       User.class)
                    .getResultList();
        });
    }

    private User createUserWithDefaultAccount(String login) {
        return transactionHelper.executeInTransaction(session -> {
            User user = new User(login);
            session.persist(user);

            accountService.createAccountInTransaction(user.getId());

            return user;
        });
    }

    private String validateLogin(String login) {
        validateLoginNotNullAndBlank(login);

        login = login.trim();

        if (existsUserByLogin(login)) {
            throw new IllegalArgumentException(
                    "User already exists with this login %s".formatted(login));
        }

        return login;
    }

    private boolean existsUserByLogin(String login) {
        return transactionHelper.executeInTransaction(session -> {
            return session.createQuery(
                            "select u from User u where u.login = :userLogin",
                            User.class
                    )
                    .setParameter("userLogin", login)
                    .getSingleResultOrNull() != null;
        });
    }

}

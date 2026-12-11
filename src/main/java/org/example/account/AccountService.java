package org.example.account;

import org.example.helpers.TransactionHelper;
import org.example.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import static org.example.helpers.ValidatorHelper.*;

@Service
public class AccountService {

    private final TransactionHelper transactionHelper;

    private static final String USER_ID = "User id";
    private static final String ACCOUNT_ID = "Account id";
    private static final String AMOUNT = "Amount";

    private final AccountProperties accountProperties;

    @Autowired
    public AccountService(
            TransactionHelper transactionHelper,
            AccountProperties accountProperties
    ) {
        this.transactionHelper = transactionHelper;
        this.accountProperties = accountProperties;
    }

    public Account buildAccount(User user) {
        return new Account(user, accountProperties.getDefaultAmount());
    }

    public Account createAccountInTransaction(Long userId) {
        validatePositiveParam(userId, USER_ID);

        return transactionHelper.executeInTransaction(session -> {
            User user = session.find(User.class, userId);

            validateUserNotNull(user, userId);

            Account account = buildAccount(user);

            session.persist(account);

            return account;
        });
    }

    public Account getAccountById(Long accountId) {
        validatePositiveParam(accountId, ACCOUNT_ID);

        return transactionHelper.executeInTransaction(session -> {
            return session.find(Account.class, accountId);
        });
    }

    public void withdraw(Long accountId, Integer amount) {
        validatePositiveParam(accountId, ACCOUNT_ID);
        validatePositiveParam(amount, AMOUNT);

        transactionHelper.executeInTransaction(session -> {
            Account acc = session.find(Account.class, accountId);

            validateAccountNotNull(acc, accountId);
            validateSufficientFunds(amount, acc.getMoneyAmount(), accountId);

            acc.setMoneyAmount(acc.getMoneyAmount() - amount);
            return acc.getMoneyAmount();
        });
    }

    public void deposit(Long accountId, Integer amount) {
        validatePositiveParam(accountId, ACCOUNT_ID);
        validatePositiveParam(amount, AMOUNT);

        transactionHelper.executeInTransaction(session -> {
            Account account = session.find(Account.class, accountId);
            validateAccountNotNull(account, accountId);
            account.setMoneyAmount(account.getMoneyAmount() + amount);
        });
    }

    public Account closeAccount(Long accountId) {
        validatePositiveParam(accountId, ACCOUNT_ID);

        return transactionHelper.executeInTransaction(session -> {
            Account accountToClose = session.find(Account.class, accountId);

            validateAccountNotNull(accountToClose, accountId);

            List<Account> userAccounts = session.createQuery(
                            "from Account a where a.user.id = :userId",
                            Account.class
                    ).setParameter("userId", accountToClose.getUser().getId())
                    .getResultList();

            if (userAccounts.size() == 1) {
                throw new IllegalStateException("Can't close the only one account");
            }

            Account accountToTransfer = userAccounts.stream()
                    .filter(a -> !Objects.equals(a.getId(), accountId))
                    .min(Comparator.comparingLong(Account::getId))
                    .orElseThrow();

            accountToTransfer.setMoneyAmount(
                    accountToTransfer.getMoneyAmount()
                            + accountToClose.getMoneyAmount()
            );

            session.remove(accountToClose);

            return accountToTransfer;
        });
    }

    public int transfer(Long fromAccountId, Long toAccountId, Integer amount) {
        validatePositiveParam(fromAccountId, ACCOUNT_ID);
        validatePositiveParam(toAccountId, ACCOUNT_ID);
        validatePositiveParam(amount, AMOUNT);

        if (Objects.equals(fromAccountId, toAccountId)) {
            throw new IllegalArgumentException("source and target account id must be different");
        }

        return transactionHelper.executeInTransaction(session -> {
            Account accountFrom = session.find(Account.class, fromAccountId);
            Account accountTo = session.find(Account.class, toAccountId);

            validateAccountNotNull(accountFrom, fromAccountId);
            validateAccountNotNull(accountTo, toAccountId);

            validateSufficientFunds(amount, accountFrom.getMoneyAmount(), fromAccountId);

            int amountToTransfer = Objects.equals(accountTo.getUser().getId(), accountFrom.getUser().getId())
                    ? amount
                    : (int) Math.round(amount * (1 - accountProperties.getTransferCommission()));

            accountFrom.setMoneyAmount(accountFrom.getMoneyAmount() - amount);
            accountTo.setMoneyAmount(accountTo.getMoneyAmount() + amountToTransfer);

            return amountToTransfer;
        });
    }
}

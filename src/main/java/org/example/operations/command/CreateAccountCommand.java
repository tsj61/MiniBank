package org.example.operations.command;

import org.example.account.Account;
import org.example.account.AccountService;
import org.example.console.ConsoleInput;
import org.example.operations.ConsoleOperationType;
import org.example.operations.OperationCommand;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class CreateAccountCommand implements OperationCommand {

    private final AccountService accountService;
    private final ConsoleInput consoleInput;

    @Autowired
    public CreateAccountCommand(
            AccountService accountService,
            ConsoleInput consoleInput
    ) {
        this.accountService = accountService;
        this.consoleInput = consoleInput;
    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.ACCOUNT_CREATE;
    }

    @Override
    public void execute() {
        Long userId = consoleInput.readPositiveLong("Enter user id:", "user id");
        Account account = accountService.createAccountInTransaction(userId);

        System.out.println("Account created: " + account);
    }
}

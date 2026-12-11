package org.example.operations.command;

import org.example.account.AccountService;
import org.example.console.ConsoleInput;
import org.example.operations.ConsoleOperationType;
import org.example.operations.OperationCommand;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class TransferAccountCommand implements OperationCommand {

    private final AccountService accountService;
    private final ConsoleInput consoleInput;

    @Autowired
    public TransferAccountCommand(AccountService accountService, ConsoleInput consoleInput) {
        this.accountService = accountService;
        this.consoleInput = consoleInput;
    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.ACCOUNT_TRANSFER;
    }

    @Override
    public void execute() {
        Long fromAccountId = consoleInput.readPositiveLong("Enter source account id:", "source account id");
        Long toAccountId = consoleInput.readPositiveLong("Enter target account id:", "target account id");
        int amount = consoleInput.readPositiveInt("Enter amount:", "amount");

        if (Objects.equals(fromAccountId, toAccountId)) {
            throw new IllegalArgumentException("source and target account id must be different");
        }

        int received = accountService.transfer(fromAccountId, toAccountId, amount);

        Long fromUser = accountService.getAccountById(fromAccountId).getUser().getId();
        Long toUser = accountService.getAccountById(toAccountId).getUser().getId();

        String base = "Transfer completed from account " + fromAccountId + " to account " + toAccountId +
                ". Amount: " + amount;

        if (Objects.equals(fromUser, toUser)) {
            System.out.println(base + " (no commission, same user)");
        } else {
            System.out.println(
                    base + ", commission: " + (amount - received) + ", recipient received: " + received);
        }
    }
}


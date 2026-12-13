package com.bank;

import java.util.HashMap;
import java.util.Map;

public class AccountService {

    private final AccountRepository repository;

    public AccountService(AccountRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("AccountRepository must not be null");
        }
        this.repository = repository;
    }

    public AccountService() {
        this(createInMemoryRepository());
    }

    private static AccountRepository createInMemoryRepository() {
        Map<String, Account> storage = new HashMap<>();
        return new AccountRepository() {
            @Override
            public Account findByAccountNumber(String accountNumber) {
                return storage.get(accountNumber);
            }

            @Override
            public void save(String accountNumber, Account account) {
                storage.put(accountNumber, account);
            }
        };
    }

    public void addAccount(Account account) {
        if (account == null) {
            throw new IllegalArgumentException("Account must not be null");
        }
        registerAccount(account.getAccountNumber(), account);
    }

    public void registerAccount(String accountNumber, Account account) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number must not be blank");
        }
        if (account == null) {
            throw new IllegalArgumentException("Account must not be null");
        }
        repository.save(accountNumber.trim(), account);
    }

    public Account findAccount(String accountNumber) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            return null;
        }
        return repository.findByAccountNumber(accountNumber.trim());
    }

    public boolean processDeposit(String accountNumber, double amount) {
        Account account = findAccount(accountNumber);
        if (account == null) {
            return false;
        }
        boolean success = account.deposit(amount);
        if (success) {
            repository.save(accountNumber.trim(), account);
        }
        return success;
    }

    public boolean processWithdrawal(String accountNumber, double amount) {
        if (amount <= 0) {
            return false;
        }
        Account account = findAccount(accountNumber);
        if (account == null) {
            return false;
        }
        boolean success = account.withdraw(amount);
        if (success) {
            repository.save(accountNumber.trim(), account);
        }
        return success;
    }

    public boolean processTransfer(String sourceAccNo, String targetAccNo, double amount, double transferLimit) {
        if (sourceAccNo == null || targetAccNo == null) {
            return false;
        }
        String fromId = sourceAccNo.trim();
        String toId = targetAccNo.trim();
        if (fromId.isEmpty() || toId.isEmpty() || fromId.equals(toId)) {
            return false;
        }

        Account source = findAccount(fromId);
        Account target = findAccount(toId);
        if (source == null || target == null) {
            return false;
        }

        boolean success = source.transfer(target, amount, transferLimit);
        if (success) {
            repository.save(fromId, source);
            repository.save(toId, target);
        }
        return success;
    }
}

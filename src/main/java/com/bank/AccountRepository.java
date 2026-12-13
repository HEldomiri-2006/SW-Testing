package com.bank;

public interface AccountRepository {

    Account findByAccountNumber(String accountNumber);

    void save(String accountNumber, Account account);
}

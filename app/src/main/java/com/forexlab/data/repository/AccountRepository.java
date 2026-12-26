package com.forexlab.data.repository;

import com.forexlab.data.source.AccountDao;
import com.forexlab.data.source.DatabaseHelper;
import com.forexlab.domain.entities.Account;

/**
 * Repositorio de conta virtual.
 * Centraliza regras de negócio relacionadas ao saldo, equity e margem da conta simulada.
 */
public class AccountRepository {

    private final AccountDao accountDao;
    private final DatabaseHelper dbHelper;

    public AccountRepository(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
        this.accountDao = new AccountDao(dbHelper);
    }

    /**
     * Inicializa a conta se ainda não existir no banco de dados.
     */
    public void initialize() {
        accountDao.initializeIfEmpty();
    }

    /**
     * Obtém o saldo atual da conta virtual.
     *
     * @return saldo atual
     */
    public double getBalance() {
        return accountDao.getBalance();
    }

    /**
     * Obtém o equity atual da conta virtual (saldo + resultado flutuante de operações abertas).
     *
     * @return equity atual
     */
    public double getEquity() {
        return accountDao.getEquity();
    }

    /**
     * Obtém a margem utilizada atualmente em operações abertas.
     *
     * @return margem utilizada
     */
    public double getMarginUsed() {
        return accountDao.getMarginUsed();
    }

    /**
     * Atualiza os valores da conta no banco de dados.
     *
     * @param balance    novo saldo
     * @param equity     novo equity
     * @param marginUsed nova margem utilizada
     */
    public void updateAccount(double balance, double equity, double marginUsed) {
        accountDao.saveAccount(balance, equity, marginUsed);
    }

    /**
     * Calcula o drawdown percentual baseado no saldo inicial registrado.
     *
     * @param initialBalance saldo inicial da conta
     * @return drawdown em percentual (0 a 100)
     */
    public double calculateDrawdownPercent(double initialBalance) {
        Account account = new Account();
        account.setEquity(getEquity());
        return account.calculateDrawdownPercent(initialBalance);
    }

    /**
     * Verifica se a conta possui saldo suficiente para abrir uma operação com o valor de risco informado.
     *
     * @param riskAmount valor de risco em moeda da conta
     * @return true se houver saldo suficiente, false caso contrário
     */
    public boolean hasSufficientBalance(double riskAmount) {
        return getBalance() >= riskAmount;
    }
}
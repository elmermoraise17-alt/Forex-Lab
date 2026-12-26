package com.forexlab.domain.entities;

/**
 * Entidade de domínio que representa a conta virtual do usuário.
 * Controla saldo, equity e margem utilizada — apenas simulação.
 */
public class Account extends BaseEntity {

    private double balance;
    private double equity;
    private double marginUsed;

    public Account() {
        this.balance = 10000.0;
        this.equity = 10000.0;
        this.marginUsed = 0.0;
    }

    // Getters e Setters

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public double getEquity() {
        return equity;
    }

    public void setEquity(double equity) {
        this.equity = equity;
    }

    public double getMarginUsed() {
        return marginUsed;
    }

    public void setMarginUsed(double marginUsed) {
        this.marginUsed = marginUsed;
    }

    /**
     * Calcula o drawdown percentual baseado no saldo inicial.
     *
     * @param initialBalance saldo inicial da conta
     * @return drawdown em percentual (0 a 100)
     */
    public double calculateDrawdownPercent(double initialBalance) {
        if (initialBalance <= 0) {
            return 0.0;
        }
        return ((initialBalance - equity) / initialBalance) * 100.0;
    }
}
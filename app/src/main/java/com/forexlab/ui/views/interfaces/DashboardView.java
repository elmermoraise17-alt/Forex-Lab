package com.forexlab.ui.views.interfaces;

/**
 * Interface da View do Dashboard.
 * Define o contrato de exibição de saldo, equity e estatísticas rápidas.
 */
public interface DashboardView extends BaseView {

    /**
     * Exibe o saldo atual da conta virtual.
     *
     * @param balance valor do saldo
     */
    void displayBalance(double balance);

    /**
     * Exibe o equity atual da conta virtual.
     *
     * @param equity valor do equity
     */
    void displayEquity(double equity);

    /**
     * Exibe o drawdown percentual da conta.
     *
     * @param drawdownPercent valor do drawdown em percentual
     */
    void displayDrawdown(double drawdownPercent);

    /**
     * Exibe o número total de operações do dia.
     *
     * @param count quantidade de operações
     */
    void displayDailyTrades(int count);

    /**
     * Exibe o número de perdas do dia.
     *
     * @param losses quantidade de perdas
     */
    void displayDailyLosses(int losses);
}
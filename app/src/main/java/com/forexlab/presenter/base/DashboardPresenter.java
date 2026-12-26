package com.forexlab.presenter.base;

import com.forexlab.data.repository.AccountRepository;
import com.forexlab.data.repository.TradeRepository;
import com.forexlab.ui.views.interfaces.DashboardView;

/**
 * Presenter do Dashboard.
 * Coordena a obtenção de dados da conta e operações, e atualiza a View através do contrato MVP.
 */
public class DashboardPresenter extends BasePresenter<DashboardView> {

    private static final double INITIAL_BALANCE = 10000.0;

    private final AccountRepository accountRepository;
    private final TradeRepository tradeRepository;

    /**
     * Cria o Presenter do Dashboard com os repositórios necessários.
     *
     * @param accountRepository repositório da conta virtual
     * @param tradeRepository   repositório de operações
     */
    public DashboardPresenter(AccountRepository accountRepository, TradeRepository tradeRepository) {
        this.accountRepository = accountRepository;
        this.tradeRepository = tradeRepository;
    }

    /**
     * Carrega os dados iniciais do Dashboard: saldo, equity, drawdown e estatísticas do dia.
     */
    public void loadData() {
        if (!isViewAttached()) {
            return;
        }

        if (accountRepository != null) {
            accountRepository.initialize();

            double balance = accountRepository.getBalance();
            double equity = accountRepository.getEquity();
            double marginUsed = accountRepository.getMarginUsed();
            double drawdown = accountRepository.calculateDrawdownPercent(INITIAL_BALANCE);

            view.displayBalance(balance);
            view.displayEquity(equity);
            view.displayDrawdown(drawdown);
        }

        if (tradeRepository != null) {
            int totalTrades = tradeRepository.getTotalTradesCount();
            view.displayDailyTrades(totalTrades);
            view.displayDailyLosses(0); // estatística de perdas do dia será calculada na próxima fase
        }
    }

    /**
     * Retorna o saldo atual da conta.
     *
     * @return saldo atual
     */
    public double getBalance() {
        return accountRepository != null ? accountRepository.getBalance() : 0.0;
    }

    /**
     * Retorna o equity atual da conta.
     *
     * @return equity atual
     */
    public double getEquity() {
        return accountRepository != null ? accountRepository.getEquity() : 0.0;
    }
}

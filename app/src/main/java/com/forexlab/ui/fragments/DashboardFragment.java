package com.forexlab.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.forexlab.R;
import com.forexlab.data.source.DatabaseHelper;
import com.forexlab.data.repository.AccountRepository;
import com.forexlab.data.repository.TradeRepository;
import com.forexlab.presenter.base.DashboardPresenter;
import com.forexlab.ui.fragments.base.BaseFragment;
import com.forexlab.ui.views.interfaces.DashboardView;

/**
 * Fragmento do Dashboard.
 * Exibe saldo, equity, drawdown e estatísticas rápidas do dia.
 * Segue o padrão MVP: a lógica de negócio reside no DashboardPresenter.
 */
public class DashboardFragment extends BaseFragment<DashboardPresenter> implements DashboardView {

    private TextView tvBalance;
    private TextView tvEquity;
    private TextView tvDrawdown;
    private TextView tvDailyTrades;
    private TextView tvDailyLosses;
    private TextView tvDailyProfit;

    private AccountRepository accountRepository;
    private TradeRepository tradeRepository;

    @Override
    protected DashboardPresenter createPresenter() {
        // Repositórios são inicializados em onCreateView(), onde requireContext()
        // está disponível. Retorna null aqui se ainda não foram inicializados.
        if (accountRepository != null && tradeRepository != null) {
            return new DashboardPresenter(accountRepository, tradeRepository);
        }
        return null;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        try {
            View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

            // Inicializa repositórios aqui, onde requireContext() está disponível
            // (o Fragment já está anexado à Activity).
            if (accountRepository == null || tradeRepository == null) {
                DatabaseHelper dbHelper = new DatabaseHelper(requireContext());
                accountRepository = new AccountRepository(dbHelper);
                tradeRepository = new TradeRepository(dbHelper);
            }

            tvBalance = view.findViewById(R.id.tv_balance_value);
            tvEquity = view.findViewById(R.id.tv_equity_value);
            tvDrawdown = view.findViewById(R.id.tv_drawdown_value);
            tvDailyTrades = view.findViewById(R.id.tv_daily_trades);
            tvDailyLosses = view.findViewById(R.id.tv_daily_losses);
            tvDailyProfit = view.findViewById(R.id.tv_daily_profit);

            return view;
        } catch (Exception e) {
            // Em caso de erro, retorna uma view simples em vez de crashar a app
            android.widget.TextView tv = new android.widget.TextView(requireContext());
            tv.setText("Erro ao carregar Dashboard: " + e.getMessage());
            tv.setTextSize(16);
            tv.setTextColor(android.graphics.Color.RED);
            tv.setGravity(android.view.Gravity.CENTER);
            return tv;
        }
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (presenter != null) {
            presenter.loadData();
        }
    }

    // --- Implementação do contrato DashboardView ---

    @Override
    public void displayBalance(double balance) {
        tvBalance.setText(String.format("%.2f", balance));
    }

    @Override
    public void displayEquity(double equity) {
        tvEquity.setText(String.format("%.2f", equity));
    }

    @Override
    public void displayDrawdown(double drawdownPercent) {
        tvDrawdown.setText(String.format("%.2f%%", drawdownPercent));
    }

    @Override
    public void displayDailyTrades(int count) {
        tvDailyTrades.setText(String.valueOf(count));
    }

    @Override
    public void displayDailyLosses(int losses) {
        tvDailyLosses.setText(String.valueOf(losses));
    }

    @Override
    public void onViewDestroyed() {
        // Nenhuma ação adicional necessária
    }

    @Override
    public void showLoading(boolean loading) {
        // Nenhuma ação necessária
    }

    @Override
    public void showError(String message) {
        // Nenhuma ação necessária
    }

    @Override
    public void showSuccess(String message) {
        // Nenhuma ação necessária
    }
}

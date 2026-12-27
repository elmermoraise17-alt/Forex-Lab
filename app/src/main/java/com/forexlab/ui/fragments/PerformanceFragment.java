package com.forexlab.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.forexlab.R;
import com.forexlab.backtest.BacktestResult;
import com.forexlab.backtest.BacktestTrade;
import com.forexlab.backtest.PerformanceStatistics;
import com.forexlab.ui.fragments.base.BaseFragment;

/**
 * Fragmento de Performance.
 * Exibe estatísticas de desempenho de uma estratégia de trading com base nos
 * resultados de backtest. Métricas incluem win rate, profit factor, drawdown,
 * expectativa e classificação geral.
 */
public class PerformanceFragment extends BaseFragment<Object> {

    private LinearLayout llMetricsContainer;

    @Override
    protected Object createPresenter() {
        return null;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        try {
            LinearLayout root = new LinearLayout(requireContext());
            root.setOrientation(LinearLayout.VERTICAL);
            root.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.MATCH_PARENT));
            root.setPadding(16, 16, 16, 16);

            TextView tvTitle = new TextView(requireContext());
            tvTitle.setText("Performance da Estratégia");
            tvTitle.setTextSize(24);
            tvTitle.setTypeface(android.graphics.Typeface.defaultFromStyle(android.graphics.Typeface.BOLD));
            tvTitle.setTextColor(requireContext().getResources().getColor(com.forexlab.R.color.text_primary));
            tvTitle.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        tvTitle.setPadding(0, 0, 0, 24);

        llMetricsContainer = new LinearLayout(requireContext());
        llMetricsContainer.setOrientation(LinearLayout.VERTICAL);
        llMetricsContainer.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        root.addView(tvTitle);
        root.addView(llMetricsContainer);

        // Carregar dados de exemplo (em produção, viria de um backtest real)
        loadSampleData();

        return root;
        } catch (Exception e) {
            android.widget.TextView tv = new android.widget.TextView(requireContext());
            tv.setText("Erro ao carregar Performance: " + e.getMessage());
            tv.setTextSize(16);
            tv.setTextColor(android.graphics.Color.RED);
            tv.setGravity(android.view.Gravity.CENTER);
            return tv;
        }
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        // Nada específico a inicializar
    }

    /**
     * Carrega dados de exemplo para exibição das métricas de performance.
     * Em produção, estes dados viriam de um BacktestResult real.
     */
    private void loadSampleData() {
        // Criar um BacktestResult de exemplo com algumas trades simuladas
        BacktestResult result = new BacktestResult();
        result.setSymbol("EUR/USD");
        result.setTimeframe("M5");
        result.setInitialBalance(10000.0);

        // Adicionar algumas trades de exemplo
        BacktestTrade t1 = new BacktestTrade();
        t1.setSymbol("EUR/USD");
        t1.setType(BacktestTrade.Type.BUY);
        t1.setEntryPrice(1.0850);
        t1.setExitPrice(1.0950);
        t1.setVolume(10000.0);
        t1.setStopLoss(1.0800);
        t1.setTakeProfit(1.0950);
        t1.setProfit(100.0);
        t1.setRiskAmount(50.0);
        t1.setRiskPercent(1.0);
        t1.setStatus(BacktestTrade.Status.CLOSED_WIN);
        result.getTrades().add(t1);

        BacktestTrade t2 = new BacktestTrade();
        t2.setSymbol("EUR/USD");
        t2.setType(BacktestTrade.Type.SELL);
        t2.setEntryPrice(1.0900);
        t2.setExitPrice(1.0850);
        t2.setVolume(10000.0);
        t2.setStopLoss(1.0950);
        t2.setTakeProfit(1.0800);
        t2.setProfit(50.0);
        t2.setRiskAmount(50.0);
        t2.setRiskPercent(1.0);
        t2.setStatus(BacktestTrade.Status.CLOSED_WIN);
        result.getTrades().add(t2);

        BacktestTrade t3 = new BacktestTrade();
        t3.setSymbol("EUR/USD");
        t3.setType(BacktestTrade.Type.BUY);
        t3.setEntryPrice(1.0800);
        t3.setExitPrice(1.0750);
        t3.setVolume(10000.0);
        t3.setStopLoss(1.0750);
        t3.setTakeProfit(1.0900);
        t3.setProfit(-50.0);
        t3.setRiskAmount(50.0);
        t3.setRiskPercent(1.0);
        t3.setStatus(BacktestTrade.Status.CLOSED_LOSS);
        result.getTrades().add(t3);

        result.calculateMetrics();

        // Exibir métricas na UI
        displayMetrics(result);
    }

    /**
     * Exibe as métricas de desempenho na interface.
     *
     * @param result resultado do backtest com métricas calculadas
     */
    private void displayMetrics(BacktestResult result) {
        llMetricsContainer.removeAllViews();

        addMetricRow("Símbolo", result.getSymbol());
        addMetricRow("Timeframe", result.getTimeframe());
        addMetricRow("Saldo Inicial", PerformanceStatistics.formatMoney(result.getInitialBalance()));
        addMetricRow("Saldo Final", PerformanceStatistics.formatMoney(result.getFinalBalance()));
        addMetricRow("Lucro/Prejuízo Total", PerformanceStatistics.formatMoney(result.getTotalProfit()));
        addMetricRow("Retorno Total", PerformanceStatistics.formatPercent(result.getTotalReturnPercent()));
        addMetricRow("Total de Trades", String.valueOf(result.getTotalTrades()));
        addMetricRow("Trades Vencedoras", String.valueOf(result.getWinningTrades()));
        addMetricRow("Trades Perdedoras", String.valueOf(result.getLosingTrades()));
        addMetricRow("Win Rate", PerformanceStatistics.formatPercent(result.getWinRate()));
        addMetricRow("Profit Factor", PerformanceStatistics.formatProfitFactor(result.getProfitFactor()));
        addMetricRow("Expectativa", PerformanceStatistics.formatMoney(result.getExpectancy()));
        addMetricRow("Drawdown Máximo", PerformanceStatistics.formatPercent(result.getMaxDrawdownPercent()));
        addMetricRow("Classificação Win Rate", PerformanceStatistics.classifyWinRate(result.getWinRate()));
        addMetricRow("Classificação Profit Factor", PerformanceStatistics.classifyProfitFactor(result.getProfitFactor()));
        addMetricRow("Classificação Drawdown", PerformanceStatistics.classifyDrawdown(result.getMaxDrawdownPercent()));
        addMetricRow("Classificação Expectativa", PerformanceStatistics.classifyExpectancy(result.getExpectancy()));
        addMetricRow("Classificação Geral", PerformanceStatistics.classifyOverall(result));
        addMetricRow("Recomendação", PerformanceStatistics.getRecommendation(result));
    }

    /**
     * Adiciona uma linha de métrica (label + valor) ao container.
     *
     * @param label  rótulo da métrica
     * @param value  valor da métrica
     */
    private void addMetricRow(String label, String value) {
        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        row.setPadding(0, 4, 0, 4);

        TextView tvLabel = new TextView(requireContext());
        tvLabel.setText(label);
        tvLabel.setTextSize(14);
        tvLabel.setTextColor(requireContext().getResources().getColor(com.forexlab.R.color.text_secondary));
        tvLabel.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvValue = new TextView(requireContext());
        tvValue.setText(value);
        tvValue.setTextSize(14);
        tvValue.setTypeface(android.graphics.Typeface.defaultFromStyle(android.graphics.Typeface.BOLD));
        tvValue.setTextColor(requireContext().getResources().getColor(com.forexlab.R.color.text_primary));
        tvValue.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        row.addView(tvLabel);
        row.addView(tvValue);

        llMetricsContainer.addView(row);
    }
}

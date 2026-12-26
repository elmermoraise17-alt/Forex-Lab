package com.forexlab.backtest;

import java.util.ArrayList;
import java.util.List;

/**
 * Resultado consolidado de um backtest.
 * Contém todas as métricas de desempenho e a lista de trades simuladas.
 */
public class BacktestResult {

    private String symbol;
    private String timeframe;
    private double initialBalance;
    private double finalBalance;
    private double totalProfit;
    private double totalReturnPercent;
    private int totalTrades;
    private int winningTrades;
    private int losingTrades;
    private double winRate;
    private double averageWin;
    private double averageLoss;
    private double profitFactor;
    private double maxDrawdown;
    private double maxDrawdownPercent;
    private double expectancy;
    private List<BacktestTrade> trades = new ArrayList<>();
    private List<Double> equityCurve = new ArrayList<>();

    // Getters e Setters

    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }

    public String getTimeframe() { return timeframe; }
    public void setTimeframe(String timeframe) { this.timeframe = timeframe; }

    public double getInitialBalance() { return initialBalance; }
    public void setInitialBalance(double initialBalance) { this.initialBalance = initialBalance; }

    public double getFinalBalance() { return finalBalance; }
    public void setFinalBalance(double finalBalance) { this.finalBalance = finalBalance; }

    public double getTotalProfit() { return totalProfit; }
    public void setTotalProfit(double totalProfit) { this.totalProfit = totalProfit; }

    public double getTotalReturnPercent() { return totalReturnPercent; }
    public void setTotalReturnPercent(double totalReturnPercent) { this.totalReturnPercent = totalReturnPercent; }

    public int getTotalTrades() { return totalTrades; }
    public void setTotalTrades(int totalTrades) { this.totalTrades = totalTrades; }

    public int getWinningTrades() { return winningTrades; }
    public void setWinningTrades(int winningTrades) { this.winningTrades = winningTrades; }

    public int getLosingTrades() { return losingTrades; }
    public void setLosingTrades(int losingTrades) { this.losingTrades = losingTrades; }

    public double getWinRate() { return winRate; }
    public void setWinRate(double winRate) { this.winRate = winRate; }

    public double getAverageWin() { return averageWin; }
    public void setAverageWin(double averageWin) { this.averageWin = averageWin; }

    public double getAverageLoss() { return averageLoss; }
    public void setAverageLoss(double averageLoss) { this.averageLoss = averageLoss; }

    public double getProfitFactor() { return profitFactor; }
    public void setProfitFactor(double profitFactor) { this.profitFactor = profitFactor; }

    public double getMaxDrawdown() { return maxDrawdown; }
    public void setMaxDrawdown(double maxDrawdown) { this.maxDrawdown = maxDrawdown; }

    public double getMaxDrawdownPercent() { return maxDrawdownPercent; }
    public void setMaxDrawdownPercent(double maxDrawdownPercent) { this.maxDrawdownPercent = maxDrawdownPercent; }

    public double getExpectancy() { return expectancy; }
    public void setExpectancy(double expectancy) { this.expectancy = expectancy; }

    public List<BacktestTrade> getTrades() { return trades; }
    public void setTrades(List<BacktestTrade> trades) { this.trades = trades; }

    public List<Double> getEquityCurve() { return equityCurve; }
    public void setEquityCurve(List<Double> equityCurve) { this.equityCurve = equityCurve; }

    /**
     * Calcula todas as métricas derivadas com base nas trades e balance inicial/final.
     */
    public void calculateMetrics() {
        totalTrades = trades.size();
        double grossProfit = 0.0;
        double grossLoss = 0.0;
        winningTrades = 0;
        losingTrades = 0;

        for (BacktestTrade t : trades) {
            if (t.isWin()) {
                grossProfit += t.getProfit();
                winningTrades++;
            } else if (t.isLoss()) {
                grossLoss += Math.abs(t.getProfit());
                losingTrades++;
            }
        }

        totalProfit = grossProfit - grossLoss;
        finalBalance = initialBalance + totalProfit;

        if (initialBalance > 0) {
            totalReturnPercent = (totalProfit / initialBalance) * 100.0;
        }

        if (totalTrades > 0) {
            winRate = (double) winningTrades / totalTrades * 100.0;
        }

        if (winningTrades > 0) {
            averageWin = grossProfit / winningTrades;
        }

        if (losingTrades > 0) {
            averageLoss = grossLoss / losingTrades;
        }

        if (grossLoss > 0) {
            profitFactor = grossProfit / grossLoss;
        } else if (grossProfit > 0) {
            profitFactor = Double.POSITIVE_INFINITY;
        } else {
            profitFactor = 0.0;
        }

        // Expectativa: (winRate * avgWin) - (lossRate * avgLoss)
        double winRateDecimal = winRate / 100.0;
        double lossRateDecimal = 1.0 - winRateDecimal;
        expectancy = (winRateDecimal * averageWin) - (lossRateDecimal * averageLoss);

        // Calcular drawdown máximo a partir da equity curve
        calculateDrawdownFromEquityCurve();
    }

    private void calculateDrawdownFromEquityCurve() {
        if (equityCurve.isEmpty()) {
            maxDrawdown = 0.0;
            maxDrawdownPercent = 0.0;
            return;
        }

        double peak = equityCurve.get(0);
        double maxDD = 0.0;

        for (double equity : equityCurve) {
            if (equity > peak) {
                peak = equity;
            }
            double dd = peak - equity;
            if (dd > maxDD) {
                maxDD = dd;
            }
        }

        maxDrawdown = maxDD;
        if (peak > 0) {
            maxDrawdownPercent = (maxDD / peak) * 100.0;
        }
    }

    @Override
    public String toString() {
        return String.format(
                "BacktestResult{symbol='%s', totalTrades=%d, winRate=%.2f%%, profitFactor=%.2f, totalReturn=%.2f%%, maxDD=%.2f%%}",
                symbol, totalTrades, winRate, profitFactor, totalReturnPercent, maxDrawdownPercent);
    }
}

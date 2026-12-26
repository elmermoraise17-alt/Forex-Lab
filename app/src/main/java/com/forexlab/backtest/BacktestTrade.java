package com.forexlab.backtest;

import com.forexlab.domain.entities.Trade;

/**
 * Representa uma operação simulada durante um backtest.
 * Armazena todos os dados relevantes para cálculo de métricas de desempenho.
 */
public class BacktestTrade {

    public enum Type { BUY, SELL }
    public enum Status { OPEN, CLOSED_WIN, CLOSED_LOSS, CANCELLED }

    private long id;
    private String symbol;
    private Type type;
    private double entryPrice;
    private double exitPrice;
    private double volume;
    private double stopLoss;
    private double takeProfit;
    private double profit;
    private double riskAmount;
    private double riskPercent;
    private Status status;
    private long entryTime;
    private long exitTime;

    public BacktestTrade() {
        this.status = Status.OPEN;
        this.entryTime = System.currentTimeMillis();
    }

    // Getters e Setters

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }

    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }

    public double getEntryPrice() { return entryPrice; }
    public void setEntryPrice(double entryPrice) { this.entryPrice = entryPrice; }

    public double getExitPrice() { return exitPrice; }
    public void setExitPrice(double exitPrice) { this.exitPrice = exitPrice; }

    public double getVolume() { return volume; }
    public void setVolume(double volume) { this.volume = volume; }

    public double getStopLoss() { return stopLoss; }
    public void setStopLoss(double stopLoss) { this.stopLoss = stopLoss; }

    public double getTakeProfit() { return takeProfit; }
    public void setTakeProfit(double takeProfit) { this.takeProfit = takeProfit; }

    public double getProfit() { return profit; }
    public void setProfit(double profit) { this.profit = profit; }

    public double getRiskAmount() { return riskAmount; }
    public void setRiskAmount(double riskAmount) { this.riskAmount = riskAmount; }

    public double getRiskPercent() { return riskPercent; }
    public void setRiskPercent(double riskPercent) { this.riskPercent = riskPercent; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public long getEntryTime() { return entryTime; }
    public void setEntryTime(long entryTime) { this.entryTime = entryTime; }

    public long getExitTime() { return exitTime; }
    public void setExitTime(long exitTime) { this.exitTime = exitTime; }

    /**
     * Verifica se a trade foi lucrativa.
     *
     * @return true se profit > 0 e status é CLOSED_WIN
     */
    public boolean isWin() {
        return status == Status.CLOSED_WIN;
    }

    /**
     * Verifica se a trade teve prejuízo.
     *
     * @return true se profit < 0 e status é CLOSED_LOSS
     */
    public boolean isLoss() {
        return status == Status.CLOSED_LOSS;
    }

    /**
     * Calcula o retorno percentual da trade baseado no risco.
     *
     * @return retorno em % (ex: 2.0 significa 2x o valor arriscado)
     */
    public double getR() {
        if (riskAmount <= 0) {
            return 0.0;
        }
        return profit / riskAmount;
    }
}

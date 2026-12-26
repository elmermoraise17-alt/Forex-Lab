package com.forexlab.domain.entities;

/**
 * Entidade de domínio que representa uma operação virtual (trade simulada).
 * Não envolve ordens reais — apenas simulação de trading.
 */
public class Trade extends BaseEntity {

    public enum Type {
        BUY, SELL
    }

    public enum Status {
        OPEN, CLOSED, CANCELLED
    }

    private String symbol;
    private Type type;
    private double entryPrice;
    private Double exitPrice;
    private double volume;
    private Double stopLoss;
    private Double takeProfit;
    private double profit;
    private Status status;
    private long openedAt;
    private Long closedAt;
    private Double riskAmount;
    private Double riskPercent;

    public Trade() {
        this.status = Status.OPEN;
        this.openedAt = System.currentTimeMillis();
    }

    // Getters e Setters

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public double getEntryPrice() {
        return entryPrice;
    }

    public void setEntryPrice(double entryPrice) {
        this.entryPrice = entryPrice;
    }

    public Double getExitPrice() {
        return exitPrice;
    }

    public void setExitPrice(Double exitPrice) {
        this.exitPrice = exitPrice;
    }

    public double getVolume() {
        return volume;
    }

    public void setVolume(double volume) {
        this.volume = volume;
    }

    public Double getStopLoss() {
        return stopLoss;
    }

    public void setStopLoss(Double stopLoss) {
        this.stopLoss = stopLoss;
    }

    public Double getTakeProfit() {
        return takeProfit;
    }

    public void setTakeProfit(Double takeProfit) {
        this.takeProfit = takeProfit;
    }

    public double getProfit() {
        return profit;
    }

    public void setProfit(double profit) {
        this.profit = profit;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public long getOpenedAt() {
        return openedAt;
    }

    public void setOpenedAt(long openedAt) {
        this.openedAt = openedAt;
    }

    public Long getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(Long closedAt) {
        this.closedAt = closedAt;
    }

    public Double getRiskAmount() {
        return riskAmount;
    }

    public void setRiskAmount(Double riskAmount) {
        this.riskAmount = riskAmount;
    }

    public Double getRiskPercent() {
        return riskPercent;
    }

    public void setRiskPercent(Double riskPercent) {
        this.riskPercent = riskPercent;
    }
}
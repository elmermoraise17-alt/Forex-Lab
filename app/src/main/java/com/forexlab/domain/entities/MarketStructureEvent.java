package com.forexlab.domain.entities;

/**
 * Entidade que representa um evento de estrutura de mercado - conceito SMC/ICT.
 * Inclui Break of Structure (BOS) e Change of Character (ChoCh).
 */
public class MarketStructureEvent {

    public enum Type {
        BOS_BULLISH,   // Break of Structure de alta (rompimento de máxima anterior)
        BOS_BEARISH,   // Break of Structure de baixa (rompimento de mínima anterior)
        CHOCH_BULLISH, // Change of Character de alta (inversão de tendência para cima)
        CHOCH_BEARISH  // Change of Character de baixa (inversão de tendência para baixo)
    }

    private String symbol;
    private String timeframe;
    private Type type;
    private double price;       // preço onde o evento ocorreu
    private long candleTime;    // tempo da vela que causou o evento
    private double previousHigh;  // máxima anterior (para BOS/CHOCH)
    private double previousLow;   // mínima anterior (para BOS/CHOCH)
    private long createdAt;

    public MarketStructureEvent() {
        this.createdAt = System.currentTimeMillis();
    }

    public MarketStructureEvent(String symbol, String timeframe, Type type,
                                double price, long candleTime,
                                double previousHigh, double previousLow) {
        this.symbol = symbol;
        this.timeframe = timeframe;
        this.type = type;
        this.price = price;
        this.candleTime = candleTime;
        this.previousHigh = previousHigh;
        this.previousLow = previousLow;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters e Setters

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public String getTimeframe() {
        return timeframe;
    }

    public void setTimeframe(String timeframe) {
        this.timeframe = timeframe;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public long getCandleTime() {
        return candleTime;
    }

    public void setCandleTime(long candleTime) {
        this.candleTime = candleTime;
    }

    public double getPreviousHigh() {
        return previousHigh;
    }

    public void setPreviousHigh(double previousHigh) {
        this.previousHigh = previousHigh;
    }

    public double getPreviousLow() {
        return previousLow;
    }

    public void setPreviousLow(double previousLow) {
        this.previousLow = previousLow;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Verifica se o evento é de alta (bullish).
     *
     * @return true se é BOS_BULLISH ou CHOCH_BULLISH
     */
    public boolean isBullish() {
        return type == Type.BOS_BULLISH || type == Type.CHOCH_BULLISH;
    }

    /**
     * Verifica se o evento é de baixa (bearish).
     *
     * @return true se é BOS_BEARISH ou CHOCH_BEARISH
     */
    public boolean isBearish() {
        return type == Type.BOS_BEARISH || type == Type.CHOCH_BEARISH;
    }
}

package com.forexlab.domain.entities;

/**
 * Entidade que representa um Fair Value Gap (FVG / Imbalance) - conceito SMC/ICT.
 * Um FVG ocorre quando há um desequilíbrio entre compradores e vendedores,
 * deixando um "gap" de preços não negociados entre o máximo de uma vela e o
 * mínimo da vela duas posições à frente.
 */
public class FairValueGap {

    public enum Type {
        BULLISH,  // gap de alta (preço tende a retornar para preencher de baixo para cima)
        BEARISH   // gap de baixa (preço tende a retornar para preencher de cima para baixo)
    }

    public enum Status {
        UNFILLED,   // gap ainda não foi preenchido
        PARTIAL,    // gap parcialmente preenchido
        FILLED      // gap completamente preenchido
    }

    private String symbol;
    private String timeframe;
    private Type type;
    private double topPrice;    // preço superior do gap
    private double bottomPrice; // preço inferior do gap
    private long candleTime;    // tempo da vela do meio (que cria o gap)
    private Status status;
    private long createdAt;

    public FairValueGap() {
        this.status = Status.UNFILLED;
        this.createdAt = System.currentTimeMillis();
    }

    public FairValueGap(String symbol, String timeframe, Type type,
                        double topPrice, double bottomPrice, long candleTime) {
        this.symbol = symbol;
        this.timeframe = timeframe;
        this.type = type;
        this.topPrice = topPrice;
        this.bottomPrice = bottomPrice;
        this.candleTime = candleTime;
        this.status = Status.UNFILLED;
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

    public double getTopPrice() {
        return topPrice;
    }

    public void setTopPrice(double topPrice) {
        this.topPrice = topPrice;
    }

    public double getBottomPrice() {
        return bottomPrice;
    }

    public void setBottomPrice(double bottomPrice) {
        this.bottomPrice = bottomPrice;
    }

    public long getCandleTime() {
        return candleTime;
    }

    public void setCandleTime(long candleTime) {
        this.candleTime = candleTime;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Verifica se um preço está dentro da zona do FVG.
     *
     * @param price preço a verificar
     * @return true se o preço está entre bottomPrice e topPrice
     */
    public boolean isPriceInZone(double price) {
        return price >= bottomPrice && price <= topPrice;
    }

    /**
     * Calcula o tamanho do gap.
     *
     * @return diferença entre top e bottom
     */
    public double getSize() {
        return topPrice - bottomPrice;
    }
}

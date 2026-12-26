package com.forexlab.domain.entities;

/**
 * Entidade que representa um Order Block (bloco de ordem) - conceito SMC/ICT.
 * Um Order Block é uma vela (ou grupo de velas) que precede um movimento forte
 * de preço, indicando onde instituições provavelmente posicionaram ordens.
 */
public class OrderBlock {

    public enum Type {
        BULLISH,  // bloco de ordem de alta (précede movimento para cima)
        BEARISH   // bloco de ordem de baixa (précede movimento para baixo)
    }

    public enum Status {
        UNTESTED,   // ainda não foi testado pelo preço
        TESTED,     // já foi testado
        MITIGATED   // foi mitigado (preço passou completamente através)
    }

    private String symbol;
    private String timeframe;
    private Type type;
    private double highPrice;   // topo do bloco de ordem
    private double lowPrice;    // fundo do bloco de ordem
    private long candleTime;    // tempo da vela que forma o bloco
    private Status status;
    private long createdAt;
    private boolean tested;     // se o preço já retornou ao bloco

    public OrderBlock() {
        this.status = Status.UNTESTED;
        this.createdAt = System.currentTimeMillis();
        this.tested = false;
    }

    public OrderBlock(String symbol, String timeframe, Type type,
                      double highPrice, double lowPrice, long candleTime) {
        this.symbol = symbol;
        this.timeframe = timeframe;
        this.type = type;
        this.highPrice = highPrice;
        this.lowPrice = lowPrice;
        this.candleTime = candleTime;
        this.status = Status.UNTESTED;
        this.createdAt = System.currentTimeMillis();
        this.tested = false;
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

    public double getHighPrice() {
        return highPrice;
    }

    public void setHighPrice(double highPrice) {
        this.highPrice = highPrice;
    }

    public double getLowPrice() {
        return lowPrice;
    }

    public void setLowPrice(double lowPrice) {
        this.lowPrice = lowPrice;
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

    public boolean isTested() {
        return tested;
    }

    public void setTested(boolean tested) {
        this.tested = tested;
    }

    /**
     * Verifica se um preço está dentro da zona do Order Block.
     *
     * @param price preço a verificar
     * @return true se o preço está entre lowPrice e highPrice
     */
    public boolean isPriceInZone(double price) {
        return price >= lowPrice && price <= highPrice;
    }

    /**
     * Calcula o tamanho do bloco de ordem.
     *
     * @return diferença entre high e low
     */
    public double getSize() {
        return highPrice - lowPrice;
    }
}

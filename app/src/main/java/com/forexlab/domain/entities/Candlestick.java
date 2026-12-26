package com.forexlab.domain.entities;

/**
 * Entidade de domínio que representa um candlestick (vela) de preço.
 * Usada para exibição em gráficos de candles e análise técnica.
 * Apenas dados de simulação — não envolve preços de mercado reais.
 */
public class Candlestick extends BaseEntity {

    private String symbol;
    private String timeframe; // ex: "M1", "M5", "H1", "D1"
    private long openTime;
    private double openPrice;
    private double highPrice;
    private double lowPrice;
    private double closePrice;
    private double volume;

    public Candlestick() {
    }

    public Candlestick(String symbol, String timeframe, long openTime,
                       double openPrice, double highPrice, double lowPrice,
                       double closePrice, double volume) {
        this.symbol = symbol;
        this.timeframe = timeframe;
        this.openTime = openTime;
        this.openPrice = openPrice;
        this.highPrice = highPrice;
        this.lowPrice = lowPrice;
        this.closePrice = closePrice;
        this.volume = volume;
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

    public long getOpenTime() {
        return openTime;
    }

    public void setOpenTime(long openTime) {
        this.openTime = openTime;
    }

    public double getOpenPrice() {
        return openPrice;
    }

    public void setOpenPrice(double openPrice) {
        this.openPrice = openPrice;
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

    public double getClosePrice() {
        return closePrice;
    }

    public void setClosePrice(double closePrice) {
        this.closePrice = closePrice;
    }

    public double getVolume() {
        return volume;
    }

    public void setVolume(double volume) {
        this.volume = volume;
    }

    /**
     * Verifica se a vela é de alta (close >= open).
     *
     * @return true se é uma vela de alta (bullish)
     */
    public boolean isBullish() {
        return closePrice >= openPrice;
    }

    /**
     * Calcula o tamanho do corpo da vela (|close - open|).
     *
     * @return tamanho do corpo em preço
     */
    public double getBodySize() {
        return Math.abs(closePrice - openPrice);
    }

    /**
     * Calcula o tamanho do pavio superior (high - max(open, close)).
     *
     * @return tamanho do pavio superior
     */
    public double getUpperWick() {
        return highPrice - Math.max(openPrice, closePrice);
    }

    /**
     * Calcula o tamanho do pavio inferior (min(open, close) - low).
     *
     * @return tamanho do pavio inferior
     */
    public double getLowerWick() {
        return Math.min(openPrice, closePrice) - lowPrice;
    }
}

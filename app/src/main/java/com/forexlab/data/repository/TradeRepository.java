package com.forexlab.data.repository;

import com.forexlab.data.source.DatabaseHelper;
import com.forexlab.data.source.TradeDao;

/**
 * Repositorio de operações virtuais (trades simulados).
 * Centraliza regras de negócio relacionadas à abertura, fechamento e histórico de operações.
 */
public class TradeRepository {

    private final TradeDao tradeDao;

    public TradeRepository(DatabaseHelper dbHelper) {
        this.tradeDao = new TradeDao(dbHelper);
    }

    /**
     * Abre uma nova operação virtual.
     *
     * @param symbol       par ou ativo negociado
     * @param type         tipo (BUY ou SELL)
     * @param entryPrice   preço de entrada
     * @param volume       volume da operação
     * @param stopLoss     preço de stop loss (pode ser null)
     * @param takeProfit   preço de take profit (pode ser null)
     * @param riskAmount   valor arriscado
     * @param riskPercent  percentual de risco
     * @return ID da operação criada, ou -1 em caso de falha
     */
    public long openTrade(String symbol, String type, double entryPrice, double volume,
                          Double stopLoss, Double takeProfit, Double riskAmount, Double riskPercent) {
        return tradeDao.insertTrade(symbol, type, entryPrice, volume, stopLoss, takeProfit, riskAmount, riskPercent);
    }

    /**
     * Fecha uma operação aberta.
     *
     * @param tradeId   ID da operação
     * @param exitPrice preço de saída
     * @param profit    lucro/prejuízo realizado
     * @return true se a operação foi fechada com sucesso, false caso contrário
     */
    public boolean closeTrade(long tradeId, double exitPrice, double profit) {
        int rows = tradeDao.closeTrade(tradeId, exitPrice, profit);
        return rows > 0;
    }

    /**
     * Cancela uma operação aberta.
     *
     * @param tradeId ID da operação
     * @return true se a operação foi cancelada com sucesso, false caso contrário
     */
    public boolean cancelTrade(long tradeId) {
        int rows = tradeDao.cancelTrade(tradeId);
        return rows > 0;
    }

    /**
     * Consulta todas as operações abertas.
     *
     * @return lista de IDs das operações abertas
     */
    public java.util.List<Long> getOpenTradeIds() {
        return tradeDao.getOpenTradeIds();
    }

    /**
     * Consulta o histórico de operações fechadas.
     *
     * @return lista de operações fechadas
     */
    public java.util.List<TradeDao.ClosedTrade> getClosedTrades() {
        return tradeDao.getClosedTrades();
    }

    /**
     * Consulta a quantidade total de operações registradas.
     *
     * @return quantidade total
     */
    public int getTotalTradesCount() {
        return tradeDao.getTotalTradesCount();
    }
}
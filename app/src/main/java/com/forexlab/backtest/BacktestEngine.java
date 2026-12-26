package com.forexlab.backtest;

import com.forexlab.analysis.SMCAnalyzer;
import com.forexlab.domain.entities.Candlestick;
import com.forexlab.domain.entities.OrderBlock;
import com.forexlab.util.RiskManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Engine de backtesting puro Java.
 * Simula a execução de uma estratégia de trading sobre dados históricos de candlesticks.
 * <p>
 * Estratégia padrão:
 *   - Entrada BUY quando preço rompe um Order Block Bullish (preço acima do high do OB)
 *   - Entrada SELL quando preço rompe um Order Block Bearish (preço abaixo do low do OB)
 *   - Stop Loss: do lado oposto do Order Block
 *   - Take Profit: 2x o risco (Risk/Reward 1:2)
 *   - Risco por trade: 1% do saldo atual
 * <p>
 * Esta classe é Java puro (sem dependências do Android) para permitir
 * testes de unidade locais.
 */
public class BacktestEngine {

    private final String symbol;
    private final String timeframe;
    private final double initialBalance;
    private final double riskPercentPerTrade;

    private double currentBalance;
    private List<BacktestTrade> closedTrades = new ArrayList<>();
    private List<Double> equityCurve = new ArrayList<>();
    private List<Candlestick> candles;
    private SMCAnalyzer smcAnalyzer;

    /**
     * Cria o engine de backtest.
     *
     * @param symbol               símbolo do ativo
     * @param timeframe            timeframe dos candles
     * @param initialBalance       saldo inicial da conta simulada
     * @param riskPercentPerTrade  percentual de risco por operação (ex: 1.0 para 1%)
     */
    public BacktestEngine(String symbol, String timeframe,
                          double initialBalance, double riskPercentPerTrade) {
        this.symbol = symbol;
        this.timeframe = timeframe;
        this.initialBalance = initialBalance;
        this.currentBalance = initialBalance;
        this.riskPercentPerTrade = riskPercentPerTrade;
        this.smcAnalyzer = new SMCAnalyzer(symbol, timeframe);
    }

    /**
     * Executa o backtest sobre a lista de candles fornecida.
     *
     * @param candles lista de candles ordenados por tempo (mais antigo primeiro)
     * @return resultado do backtest com métricas de desempenho
     */
    public BacktestResult run(List<Candlestick> candles) {
        this.candles = candles;
        closedTrades.clear();
        equityCurve.clear();
        currentBalance = initialBalance;

        if (candles == null || candles.size() < 10) {
            return buildResult();
        }

        // Detectar Order Blocks em todos os candles
        List<OrderBlock> orderBlocks = smcAnalyzer.detectOrderBlocks(candles);

        // Simular vela por vela
        for (int i = 0; i < candles.size(); i++) {
            Candlestick current = candles.get(i);

            // Registrar equity no ponto atual
            equityCurve.add(currentBalance);

            // Verificar se alguma trade aberta deve ser fechada (SL/TP atingido)
            // (nesta implementação simplificada, não mantemos trades abertas entre velas
            //  - cada sinal é executado e fechado dentro da mesma vela se possível)

            // Verificar sinais de entrada com base em Order Blocks
            // Verificar se o preço atual rompeu algum OB recente
            for (OrderBlock ob : orderBlocks) {
                if (ob.getCandleTime() >= current.getOpenTime()) {
                    continue; // OB no futuro ou na vela atual, ignorar
                }

                // Apenas considerar OBs das últimas 20 velas para evitar sinais antigos
                if (current.getOpenTime() - ob.getCandleTime() > 20L * 5 * 60 * 1000) {
                    continue;
                }

                // Sinal BUY: preço rompe acima do high de um OB Bullish
                if (ob.getType() == OrderBlock.Type.BULLISH
                        && current.getHighPrice() > ob.getHighPrice()
                        && current.getClosePrice() > ob.getHighPrice()) {

                    double entry = ob.getHighPrice();
                    double stopLoss = ob.getLowPrice();
                    double riskDistance = Math.abs(entry - stopLoss);
                    if (riskDistance <= 0) continue;

                    double takeProfit = entry + (2.0 * riskDistance); // RR 1:2
                    double riskAmount = currentBalance * (riskPercentPerTrade / 100.0);
                    double volume = riskAmount / riskDistance;

                    // Simular: verificar se SL ou TP é atingido na próxima vela
                    if (i + 1 < candles.size()) {
                        Candlestick next = candles.get(i + 1);
                        double exitPrice;
                        BacktestTrade.Status status;

                        if (next.getLowPrice() <= stopLoss) {
                            exitPrice = stopLoss;
                            status = BacktestTrade.Status.CLOSED_LOSS;
                        } else if (next.getHighPrice() >= takeProfit) {
                            exitPrice = takeProfit;
                            status = BacktestTrade.Status.CLOSED_WIN;
                        } else {
                            // Nenhum atingido, fechar no close da próxima vela
                            exitPrice = next.getClosePrice();
                            status = exitPrice > entry
                                    ? BacktestTrade.Status.CLOSED_WIN
                                    : BacktestTrade.Status.CLOSED_LOSS;
                        }

                        double profit = calculateProfit(entry, exitPrice, volume, true);
                        closeTrade(entry, exitPrice, volume, stopLoss, takeProfit,
                                riskAmount, riskPercentPerTrade, profit, status);
                    }
                }

                // Sinal SELL: preço rompe abaixo do low de um OB Bearish
                if (ob.getType() == OrderBlock.Type.BEARISH
                        && current.getLowPrice() < ob.getLowPrice()
                        && current.getClosePrice() < ob.getLowPrice()) {

                    double entry = ob.getLowPrice();
                    double stopLoss = ob.getHighPrice();
                    double riskDistance = Math.abs(stopLoss - entry);
                    if (riskDistance <= 0) continue;

                    double takeProfit = entry - (2.0 * riskDistance); // RR 1:2
                    double riskAmount = currentBalance * (riskPercentPerTrade / 100.0);
                    double volume = riskAmount / riskDistance;

                    if (i + 1 < candles.size()) {
                        Candlestick next = candles.get(i + 1);
                        double exitPrice;
                        BacktestTrade.Status status;

                        if (next.getHighPrice() >= stopLoss) {
                            exitPrice = stopLoss;
                            status = BacktestTrade.Status.CLOSED_LOSS;
                        } else if (next.getLowPrice() <= takeProfit) {
                            exitPrice = takeProfit;
                            status = BacktestTrade.Status.CLOSED_WIN;
                        } else {
                            exitPrice = next.getClosePrice();
                            status = exitPrice < entry
                                    ? BacktestTrade.Status.CLOSED_WIN
                                    : BacktestTrade.Status.CLOSED_LOSS;
                        }

                        double profit = calculateProfit(entry, exitPrice, volume, false);
                        closeTrade(entry, exitPrice, volume, stopLoss, takeProfit,
                                riskAmount, riskPercentPerTrade, profit, status);
                    }
                }
            }
        }

        // Equity final
        equityCurve.add(currentBalance);

        return buildResult();
    }

    /**
     * Calcula o lucro/prejuízo de uma operação.
     */
    private double calculateProfit(double entry, double exit, double volume, boolean isBuy) {
        double priceDiff = exit - entry;
        if (!isBuy) {
            priceDiff = -priceDiff;
        }
        return priceDiff * volume;
    }

    /**
     * Registra uma trade fechada e atualiza o saldo.
     */
    private void closeTrade(double entry, double exit, double volume,
                            double stopLoss, double takeProfit,
                            double riskAmount, double riskPercent,
                            double profit, BacktestTrade.Status status) {
        BacktestTrade trade = new BacktestTrade();
        trade.setSymbol(symbol);
        trade.setType(status == BacktestTrade.Status.CLOSED_WIN && profit > 0
                ? BacktestTrade.Type.BUY : BacktestTrade.Type.SELL);
        trade.setEntryPrice(entry);
        trade.setExitPrice(exit);
        trade.setVolume(volume);
        trade.setStopLoss(stopLoss);
        trade.setTakeProfit(takeProfit);
        trade.setProfit(profit);
        trade.setRiskAmount(riskAmount);
        trade.setRiskPercent(riskPercent);
        trade.setStatus(status);
        trade.setExitTime(System.currentTimeMillis());

        closedTrades.add(trade);
        currentBalance += profit;
    }

    /**
     * Constrói o objeto BacktestResult com todas as métricas calculadas.
     */
    private BacktestResult buildResult() {
        BacktestResult result = new BacktestResult();
        result.setSymbol(symbol);
        result.setTimeframe(timeframe);
        result.setInitialBalance(initialBalance);
        result.setTrades(closedTrades);
        result.setEquityCurve(equityCurve);
        result.calculateMetrics();
        return result;
    }
}

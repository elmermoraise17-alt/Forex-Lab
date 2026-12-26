package com.forexlab.analysis;

import com.forexlab.domain.entities.Candlestick;
import com.forexlab.domain.entities.FairValueGap;
import com.forexlab.domain.entities.MarketStructureEvent;
import com.forexlab.domain.entities.OrderBlock;

import java.util.ArrayList;
import java.util.List;

/**
 * Analisador SMC/ICT (Smart Money Concepts / Inner Circle Trader).
 * <p>
 * Detecta padrões de estrutura de mercado a partir de uma lista de candlesticks:
 *   - Order Blocks (blocos de ordem de alta e baixa)
 *   - Fair Value Gaps (desequilíbrios de preço)
 *   - Break of Structure (rompimento de máxima/mínima anterior)
 *   - Change of Character (inversão de tendência)
 * <p>
 * Esta classe é Java puro (sem dependências do Android) para permitir
 * testes de unidade locais.
 */
public class SMCAnalyzer {

    private final String symbol;
    private final String timeframe;

    /**
     * Cria o analisador para um símbolo e timeframe específicos.
     *
     * @param symbol    símbolo do ativo (ex: EUR/USD)
     * @param timeframe timeframe (ex: M5, H1, D1)
     */
    public SMCAnalyzer(String symbol, String timeframe) {
        this.symbol = symbol;
        this.timeframe = timeframe;
    }

    // ========================================================================
    // Order Blocks
    // ========================================================================

    /**
     * Detecta Order Blocks na lista de candles.
     * <p>
     * Um Order Block Bullish é a última vela de baixa antes de um forte movimento
     * de alta (que rompe a máxima anterior). Um Order Block Bearish é a última
     * vela de alta antes de um forte movimento de baixa.
     *
     * @param candles lista de candles ordenados por tempo (mais antigo primeiro)
     * @return lista de Order Blocks detectados
     */
    public List<OrderBlock> detectOrderBlocks(List<Candlestick> candles) {
        List<OrderBlock> orderBlocks = new ArrayList<>();
        if (candles == null || candles.size() < 3) {
            return orderBlocks;
        }

        for (int i = 1; i < candles.size() - 1; i++) {
            Candlestick prev = candles.get(i - 1);
            Candlestick curr = candles.get(i);
            Candlestick next = candles.get(i + 1);

            // Order Block Bullish: vela de baixa seguida de rompimento de alta
            if (!curr.isBullish() && next.isBullish()
                    && next.getHighPrice() > prev.getHighPrice()) {
                OrderBlock ob = new OrderBlock(symbol, timeframe,
                        OrderBlock.Type.BULLISH,
                        curr.getHighPrice(), curr.getLowPrice(),
                        curr.getOpenTime());
                orderBlocks.add(ob);
            }

            // Order Block Bearish: vela de alta seguida de rompimento de baixa
            if (curr.isBullish() && !next.isBullish()
                    && next.getLowPrice() < prev.getLowPrice()) {
                OrderBlock ob = new OrderBlock(symbol, timeframe,
                        OrderBlock.Type.BEARISH,
                        curr.getHighPrice(), curr.getLowPrice(),
                        curr.getOpenTime());
                orderBlocks.add(ob);
            }
        }

        return orderBlocks;
    }

    // ========================================================================
    // Fair Value Gaps
    // ========================================================================

    /**
     * Detecta Fair Value Gaps (FVG) na lista de candles.
     * <p>
     * Um FVG Bullish ocorre quando o mínimo da vela i+2 está acima do máximo da vela i,
     * deixando um gap entre eles. Um FVG Bearish ocorre quando o máximo da vela i+2
     * está abaixo do mínimo da vela i.
     *
     * @param candles lista de candles ordenados por tempo (mais antigo primeiro)
     * @return lista de Fair Value Gaps detectados
     */
    public List<FairValueGap> detectFairValueGaps(List<Candlestick> candles) {
        List<FairValueGap> fvgs = new ArrayList<>();
        if (candles == null || candles.size() < 3) {
            return fvgs;
        }

        for (int i = 0; i < candles.size() - 2; i++) {
            Candlestick c1 = candles.get(i);
            Candlestick c3 = candles.get(i + 2);

            // FVG Bullish: low de c3 > high de c1 (gap para cima)
            if (c3.getLowPrice() > c1.getHighPrice()) {
                FairValueGap fvg = new FairValueGap(symbol, timeframe,
                        FairValueGap.Type.BULLISH,
                        c3.getLowPrice(), c1.getHighPrice(),
                        c1.getOpenTime());
                fvgs.add(fvg);
            }

            // FVG Bearish: high de c3 < low de c1 (gap para baixo)
            if (c3.getHighPrice() < c1.getLowPrice()) {
                FairValueGap fvg = new FairValueGap(symbol, timeframe,
                        FairValueGap.Type.BEARISH,
                        c1.getLowPrice(), c3.getHighPrice(),
                        c1.getOpenTime());
                fvgs.add(fvg);
            }
        }

        return fvgs;
    }

    // ========================================================================
    // Market Structure (BOS / ChoCh)
    // ========================================================================

    /**
     * Detecta eventos de Break of Structure (BOS) e Change of Character (ChoCh).
     * <p>
     * BOS Bullish: preço rompe a máxima de um swing recente (continuação de alta)
     * BOS Bearish: preço rompe a mínima de um swing recente (continuação de baixa)
     * ChoCh Bullish: preço rompe a máxima após tendência de baixa (inversão para alta)
     * ChoCh Bearish: preço rompe a mínima após tendência de alta (inversão para baixa)
     *
     * @param candles lista de candles ordenados por tempo (mais antigo primeiro)
     * @return lista de eventos de estrutura de mercado
     */
    public List<MarketStructureEvent> detectMarketStructure(List<Candlestick> candles) {
        List<MarketStructureEvent> events = new ArrayList<>();
        if (candles == null || candles.size() < 5) {
            return events;
        }

        // Encontrar highs e lows de swing (simplificado: usar janela de 3 velas)
        for (int i = 2; i < candles.size() - 2; i++) {
            Candlestick curr = candles.get(i);
            Candlestick prev1 = candles.get(i - 1);
            Candlestick prev2 = candles.get(i - 2);
            Candlestick next1 = candles.get(i + 1);
            Candlestick next2 = candles.get(i + 2);

            double swingHigh = Math.max(Math.max(prev1.getHighPrice(), curr.getHighPrice()), next1.getHighPrice());
            double swingLow = Math.min(Math.min(prev1.getLowPrice(), curr.getLowPrice()), next1.getLowPrice());

            // BOS Bullish: preço rompe o swing high anterior
            if (next2.getHighPrice() > swingHigh && curr.isBullish()) {
                events.add(new MarketStructureEvent(symbol, timeframe,
                        MarketStructureEvent.Type.BOS_BULLISH,
                        next2.getHighPrice(), next2.getOpenTime(),
                        swingHigh, swingLow));
            }

            // BOS Bearish: preço rompe o swing low anterior
            if (next2.getLowPrice() < swingLow && !curr.isBullish()) {
                events.add(new MarketStructureEvent(symbol, timeframe,
                        MarketStructureEvent.Type.BOS_BEARISH,
                        next2.getLowPrice(), next2.getOpenTime(),
                        swingHigh, swingLow));
            }

            // ChoCh Bullish: após tendência de baixa, preço rompe swing high
            if (isInDowntrend(candles, i) && next2.getHighPrice() > swingHigh) {
                events.add(new MarketStructureEvent(symbol, timeframe,
                        MarketStructureEvent.Type.CHOCH_BULLISH,
                        next2.getHighPrice(), next2.getOpenTime(),
                        swingHigh, swingLow));
            }

            // ChoCh Bearish: após tendência de alta, preço rompe swing low
            if (isInUptrend(candles, i) && next2.getLowPrice() < swingLow) {
                events.add(new MarketStructureEvent(symbol, timeframe,
                        MarketStructureEvent.Type.CHOCH_BEARISH,
                        next2.getLowPrice(), next2.getOpenTime(),
                        swingHigh, swingLow));
            }
        }

        return events;
    }

    /**
     * Verifica se o mercado está em tendência de baixa na posição i.
     * Simplificado: verificar se os últimos 3 closes estão decrescentes.
     */
    private boolean isInDowntrend(List<Candlestick> candles, int i) {
        if (i < 2) return false;
        return candles.get(i - 2).getClosePrice() > candles.get(i - 1).getClosePrice()
                && candles.get(i - 1).getClosePrice() > candles.get(i).getClosePrice();
    }

    /**
     * Verifica se o mercado está em tendência de alta na posição i.
     * Simplificado: verificar se os últimos 3 closes estão crescentes.
     */
    private boolean isInUptrend(List<Candlestick> candles, int i) {
        if (i < 2) return false;
        return candles.get(i - 2).getClosePrice() < candles.get(i - 1).getClosePrice()
                && candles.get(i - 1).getClosePrice() < candles.get(i).getClosePrice();
    }

    // ========================================================================
    // Análise completa
    // ========================================================================

    /**
     * Executa todas as análises SMC e retorna um resumo consolidado.
     *
     * @param candles lista de candles ordenados por tempo
     * @return objeto SMCResult com todos os padrões detectados
     */
    public SMCResult analyze(List<Candlestick> candles) {
        SMCResult result = new SMCResult();
        result.symbol = symbol;
        result.timeframe = timeframe;
        result.orderBlocks = detectOrderBlocks(candles);
        result.fairValueGaps = detectFairValueGaps(candles);
        result.marketStructureEvents = detectMarketStructure(candles);
        result.candleCount = candles != null ? candles.size() : 0;
        return result;
    }

    /**
     * Resultado consolidado de uma análise SMC.
     */
    public static class SMCResult {
        public String symbol;
        public String timeframe;
        public int candleCount;
        public List<OrderBlock> orderBlocks = new ArrayList<>();
        public List<FairValueGap> fairValueGaps = new ArrayList<>();
        public List<MarketStructureEvent> marketStructureEvents = new ArrayList<>();

        public int getTotalPatterns() {
            return orderBlocks.size() + fairValueGaps.size() + marketStructureEvents.size();
        }
    }
}

package com.forexlab.backtest;

/**
 * Classe de utilitários para interpretação e formatação de estatísticas de desempenho.
 * Fornece métodos para classificar a qualidade de uma estratégia com base nas métricas
 * de backtest (win rate, profit factor, drawdown, expectancy).
 * <p>
 * Esta classe é Java puro (sem dependências do Android) para permitir
 * testes de unidade locais.
 */
public class PerformanceStatistics {

    /** Limite mínimo de win rate considerado aceitável (%). */
    public static final double MIN_ACCEPTABLE_WIN_RATE = 30.0;

    /** Limite mínimo de profit factor considerado aceitável. */
    public static final double MIN_ACCEPTABLE_PROFIT_FACTOR = 1.2;

    /** Limite máximo de drawdown aceitável (%). */
    public static final double MAX_ACCEPTABLE_DRAWDOWN = 15.0;

    /** Limite mínimo de expectativa positiva. */
    public static final double MIN_ACCEPTABLE_EXPECTANCY = 0.0;

    /**
     * Classifica o win rate em uma categoria qualitativa.
     *
     * @param winRate percentual de vitórias
     * @return categoria: "Excelente", "Bom", "Aceitável", "Insuficiente"
     */
    public static String classifyWinRate(double winRate) {
        if (winRate >= 60.0) return "Excelente";
        if (winRate >= 45.0) return "Bom";
        if (winRate >= MIN_ACCEPTABLE_WIN_RATE) return "Aceitável";
        return "Insuficiente";
    }

    /**
     * Classifica o profit factor em uma categoria qualitativa.
     *
     * @param profitFactor razão entre lucro bruto e prejuízo bruto
     * @return categoria: "Excelente", "Bom", "Aceitável", "Insuficiente"
     */
    public static String classifyProfitFactor(double profitFactor) {
        if (Double.isInfinite(profitFactor) || profitFactor >= 2.0) return "Excelente";
        if (profitFactor >= 1.5) return "Bom";
        if (profitFactor >= MIN_ACCEPTABLE_PROFIT_FACTOR) return "Aceitável";
        return "Insuficiente";
    }

    /**
     * Classifica o drawdown máximo em uma categoria qualitativa.
     *
     * @param drawdownPercent percentual de drawdown máximo
     * @return categoria: "Baixo", "Moderado", "Alto", "Crítico"
     */
    public static String classifyDrawdown(double drawdownPercent) {
        if (drawdownPercent <= 5.0) return "Baixo";
        if (drawdownPercent <= 10.0) return "Moderado";
        if (drawdownPercent <= MAX_ACCEPTABLE_DRAWDOWN) return "Alto";
        return "Crítico";
    }

    /**
     * Classifica a expectativa da estratégia.
     *
     * @param expectancy expectativa por trade (em unidades de risco)
     * @return categoria: "Positiva Forte", "Positiva", "Neutra", "Negativa"
     */
    public static String classifyExpectancy(double expectancy) {
        if (expectancy >= 1.0) return "Positiva Forte";
        if (expectancy > 0.0) return "Positiva";
        if (expectancy == 0.0) return "Neutra";
        return "Negativa";
    }

    /**
     * Fornece uma classificação geral da estratégia com base em todas as métricas.
     *
     * @param result resultado do backtest
     * @return classificação geral: "Aprovada", "Recomendada com ressalvas", "Não recomendada"
     */
    public static String classifyOverall(BacktestResult result) {
        int score = 0;

        // Win rate
        if (result.getWinRate() >= 45.0) score += 2;
        else if (result.getWinRate() >= 30.0) score += 1;

        // Profit factor
        if (result.getProfitFactor() >= 1.5) score += 2;
        else if (result.getProfitFactor() >= 1.2) score += 1;

        // Drawdown
        if (result.getMaxDrawdownPercent() <= 10.0) score += 2;
        else if (result.getMaxDrawdownPercent() <= 15.0) score += 1;

        // Expectancy
        if (result.getExpectancy() > 0.0) score += 2;

        // Número mínimo de trades para estatística significativa
        if (result.getTotalTrades() >= 20) score += 1;

        if (score >= 8) return "Aprovada";
        if (score >= 5) return "Recomendada com ressalvas";
        return "Não recomendada";
    }

    /**
     * Retorna uma recomendação textual baseada na classificação geral.
     *
     * @param result resultado do backtest
     * @string recomendação em texto
     */
    public static String getRecommendation(BacktestResult result) {
        String overall = classifyOverall(result);
        StringBuilder sb = new StringBuilder();
        sb.append("Estratégia ").append(overall).append(". ");

        if (result.getWinRate() < MIN_ACCEPTABLE_WIN_RATE) {
            sb.append("Win rate abaixo do aceitável (").append(String.format("%.1f", result.getWinRate())).append("%). ");
        }
        if (result.getProfitFactor() < MIN_ACCEPTABLE_PROFIT_FACTOR) {
            sb.append("Profit factor abaixo do aceitável (").append(String.format("%.2f", result.getProfitFactor())).append("%). ");
        }
        if (result.getMaxDrawdownPercent() > MAX_ACCEPTABLE_DRAWDOWN) {
            sb.append("Drawdown máximo acima do limite (").append(String.format("%.1f", result.getMaxDrawdownPercent())).append("%). ");
        }
        if (result.getTotalTrades() < 20) {
            sb.append("Poucas trades para conclusão estatística (").append(result.getTotalTrades()).append("). ");
        }

        if (sb.length() <= "Estratégia .".length()) {
            sb.append("Todas as métricas estão dentro dos limites aceitáveis.");
        }

        return sb.toString().trim();
    }

    /**
     * Formata um valor monetário para exibição.
     *
     * @param value valor a formatar
     * @return string formatada (ex: "+150.00" ou "-50.00")
     */
    public static String formatMoney(double value) {
        return String.format("%+.2f", value);
    }

    /**
     * Formata um percentual para exibição.
     *
     * @param value valor a formatar
     * @return string formatada (ex: "12.50%")
     */
    public static String formatPercent(double value) {
        return String.format("%.2f%%", value);
    }

    /**
     * Formata o profit factor para exibição.
     *
     * @param pf profit factor
     * @return string formatada (ex: "1.85" ou "∞" se infinito)
     */
    public static String formatProfitFactor(double pf) {
        if (Double.isInfinite(pf)) return "∞";
        if (Double.isNaN(pf)) return "0.00";
        return String.format("%.2f", pf);
    }

    private PerformanceStatistics() {
        // Classe utilitária — não instanciar
    }
}

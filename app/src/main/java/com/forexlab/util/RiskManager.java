package com.forexlab.util;

import com.forexlab.domain.entities.Trade;

/**
 * Gestor de risco do ForexLab.
 * Implementa as regras de negócio de trading simulado:
 *   - Risco por operação: 1% a 2% do saldo
 *   - Risk/Reward mínimo: 1:2
 *   - Máximo de 2 perdas por dia
 *   - Após 2% de drawdown, o risco é reduzido para 0.5%
 * <p>
 * Esta classe é Java puro (sem dependências do Android) para permitir
 * testes de unidade locais com {@code javac} / {@code java}.
 */
public class RiskManager {

    /**
     * Resultado do cálculo de tamanho de posição.
     */
    public static class PositionSizeResult {
        public final double riskPercent;
        public final double riskAmount;       // valor arriscado na moeda da conta
        public final double stopLossDistance; // distância do stop loss em preço
        public final double volume;           // volume sugerido (lotes)
        public final boolean valid;           // se o cálculo é válido
        public final String error;            // mensagem de erro, se inválido

        private PositionSizeResult(double riskPercent, double riskAmount,
                                   double stopLossDistance, double volume,
                                   boolean valid, String error) {
            this.riskPercent = riskPercent;
            this.riskAmount = riskAmount;
            this.stopLossDistance = stopLossDistance;
            this.volume = volume;
            this.valid = valid;
            this.error = error;
        }
    }

    /**
     * Resultado da validação de uma operação proposta.
     */
    public static class ValidationResult {
        public final boolean allowed;
        public final String reason;

        private ValidationResult(boolean allowed, String reason) {
            this.allowed = allowed;
            this.reason = reason;
        }

        public static ValidationResult allow() {
            return new ValidationResult(true, null);
        }

        public static ValidationResult deny(String reason) {
            return new ValidationResult(false, reason);
        }
    }

    /**
     * Calcula o volume (lotes) sugerido para uma operação com base no percentual de risco.
     *
     * @param balance      saldo atual da conta
     * @param riskPercent  percentual de risco (ex: 1.5 para 1.5%)
     * @param entryPrice   preço de entrada
     * @param stopLoss     preço de stop loss (pode ser null se não houver SL definido)
     * @return resultado do cálculo com volume sugerido ou erro
     */
    public PositionSizeResult calculatePositionSize(double balance, double riskPercent,
                                                     double entryPrice, Double stopLoss) {
        // Aplica redução de risco se drawdown estiver acima do limite
        double effectiveRiskPercent = riskPercent;

        // Valida percentual de risco
        if (effectiveRiskPercent < Constants.RISK_PERCENT_MIN
                || effectiveRiskPercent > Constants.RISK_PERCENT_MAX) {
            return new PositionSizeResult(
                    effectiveRiskPercent, 0.0, 0.0, 0.0, false,
                    "Risco percentual fora do intervalo permitido ("
                            + Constants.RISK_PERCENT_MIN + "% - "
                            + Constants.RISK_PERCENT_MAX + "%)"
            );
        }

        if (balance <= 0) {
            return new PositionSizeResult(
                    effectiveRiskPercent, 0.0, 0.0, 0.0, false,
                    "Saldo da conta insuficiente"
            );
        }

        double riskAmount = balance * (effectiveRiskPercent / 100.0);

        // Se não há stop loss definido, não é possível calcular o volume com precisão
        if (stopLoss == null || stopLoss <= 0) {
            return new PositionSizeResult(
                    effectiveRiskPercent, riskAmount, 0.0, 0.0, false,
                    "Stop loss é obrigatório para calcular o volume da operação"
            );
        }

        double stopLossDistance = Math.abs(entryPrice - stopLoss);
        if (stopLossDistance <= 0) {
            return new PositionSizeResult(
                    effectiveRiskPercent, riskAmount, stopLossDistance, 0.0, false,
                    "Stop loss demasiado próximo do preço de entrada"
            );
        }

        // Volume = valor arriscado / distância do stop loss
        // (simplificação: assume 1 unidade de preço = 1 unidade de valor por lote)
        double volume = riskAmount / stopLossDistance;

        return new PositionSizeResult(
                effectiveRiskPercent, riskAmount, stopLossDistance, volume, true, null
        );
    }

    /**
     * Valida se o Risk/Reward da operação respeita o mínimo exigido (1:2).
     *
     * @param entryPrice preço de entrada
     * @param stopLoss   preço de stop loss
     * @param takeProfit preço de take profit
     * @param type       tipo da operação ("BUY" ou "SELL")
     * @return resultado da validação
     */
    public ValidationResult validateRiskReward(double entryPrice, Double stopLoss,
                                                Double takeProfit, String type) {
        if (stopLoss == null || takeProfit == null) {
            return ValidationResult.deny("Stop Loss e Take Profit são obrigatórios para validar Risk/Reward");
        }

        double riskDistance = Math.abs(entryPrice - stopLoss);
        double rewardDistance = Math.abs(takeProfit - entryPrice);

        if (riskDistance <= 0) {
            return ValidationResult.deny("Stop Loss demasiado próximo do preço de entrada");
        }

        double rrRatio = rewardDistance / riskDistance;

        // Tolerância para imprecisão de ponto flutuante: 1:2.00 exato deve ser aceito
        if (rrRatio + 1e-9 < Constants.RISK_REWARD_MIN) {
            return ValidationResult.deny(
                    String.format("Risk/Reward insuficiente: 1:%.2f (mínimo exigido 1:%.2f)",
                            rrRatio, Constants.RISK_REWARD_MIN)
            );
        }

        return ValidationResult.allow();
    }

    /**
     * Verifica se a operação pode ser aberta com base nas regras de drawdown e perdas diárias.
     *
     * @param currentDrawdownPercent drawdown percentual atual da conta
     * @param dailyLosses            número de perdas já registradas hoje
     * @return resultado da validação
     */
    public ValidationResult canOpenTrade(double currentDrawdownPercent, int dailyLosses) {
        if (dailyLosses >= Constants.MAX_DAILY_LOSSES) {
            return ValidationResult.deny(
                    "Limite máximo de " + Constants.MAX_DAILY_LOSSES
                            + " perdas por dia atingido"
            );
        }

        if (currentDrawdownPercent >= Constants.DRAWDOWN_REDUCE_THRESHOLD) {
            // Drawdown >= 2%: não bloqueia, mas o risco deve ser reduzido para 0.5%
            // A operação ainda pode ser aberta com risco reduzido
        }

        return ValidationResult.allow();
    }

    /**
     * Determina o percentual de risco efetivo a ser usado, considerando drawdown.
     *
     * @param userRiskPercent percentual escolhido pelo usuário
     * @param currentDrawdownPercent drawdown atual da conta
     * @return percentual de risco efetivo a aplicar
     */
    public double effectiveRiskPercent(double userRiskPercent, double currentDrawdownPercent) {
        if (currentDrawdownPercent >= Constants.DRAWDOWN_REDUCE_THRESHOLD) {
            return Constants.RISK_PERCENT_REDUCED;
        }
        return userRiskPercent;
    }

    /**
     * Calcula o lucro/prejuízo de uma operação fechada.
     *
     * @param trade operação a ser calculada
     * @param exitPrice preço de saída
     * @return lucro/prejuízo (positivo para lucro, negativo para prejuízo)
     */
    public double calculateProfit(Trade trade, double exitPrice) {
        double entry = trade.getEntryPrice();
        double volume = trade.getVolume();
        boolean isBuy = Trade.Type.BUY.equals(trade.getType());

        double priceDiff = exitPrice - entry;
        if (!isBuy) {
            priceDiff = -priceDiff;
        }

        return priceDiff * volume;
    }
}

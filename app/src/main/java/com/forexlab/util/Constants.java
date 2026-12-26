package com.forexlab.util;

/**
 * Constantes de negócio e regras de trading do ForexLab.
 * Todos os valores são apenas para simulação — nunca envolve ordens reais.
 */
public final class Constants {

    // --- Regras de gestão de risco ---

    /** Percentual mínimo de risco por operação (em %). */
    public static final double RISK_PERCENT_MIN = 1.0;

    /** Percentual máximo de risco por operação (em %). */
    public static final double RISK_PERCENT_MAX = 2.0;

    /** Percentual de risco reduzido após atingir drawdown de 2% (em %). */
    public static final double RISK_PERCENT_REDUCED = 0.5;

    /** Limite de drawdown que dispara a redução de risco (em %). */
    public static final double DRAWDOWN_REDUCE_THRESHOLD = 2.0;

    /** Máximo de perdas permitidas por dia. */
    public static final int MAX_DAILY_LOSSES = 2;

    /** Risk/Reward mínimo aceitável (ex: 1:2 significa lucro mínimo = 2x o risco). */
    public static final double RISK_REWARD_MIN = 2.0;

    // --- Conta padrão ---

    /** Saldo inicial padrão da conta virtual. */
    public static final double DEFAULT_INITIAL_BALANCE = 10000.0;

    private Constants() {
        // Classe utilitária — não instanciar
    }
}

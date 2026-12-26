package com.forexlab.util;

import com.forexlab.domain.entities.Trade;

/**
 * Teste de unidade puro Java para o RiskManager.
 * Pode ser compilado e executado localmente com javac/java (sem dependências Android).
 *
 * Compilação:
 *   javac -d out test/java/com/forexlab/util/RiskManagerTest.java \
 *         app/src/main/java/com/forexlab/util/Constants.java \
 *         app/src/main/java/com/forexlab/util/RiskManager.java \
 *         app/src/main/java/com/forexlab/domain/entities/Trade.java \
 *         app/src/main/java/com/forexlab/domain/entities/BaseEntity.java
 *
 * Execução:
 *   java -cp out com.forexlab.util.RiskManagerTest
 */
public class RiskManagerTest {

    private static int testsPassed = 0;
    private static int testsFailed = 0;

    public static void main(String[] args) {
        System.out.println("=== Testes de Unidade: RiskManager (ForexLab) ===\n");

        testCalculatePositionSizeNormal();
        testCalculatePositionSizeNoStopLoss();
        testCalculatePositionSizeInvalidRisk();
        testCalculatePositionSizeZeroBalance();
        testValidateRiskRewardValid();
        testValidateRiskRewardInvalid();
        testValidateRiskRewardMissingSLTP();
        testCanOpenTradeDailyLossLimit();
        testCanOpenTradeAllowed();
        testEffectiveRiskPercentReduction();
        testCalculateProfitBuy();
        testCalculateProfitSell();

        System.out.println("\n=== Resultado ===");
        System.out.println("Testes aprovados: " + testsPassed);
        System.out.println("Testes falhados: " + testsFailed);
        if (testsFailed > 0) {
            System.exit(1);
        }
    }

    // ---------- Helpers ----------

    private static void check(String testName, boolean condition, String message) {
        if (condition) {
            testsPassed++;
            System.out.println("  [PASS] " + testName);
        } else {
            testsFailed++;
            System.out.println("  [FAIL] " + testName + " — " + message);
        }
    }

    private static Trade newTrade(String type, double entry, double volume) {
        Trade t = new Trade();
        t.setSymbol("EUR/USD");
        t.setType("BUY".equals(type) ? Trade.Type.BUY : Trade.Type.SELL);
        t.setEntryPrice(entry);
        t.setVolume(volume);
        return t;
    }

    // ---------- Testes ----------

    private static void testCalculatePositionSizeNormal() {
        RiskManager rm = new RiskManager();
        // Saldo 10000, risco 1%, entrada 1.1000, SL 1.0950 (distância 0.0050)
        // riskAmount = 100, volume = 100 / 0.0050 = 20000
        RiskManager.PositionSizeResult r = rm.calculatePositionSize(10000.0, 1.0, 1.1000, 1.0950);
        check("calculatePositionSize normal",
                r.valid && Math.abs(r.volume - 20000.0) < 0.01 && Math.abs(r.riskAmount - 100.0) < 0.01,
                "volume=" + r.volume + ", riskAmount=" + r.riskAmount + ", error=" + r.error);
    }

    private static void testCalculatePositionSizeNoStopLoss() {
        RiskManager rm = new RiskManager();
        RiskManager.PositionSizeResult r = rm.calculatePositionSize(10000.0, 1.0, 1.1000, null);
        check("calculatePositionSize sem Stop Loss",
                !r.valid && r.error != null && r.error.contains("Stop loss"),
                "error=" + r.error);
    }

    private static void testCalculatePositionSizeInvalidRisk() {
        RiskManager rm = new RiskManager();
        RiskManager.PositionSizeResult r = rm.calculatePositionSize(10000.0, 5.0, 1.1000, 1.0950);
        check("calculatePositionSize risco inválido (5%)",
                !r.valid && r.error != null && r.error.contains("fora do intervalo"),
                "error=" + r.error);
    }

    private static void testCalculatePositionSizeZeroBalance() {
        RiskManager rm = new RiskManager();
        RiskManager.PositionSizeResult r = rm.calculatePositionSize(0.0, 1.0, 1.1000, 1.0950);
        check("calculatePositionSize saldo zero",
                !r.valid && r.error != null && r.error.contains("insuficiente"),
                "error=" + r.error);
    }

    private static void testValidateRiskRewardValid() {
        RiskManager rm = new RiskManager();
        // Entrada 1.1000, SL 1.0950 (risco 0.0050), TP 1.1010 (lucro 0.0010) → RR = 0.2 → INVÁLIDO
        // Para ser válido precisa TP pelo menos 2x distância do SL: TP = 1.1000 + 2*0.0050 = 1.1010... wait
        // RR = reward/risk. Para 1:2, reward >= 2*risk. TP = 1.1000 + 0.0100 = 1.1100
        RiskManager.ValidationResult vr = rm.validateRiskReward(1.1000, 1.0950, 1.1100, "BUY");
        check("validateRiskReward válido (1:2)", vr.allowed, "reason=" + vr.reason);
    }

    private static void testValidateRiskRewardInvalid() {
        RiskManager rm = new RiskManager();
        // Entrada 1.1000, SL 1.0950 (risco 0.0050), TP 1.1010 (lucro 0.0010) → RR = 0.2 → INVÁLIDO
        RiskManager.ValidationResult vr = rm.validateRiskReward(1.1000, 1.0950, 1.1010, "BUY");
        check("validateRiskReward inválido (RR < 1:2)", !vr.allowed && vr.reason != null, "reason=" + vr.reason);
    }

    private static void testValidateRiskRewardMissingSLTP() {
        RiskManager rm = new RiskManager();
        RiskManager.ValidationResult vr = rm.validateRiskReward(1.1000, null, null, "BUY");
        check("validateRiskReward sem SL/TP", !vr.allowed && vr.reason != null, "reason=" + vr.reason);
    }

    private static void testCanOpenTradeDailyLossLimit() {
        RiskManager rm = new RiskManager();
        RiskManager.ValidationResult vr = rm.canOpenTrade(0.0, 2);
        check("canOpenTrade com 2 perdas (limite atingido)", !vr.allowed && vr.reason != null, "reason=" + vr.reason);
    }

    private static void testCanOpenTradeAllowed() {
        RiskManager rm = new RiskManager();
        RiskManager.ValidationResult vr = rm.canOpenTrade(0.0, 1);
        check("canOpenTrade permitido (1 perda)", vr.allowed, "reason=" + vr.reason);
    }

    private static void testEffectiveRiskPercentReduction() {
        RiskManager rm = new RiskManager();
        // Drawdown 2.5% >= 2% → risco reduzido para 0.5%
        double eff = rm.effectiveRiskPercent(1.5, 2.5);
        check("effectiveRiskPercent com drawdown >= 2%", Math.abs(eff - 0.5) < 0.001, "efetivo=" + eff);

        // Drawdown 1.0% < 2% → risco mantido em 1.5%
        double eff2 = rm.effectiveRiskPercent(1.5, 1.0);
        check("effectiveRiskPercent com drawdown < 2%", Math.abs(eff2 - 1.5) < 0.001, "efetivo=" + eff2);
    }

    private static void testCalculateProfitBuy() {
        RiskManager rm = new RiskManager();
        Trade t = newTrade("BUY", 1.1000, 10000.0);
        double profit = rm.calculateProfit(t, 1.1050);
        // (1.1050 - 1.1000) * 10000 = 0.0050 * 10000 = 50.0
        check("calculateProfit BUY lucro", Math.abs(profit - 50.0) < 0.01, "profit=" + profit);

        double loss = rm.calculateProfit(t, 1.0950);
        // (1.0950 - 1.1000) * 10000 = -0.0050 * 10000 = -50.0
        check("calculateProfit BUY prejuízo", Math.abs(loss - (-50.0)) < 0.01, "profit=" + loss);
    }

    private static void testCalculateProfitSell() {
        RiskManager rm = new RiskManager();
        Trade t = newTrade("SELL", 1.1000, 10000.0);
        double profit = rm.calculateProfit(t, 1.0950);
        // SELL: preço caiu, lucro. (1.1000 - 1.0950) * 10000 = 50.0
        check("calculateProfit SELL lucro", Math.abs(profit - 50.0) < 0.01, "profit=" + profit);

        double loss = rm.calculateProfit(t, 1.1050);
        // SELL: preço subiu, prejuízo. -50.0
        check("calculateProfit SELL prejuízo", Math.abs(loss - (-50.0)) < 0.01, "profit=" + loss);
    }
}

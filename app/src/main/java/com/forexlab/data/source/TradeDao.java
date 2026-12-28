package com.forexlab.data.source;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para a tabela {@code trades}.
 * Gerencia operações de leitura e escrita de operações virtuais (trades simulados).
 */
public class TradeDao {

    private final DatabaseHelper dbHelper;

    public TradeDao(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    /**
     * Insere uma nova operação virtual no banco de dados.
     *
     * @param symbol       par ou ativo negociado (ex: EUR/USD)
     * @param type         tipo da operação (BUY ou SELL)
     * @param entryPrice   preço de entrada
     * @param volume       volume da operação
     * @param stopLoss     preço de stop loss (pode ser null)
     * @param takeProfit   preço de take profit (pode ser null)
     * @param riskAmount   valor arriscado em moeda da conta
     * @param riskPercent  percentual de risco aplicado
     * @return ID da linha inserida, ou -1 em caso de falha
     */
    public long insertTrade(String symbol, String type, double entryPrice, double volume,
                            Double stopLoss, Double takeProfit, Double riskAmount, Double riskPercent) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("symbol", symbol);
        values.put("type", type);
        values.put("entry_price", entryPrice);
        values.put("volume", volume);
        if (stopLoss != null) values.put("stop_loss", stopLoss); else values.putNull("stop_loss");
        if (takeProfit != null) values.put("take_profit", takeProfit); else values.putNull("take_profit");
        values.put("profit", 0.0);
        values.put("status", "OPEN");
        values.put("opened_at", System.currentTimeMillis());
        values.putNull("closed_at");
        values.put("risk_amount", riskAmount);
        values.put("risk_percent", riskPercent);
        return db.insert("trades", null, values);
    }

    /**
     * Fecha uma operação aberta definindo preço de saída, lucro e status.
     *
     * @param tradeId      ID da operação
     * @param exitPrice    preço de saída
     * @param profit       lucro/prejuízo realizado
     * @return número de linhas afetadas
     */
    public int closeTrade(long tradeId, double exitPrice, double profit) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("exit_price", exitPrice);
        values.put("profit", profit);
        values.put("status", "CLOSED");
        values.put("closed_at", System.currentTimeMillis());
        return db.update("trades", values, "id = ? AND status = 'OPEN'", new String[]{String.valueOf(tradeId)});
    }

    /**
     * Cancela uma operação aberta.
     *
     * @param tradeId ID da operação
     * @return número de linhas afetadas
     */
    public int cancelTrade(long tradeId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("status", "CANCELLED");
        values.put("closed_at", System.currentTimeMillis());
        return db.update("trades", values, "id = ? AND status = 'OPEN'", new String[]{String.valueOf(tradeId)});
    }

    /**
     * Consulta todas as operações abertas com dados completos.
     *
     * @return lista de objetos OpenTrade com dados das operações abertas
     */
    public List<OpenTrade> getOpenTrades() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                "trades",
                new String[]{"id", "symbol", "type", "entry_price", "volume", "stop_loss", "take_profit", "opened_at"},
                "status = 'OPEN'", null, null, null, "opened_at DESC"
        );
        List<OpenTrade> trades = new ArrayList<>();
        while (cursor.moveToNext()) {
            OpenTrade ot = new OpenTrade();
            ot.id = cursor.getLong(0);
            ot.symbol = cursor.getString(1);
            ot.type = cursor.getString(2);
            ot.entryPrice = cursor.getDouble(3);
            ot.volume = cursor.getDouble(4);
            ot.stopLoss = cursor.isNull(5) ? null : cursor.getDouble(5);
            ot.takeProfit = cursor.isNull(6) ? null : cursor.getDouble(6);
            ot.openedAt = cursor.getLong(7);
            trades.add(ot);
        }
        cursor.close();
        return trades;
    }

    /**
     * Consulta todas as operações abertas (apenas IDs).
     *
     * @return lista de IDs das operações abertas
     */
    public List<Long> getOpenTradeIds() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("trades", new String[]{"id"}, "status = 'OPEN'", null, null, null, "opened_at DESC");
        List<Long> ids = new ArrayList<>();
        while (cursor.moveToNext()) {
            ids.add(cursor.getLong(0));
        }
        cursor.close();
        return ids;
    }

    /**
     * Consulta o total de operações fechadas (para histórico).
     *
     * @return lista de objetos com dados das operações fechadas
     */
    public List<ClosedTrade> getClosedTrades() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                "trades",
                new String[]{"id", "symbol", "type", "entry_price", "exit_price", "profit", "opened_at", "closed_at"},
                "status = 'CLOSED'", null, null, null, "closed_at DESC"
        );
        List<ClosedTrade> trades = new ArrayList<>();
        while (cursor.moveToNext()) {
            ClosedTrade ct = new ClosedTrade();
            ct.id = cursor.getLong(0);
            ct.symbol = cursor.getString(1);
            ct.type = cursor.getString(2);
            ct.entryPrice = cursor.getDouble(3);
            ct.exitPrice = cursor.getDouble(4);
            ct.profit = cursor.getDouble(5);
            ct.openedAt = cursor.getLong(6);
            ct.closedAt = cursor.getLong(7);
            trades.add(ct);
        }
        cursor.close();
        return trades;
    }

    /**
     * Consulta a quantidade total de operações.
     *
     * @return quantidade total
     */
    public int getTotalTradesCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM trades", null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    /**
     * Classe auxiliar para representar uma operação aberta retornada pelo DAO.
     */
    public static class OpenTrade {
        public long id;
        public String symbol;
        public String type;
        public double entryPrice;
        public double volume;
        public Double stopLoss;
        public Double takeProfit;
        public long openedAt;
    }

    /**
     * Classe auxiliar para representar uma operação fechada retornada pelo DAO.
     */
    public static class ClosedTrade {
        public long id;
        public String symbol;
        public String type;
        public double entryPrice;
        public double exitPrice;
        public double profit;
        public long openedAt;
        public long closedAt;
    }
}
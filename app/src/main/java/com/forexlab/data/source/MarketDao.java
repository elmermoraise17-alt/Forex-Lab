package com.forexlab.data.source;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para a tabela {@code market_symbols}.
 * Gerencia símbolos de mercado disponíveis (forex, ações, etc.).
 */
public class MarketDao {

    private final DatabaseHelper dbHelper;

    public MarketDao(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    /**
     * Insere ou atualiza um símbolo de mercado.
     *
     * @param symbol   símbolo (ex: EUR/USD)
     * @param name     nome completo (ex: Euro / Dólar Americano)
     * @param type     tipo (FOREX, STOCK, CRYPTO)
     * @param pipValue valor do pip
     * @param digits   número de casas decimais
     * @param isActive se está ativo (1) ou inativo (0)
     * @return ID da linha inserida/atualizada
     */
    public long upsertSymbol(String symbol, String name, String type, double pipValue, int digits, int isActive) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("symbol", symbol);
        values.put("name", name);
        values.put("type", type);
        values.put("pip_value", pipValue);
        values.put("digits", digits);
        values.put("is_active", isActive);

        int rows = db.update("market_symbols", values, "symbol = ?", new String[]{symbol});
        if (rows > 0) {
            return -1; // atualizado, não inserido
        }
        return db.insert("market_symbols", null, values);
    }

    /**
     * Lista todos os símbolos ativos.
     *
     * @return lista de objetos MarketSymbol com dados dos símbolos
     */
    public List<MarketSymbol> getActiveSymbols() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                "market_symbols",
                new String[]{"symbol", "name", "type", "pip_value", "digits"},
                "is_active = 1", null, null, null, "symbol ASC"
        );
        List<MarketSymbol> symbols = new ArrayList<>();
        while (cursor.moveToNext()) {
            MarketSymbol ms = new MarketSymbol();
            ms.symbol = cursor.getString(0);
            ms.name = cursor.getString(1);
            ms.type = cursor.getString(2);
            ms.pipValue = cursor.getDouble(3);
            ms.digits = cursor.getInt(4);
            symbols.add(ms);
        }
        cursor.close();
        return symbols;
    }

    /**
     * Consulta um símbolo específico por seu código.
     *
     * @param symbol código do símbolo
     * @return MarketSymbol ou null se não encontrado
     */
    public MarketSymbol getSymbolByCode(String symbol) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                "market_symbols",
                new String[]{"symbol", "name", "type", "pip_value", "digits", "is_active"},
                "symbol = ?", new String[]{symbol}, null, null, null
        );
        MarketSymbol ms = null;
        if (cursor.moveToFirst()) {
            ms = new MarketSymbol();
            ms.symbol = cursor.getString(0);
            ms.name = cursor.getString(1);
            ms.type = cursor.getString(2);
            ms.pipValue = cursor.getDouble(3);
            ms.digits = cursor.getInt(4);
            ms.isActive = cursor.getInt(5);
        }
        cursor.close();
        return ms;
    }

    /**
     * Insere símbolos padrão iniciais caso a tabela esteja vazia.
     */
    public void initializeDefaultSymbols() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("market_symbols", new String[]{"symbol"}, null, null, null, null, null);
        boolean exists = cursor.moveToFirst();
        cursor.close();

        if (!exists) {
            upsertSymbol("EUR/USD", "Euro / Dólar Americano", "FOREX", 0.0001, 5, 1);
            upsertSymbol("GBP/USD", "Libra Esterlina / Dólar Americano", "FOREX", 0.0001, 5, 1);
            upsertSymbol("USD/JPY", "Dólar Americano / Iene Japonês", "FOREX", 0.01, 3, 1);
            upsertSymbol("XAU/USD", "Ouro / Dólar Americano", "FOREX", 0.01, 2, 1);
            upsertSymbol("AAPL", "Apple Inc.", "STOCK", 0.01, 2, 1);
        }
    }

    /**
     * Classe auxiliar para representar um símbolo de mercado retornado pelo DAO.
     */
    public static class MarketSymbol {
        public String symbol;
        public String name;
        public String type;
        public double pipValue;
        public int digits;
        public int isActive;
    }
}
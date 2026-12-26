package com.forexlab.data.source;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Helper de banco de dados SQLite para o ForexLab.
 * Gerencia a criação e atualização das tabelas base da aplicação.
 * Sem dependências externas (usa apenas Android SDK nativo).
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "forexlab.db";
    private static final int DATABASE_VERSION = 1;

    // Tabelas
    public static final String TABLE_ACCOUNT = "account";
    public static final String TABLE_TRADES = "trades";
    public static final String TABLE_DAILY_STATS = "daily_stats";
    public static final String TABLE_MARKET_SYMBOLS = "market_symbols";
    public static final String TABLE_CANDLES = "candles";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_ACCOUNT + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "balance REAL NOT NULL DEFAULT 10000.0, " +
                "equity REAL NOT NULL DEFAULT 10000.0, " +
                "margin_used REAL NOT NULL DEFAULT 0.0, " +
                "created_at INTEGER NOT NULL, " +
                "updated_at INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_TRADES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "symbol TEXT NOT NULL, " +
                "type TEXT NOT NULL, " +
                "entry_price REAL NOT NULL, " +
                "exit_price REAL, " +
                "volume REAL NOT NULL, " +
                "stop_loss REAL, " +
                "take_profit REAL, " +
                "profit REAL DEFAULT 0.0, " +
                "status TEXT NOT NULL DEFAULT 'OPEN', " +
                "opened_at INTEGER NOT NULL, " +
                "closed_at INTEGER, " +
                "risk_amount REAL, " +
                "risk_percent REAL)");

        db.execSQL("CREATE TABLE " + TABLE_DAILY_STATS + " (" +
                "date TEXT PRIMARY KEY, " +
                "trades_count INTEGER DEFAULT 0, " +
                "losses_count INTEGER DEFAULT 0, " +
                "total_profit REAL DEFAULT 0.0, " +
                "drawdown_percent REAL DEFAULT 0.0)");

        db.execSQL("CREATE TABLE " + TABLE_MARKET_SYMBOLS + " (" +
                "symbol TEXT PRIMARY KEY, " +
                "name TEXT NOT NULL, " +
                "type TEXT NOT NULL, " +
                "pip_value REAL NOT NULL DEFAULT 0.0001, " +
                "digits INTEGER NOT NULL DEFAULT 5, " +
                "is_active INTEGER NOT NULL DEFAULT 1)");

        db.execSQL("CREATE TABLE " + TABLE_CANDLES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "symbol TEXT NOT NULL, " +
                "timeframe TEXT NOT NULL, " +
                "open_time INTEGER NOT NULL, " +
                "open_price REAL NOT NULL, " +
                "high_price REAL NOT NULL, " +
                "low_price REAL NOT NULL, " +
                "close_price REAL NOT NULL, " +
                "volume REAL NOT NULL DEFAULT 0, " +
                "UNIQUE(symbol, timeframe, open_time))");

        db.execSQL("CREATE INDEX idx_trades_symbol ON " + TABLE_TRADES + "(symbol)");
        db.execSQL("CREATE INDEX idx_trades_status ON " + TABLE_TRADES + "(status)");
        db.execSQL("CREATE INDEX idx_candles_symbol_tf ON " + TABLE_CANDLES + "(symbol, timeframe)");
        db.execSQL("CREATE INDEX idx_candles_time ON " + TABLE_CANDLES + "(open_time)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CANDLES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MARKET_SYMBOLS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DAILY_STATS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRADES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ACCOUNT);
        onCreate(db);
    }
}
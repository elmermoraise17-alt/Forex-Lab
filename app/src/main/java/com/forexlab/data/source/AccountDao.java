package com.forexlab.data.source;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

/**
 * Data Access Object para a tabela {@code account}.
 * Gerencia operações de leitura e escrita na conta virtual do usuário.
 */
public class AccountDao {

    private final DatabaseHelper dbHelper;

    public AccountDao(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    /**
     * Insere ou atualiza a conta virtual no banco de dados.
     * Como há apenas uma conta por aplicação, atualiza o registro existente ou insere se vazio.
     *
     * @param balance  saldo disponível
     * @param equity   equity atual (saldo + resultado flutuante)
     * @param marginUsed margem utilizada em operações abertas
     * @return ID da linha inserida/atualizada, ou -1 em caso de falha
     */
    public long saveAccount(double balance, double equity, double marginUsed) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("balance", balance);
        values.put("equity", equity);
        values.put("margin_used", marginUsed);
        values.put("updated_at", System.currentTimeMillis());

        // Verifica se já existe registro
        Cursor cursor = db.query("account", new String[]{"id"}, null, null, null, null, null);
        if (cursor.moveToFirst()) {
            long id = cursor.getLong(0);
            cursor.close();
            int rows = db.update("account", values, "id = ?", new String[]{String.valueOf(id)});
            return rows > 0 ? id : -1;
        }
        cursor.close();

        values.put("created_at", System.currentTimeMillis());
        return db.insert("account", null, values);
    }

    /**
     * Consulta o saldo atual da conta.
     *
     * @return saldo atual, ou 0.0 se não houver registro
     */
    public double getBalance() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("account", new String[]{"balance"}, null, null, null, null, null);
        double balance = 0.0;
        if (cursor.moveToFirst()) {
            balance = cursor.getDouble(0);
        }
        cursor.close();
        return balance;
    }

    /**
     * Consulta o equity atual da conta.
     *
     * @return equity atual, ou 0.0 se não houver registro
     */
    public double getEquity() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("account", new String[]{"equity"}, null, null, null, null, null);
        double equity = 0.0;
        if (cursor.moveToFirst()) {
            equity = cursor.getDouble(0);
        }
        cursor.close();
        return equity;
    }

    /**
     * Consulta a margem utilizada.
     *
     * @return margem utilizada, ou 0.0 se não houver registro
     */
    public double getMarginUsed() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("account", new String[]{"margin_used"}, null, null, null, null, null);
        double marginUsed = 0.0;
        if (cursor.moveToFirst()) {
            marginUsed = cursor.getDouble(0);
        }
        cursor.close();
        return marginUsed;
    }

    /**
     * Inicializa a conta com saldo padrão caso não exista registro.
     */
    public void initializeIfEmpty() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("account", new String[]{"id"}, null, null, null, null, null);
        boolean exists = cursor.moveToFirst();
        cursor.close();

        if (!exists) {
            saveAccount(10000.0, 10000.0, 0.0);
        }
    }
}
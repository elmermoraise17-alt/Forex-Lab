package com.forexlab.data.repository;

import com.forexlab.data.source.DatabaseHelper;
import com.forexlab.data.source.MarketDao;

/**
 * Repositorio de mercado.
 * Centraliza regras de negócio relacionadas aos símbolos de mercado disponíveis.
 */
public class MarketRepository {

    private final MarketDao marketDao;

    public MarketRepository(DatabaseHelper dbHelper) {
        this.marketDao = new MarketDao(dbHelper);
    }

    /**
     * Inicializa os símbolos padrão caso a tabela esteja vazia.
     */
    public void initializeDefaultSymbols() {
        marketDao.initializeDefaultSymbols();
    }

    /**
     * Lista todos os símbolos de mercado ativos.
     *
     * @return lista de símbolos ativos
     */
    public java.util.List<MarketDao.MarketSymbol> getActiveSymbols() {
        return marketDao.getActiveSymbols();
    }

    /**
     * Consulta um símbolo específico por seu código.
     *
     * @param symbol código do símbolo (ex: EUR/USD)
     * @return objeto MarketSymbol ou null se não encontrado
     */
    public MarketDao.MarketSymbol getSymbol(String symbol) {
        return marketDao.getSymbolByCode(symbol);
    }

    /**
     * Insere ou atualiza um símbolo de mercado.
     *
     * @param symbol    código do símbolo
     * @param name      nome completo
     * @param type      tipo (FOREX, STOCK, CRYPTO)
     * @param pipValue  valor do pip
     * @param digits    casas decimais
     * @param isActive  1 se ativo, 0 se inativo
     */
    public void upsertSymbol(String symbol, String name, String type, double pipValue, int digits, int isActive) {
        marketDao.upsertSymbol(symbol, name, type, pipValue, digits, isActive);
    }
}
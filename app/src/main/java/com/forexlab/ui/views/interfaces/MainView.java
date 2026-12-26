package com.forexlab.ui.views.interfaces;

/**
 * Interface da View principal (MainActivity).
 * Define o contrato de navegação entre as telas do aplicativo.
 */
public interface MainView extends BaseView {

    /**
     * Navega para a tela do Dashboard.
     */
    void navigateToDashboard();

    /**
     * Navega para a tela de Mercados.
     */
    void navigateToMarkets();

    /**
     * Navega para a tela do Gráfico.
     */
    void navigateToChart();

    /**
     * Navega para a tela de Operação (Trade).
     */
    void navigateToTrade();

    /**
     * Navega para a tela de Histórico.
     */
    void navigateToHistory();

    /**
     * Navega para a tela de Definições.
     */
    void navigateToSettings();

    /**
     * Navega para a tela de Performance.
     */
    void navigateToPerformance();

    /**
     * Define o item selecionado na navegação inferior.
     *
     * @param itemId ID do item de menu selecionado
     */
    void setSelectedNavigationItem(int itemId);
}
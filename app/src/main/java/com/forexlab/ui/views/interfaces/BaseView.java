package com.forexlab.ui.views.interfaces;

/**
 * Interface base para todas as Views do padrão MVP.
 * Define o contrato de ciclo de vida entre View e Presenter.
 */
public interface BaseView {

    /**
     * Chamado quando a View é criada e pronta para interagir com o Presenter.
     */
    void onViewCreated();

    /**
     * Chamado quando a View é destruída e deve soltar a referência ao Presenter.
     */
    void onViewDestroyed();

    /**
     * Exibe uma mensagem de loading na View.
     *
     * @param loading true para exibir loading, false para ocultar
     */
    void showLoading(boolean loading);

    /**
     * Exibe uma mensagem de erro na View.
     *
     * @param message mensagem de erro a ser exibida
     */
    void showError(String message);

    /**
     * Exibe uma mensagem de sucesso na View.
     *
     * @param message mensagem de sucesso a ser exibida
     */
    void showSuccess(String message);
}
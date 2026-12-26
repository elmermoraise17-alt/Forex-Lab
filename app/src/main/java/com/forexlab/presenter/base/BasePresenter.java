package com.forexlab.presenter.base;

import com.forexlab.ui.views.interfaces.BaseView;

/**
 * Classe base abstrata para todos os Presenters do padrão MVP.
 * Gerencia a referência à View e garante limpeza de memória.
 *
 * @param <V> tipo da View associada a este Presenter
 */
public abstract class BasePresenter<V extends BaseView> {

    protected V view;

    /**
     * Vincula uma View ao Presenter.
     *
     * @param view instância da View a ser vinculada
     */
    public void attachView(V view) {
        this.view = view;
        if (this.view != null) {
            this.view.onViewCreated();
        }
    }

    /**
     * Desvincula a View do Presenter, evitando vazamentos de memória.
     */
    public void detachView() {
        if (this.view != null) {
            this.view.onViewDestroyed();
        }
        this.view = null;
    }

    /**
     * Verifica se há uma View vinculada.
     *
     * @return true se a View está vinculada, false caso contrário
     */
    public boolean isViewAttached() {
        return view != null;
    }
}
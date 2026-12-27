package com.forexlab.ui.fragments.base;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import com.forexlab.presenter.base.BasePresenter;
import com.forexlab.ui.views.interfaces.BaseView;

/**
 * Fragment base que implementa o contrato {@link BaseView}.
 * Gerencia o ciclo de vida do Presenter associado (vinculação e desvinculação).
 * <p>
 * Fragmentos que não utilizam Presenter podem retornar {@code null} em
 * {@link #createPresenter()} — neste caso, nenhum vínculo de MVP é estabelecido.
 *
 * @param <P> tipo do Presenter associado (ou qualquer tipo, se não houver Presenter)
 */
public abstract class BaseFragment<P> extends Fragment implements BaseView {

    protected P presenter;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.presenter = createPresenter();
        if (this.presenter instanceof BasePresenter) {
            @SuppressWarnings("unchecked")
            BasePresenter<P> typedPresenter = (BasePresenter<P>) this.presenter;
            typedPresenter.attachView(this);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (this.presenter instanceof BasePresenter) {
            ((BasePresenter<?>) this.presenter).detachView();
        }
    }

    /**
     * Cria a instância do Presenter associado a este Fragment.
     *
     * @return instância do Presenter, ou {@code null} se este fragmento não utilizar Presenter
     */
    protected abstract P createPresenter();
}

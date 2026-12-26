package com.forexlab.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.forexlab.R;

/**
 * Fragmento de Gráfico.
 * Exibe placeholder para a View de candlestick (em desenvolvimento nas próximas fases).
 */
public class ChartFragment extends BaseFragment<Object> {

    @Override
    protected Object createPresenter() {
        return null;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_chart, container, false);
    }

    @Override
    public void onViewCreated() {
        // Nada específico a inicializar
    }
}
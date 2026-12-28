package com.forexlab.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.forexlab.R;
import com.forexlab.data.source.DatabaseHelper;
import com.forexlab.data.repository.MarketRepository;
import com.forexlab.ui.adapters.SymbolAdapter;
import com.forexlab.ui.fragments.base.BaseFragment;

/**
 * Fragmento de Mercados.
 * Exibe a lista de símbolos de mercado disponíveis.
 */
public class MarketsFragment extends BaseFragment<Object> {

    private RecyclerView rvMarkets;
    private SymbolAdapter symbolAdapter;

    @Override
    protected Object createPresenter() {
        return null;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        try {
            View view = inflater.inflate(R.layout.fragment_markets, container, false);

            DatabaseHelper dbHelper = new DatabaseHelper(requireContext());
            MarketRepository marketRepository = new MarketRepository(dbHelper);
            marketRepository.initializeDefaultSymbols();

            rvMarkets = view.findViewById(R.id.rv_markets);
            rvMarkets.setLayoutManager(new LinearLayoutManager(requireContext()));

            symbolAdapter = new SymbolAdapter(requireContext(), marketRepository.getActiveSymbols());
            rvMarkets.setAdapter(symbolAdapter);

            return view;
        } catch (Exception e) {
            android.widget.TextView tv = new android.widget.TextView(requireContext());
            tv.setText("Erro ao carregar Mercados: " + e.getMessage());
            tv.setTextSize(16);
            tv.setTextColor(android.graphics.Color.RED);
            tv.setGravity(android.view.Gravity.CENTER);
            return tv;
        }
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        // Nada específico a inicializar
    }
}
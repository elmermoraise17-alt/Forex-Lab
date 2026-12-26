package com.forexlab.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.forexlab.R;
import com.forexlab.data.source.DatabaseHelper;
import com.forexlab.data.repository.TradeRepository;
import com.forexlab.ui.adapters.TradeAdapter;

/**
 * Fragmento de Histórico.
 * Exibe a lista de operações fechadas (histórico).
 */
public class HistoryFragment extends BaseFragment<Object> {

    private RecyclerView rvHistory;
    private TradeAdapter tradeAdapter;

    @Override
    protected Object createPresenter() {
        return null;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        DatabaseHelper dbHelper = new DatabaseHelper(requireContext());
        TradeRepository tradeRepository = new TradeRepository(dbHelper);

        rvHistory = view.findViewById(R.id.rv_history);
        rvHistory.setLayoutManager(new LinearLayoutManager(requireContext()));

        tradeAdapter = new TradeAdapter(requireContext(), tradeRepository.getClosedTrades());
        rvHistory.setAdapter(tradeAdapter);

        return view;
    }

    @Override
    public void onViewCreated() {
        // Nada específico a inicializar
    }
}
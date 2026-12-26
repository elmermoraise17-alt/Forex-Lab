package com.forexlab.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.forexlab.R;
import com.forexlab.data.source.DatabaseHelper;
import com.forexlab.data.source.TradeDao;
import com.forexlab.data.repository.AccountRepository;
import com.forexlab.data.repository.TradeRepository;
import com.forexlab.domain.entities.Trade;
import com.forexlab.ui.adapters.TradeAdapter;
import com.forexlab.util.RiskManager;

import java.util.List;

/**
 * Fragmento de Histórico.
 * Exibe operações fechadas (histórico) e permite fechar operações abertas,
 * atualizando o saldo da conta com o lucro/prejuízo realizado.
 */
public class HistoryFragment extends BaseFragment<Object> {

    private RecyclerView rvHistory;
    private TradeAdapter tradeAdapter;
    private LinearLayout llOpenTradesContainer;

    private TradeRepository tradeRepository;
    private AccountRepository accountRepository;
    private RiskManager riskManager;

    @Override
    protected Object createPresenter() {
        return null;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        DatabaseHelper dbHelper = new DatabaseHelper(requireContext());
        accountRepository = new AccountRepository(dbHelper);
        tradeRepository = new TradeRepository(dbHelper, accountRepository);
        riskManager = new RiskManager();

        accountRepository.initialize();

        rvHistory = view.findViewById(R.id.rv_history);
        rvHistory.setLayoutManager(new LinearLayoutManager(requireContext()));

        tradeAdapter = new TradeAdapter(requireContext(), tradeRepository.getClosedTrades());
        rvHistory.setAdapter(tradeAdapter);

        // Container para trades abertas (será adicionado ao final do layout do fragment)
        llOpenTradesContainer = new LinearLayout(requireContext());
        llOpenTradesContainer.setOrientation(LinearLayout.VERTICAL);
        llOpenTradesContainer.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        // Carregar trades abertas
        loadOpenTrades(view);

        return view;
    }

    @Override
    public void onViewCreated() {
        // Nada específico a inicializar
    }

    /**
     * Carrega e exibe as operações abertas com opção de fechar cada uma.
     */
    private void loadOpenTrades(View rootView) {
        List<TradeDao.OpenTrade> openTrades = tradeRepository.getOpenTrades();
        if (openTrades.isEmpty()) {
            return;
        }

        // Encontrar o ViewGroup pai do rootView para inserir a seção abaixo do RecyclerView
        ViewGroup parent = (ViewGroup) rootView.getParent();
        if (parent == null) {
            return;
        }

        // Título da seção
        TextView tvOpenTitle = new TextView(requireContext());
        tvOpenTitle.setText("Operações Abertas");
        tvOpenTitle.setTextSize(18);
        tvOpenTitle.setTextColor(requireContext().getResources().getColor(com.forexlab.R.color.text_primary));
        tvOpenTitle.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        tvOpenTitle.setPadding(0, 24, 0, 8);

        int index = parent.indexOfChild(rootView);
        if (index >= 0) {
            parent.addView(tvOpenTitle, index + 1);
            parent.addView(llOpenTradesContainer, index + 2);
        }

        for (TradeDao.OpenTrade ot : openTrades) {
            addOpenTradeRow(ot);
        }
    }

    /**
     * Adiciona uma linha de operação aberta com campo de preço de saída e botão de fechar.
     */
    private void addOpenTradeRow(final TradeDao.OpenTrade ot) {
        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.VERTICAL);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        row.setPadding(0, 0, 0, 16);

        String typeStr = ot.type != null ? ot.type : "?";
        TextView tvSummary = new TextView(requireContext());
        tvSummary.setText(String.format("%s %s | Entrada: %.5f | Volume: %.4f",
                ot.symbol, typeStr, ot.entryPrice, ot.volume));
        tvSummary.setTextSize(14);
        tvSummary.setTextColor(requireContext().getResources().getColor(com.forexlab.R.color.text_primary));
        tvSummary.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        LinearLayout inputRow = new LinearLayout(requireContext());
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        inputRow.setPadding(0, 8, 0, 8);

        TextView tvExitLabel = new TextView(requireContext());
        tvExitLabel.setText("Preço saída:");
        tvExitLabel.setTextSize(14);
        tvExitLabel.setTextColor(requireContext().getResources().getColor(com.forexlab.R.color.text_secondary));

        EditText etExitPrice = new EditText(requireContext());
        etExitPrice.setHint("0.00000");
        etExitPrice.setTextSize(14);
        etExitPrice.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etExitPrice.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        etExitPrice.setPadding(8, 8, 8, 8);
        etExitPrice.setBackgroundColor(requireContext().getResources().getColor(com.forexlab.R.color.surface));

        Button btnClose = new Button(requireContext());
        btnClose.setText("Fechar");
        btnClose.setTextSize(12);

        inputRow.addView(tvExitLabel);
        inputRow.addView(etExitPrice);
        inputRow.addView(btnClose);

        row.addView(tvSummary);
        row.addView(inputRow);

        llOpenTradesContainer.addView(row);

        btnClose.setOnClickListener(v -> {
            String exitPriceStr = etExitPrice.getText().toString().trim();
            if (exitPriceStr.isEmpty()) {
                Toast.makeText(requireContext(), "Informe o preço de saída", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                double exitPrice = Double.parseDouble(exitPriceStr);

                Trade t = new Trade();
                t.setSymbol(ot.symbol);
                t.setType("BUY".equals(typeStr) ? Trade.Type.BUY : Trade.Type.SELL);
                t.setEntryPrice(ot.entryPrice);
                t.setVolume(ot.volume);

                double profit = riskManager.calculateProfit(t, exitPrice);

                boolean success = tradeRepository.closeTradeWithAccountUpdate(ot.id, exitPrice, profit);
                if (success) {
                    Toast.makeText(requireContext(),
                            String.format("Operação fechada. Lucro/Prejuízo: %.2f", profit),
                            Toast.LENGTH_SHORT).show();
                    // Recarregar activity para atualizar listas
                    requireActivity().recreate();
                } else {
                    Toast.makeText(requireContext(), "Erro ao fechar operação", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(requireContext(), "Preço de saída inválido", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

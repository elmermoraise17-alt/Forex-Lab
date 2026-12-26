package com.forexlab.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import com.forexlab.R;
import com.forexlab.data.source.DatabaseHelper;
import com.forexlab.data.repository.AccountRepository;
import com.forexlab.data.repository.MarketRepository;
import com.forexlab.data.repository.TradeRepository;
import com.forexlab.data.source.MarketDao;
import com.forexlab.util.RiskManager;

/**
 * Fragmento de Operação.
 * Permite abrir uma operação virtual simulada com BUY/SELL, preço de entrada, volume, SL e TP.
 * Integra o {@link RiskManager} para validar regras de gestão de risco antes de abrir a operação.
 */
public class TradeFragment extends BaseFragment<Object> {

    private Spinner spSymbol;
    private RadioGroup rgTradeType;
    private EditText etEntryPrice;
    private EditText etVolume;
    private EditText etStopLoss;
    private EditText etTakeProfit;
    private Button btnOpenTrade;

    private TradeRepository tradeRepository;
    private MarketRepository marketRepository;
    private AccountRepository accountRepository;
    private RiskManager riskManager;

    @Override
    protected Object createPresenter() {
        return null;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_trade, container, false);

        DatabaseHelper dbHelper = new DatabaseHelper(requireContext());
        tradeRepository = new TradeRepository(dbHelper);
        marketRepository = new MarketRepository(dbHelper);
        accountRepository = new AccountRepository(dbHelper);
        riskManager = new RiskManager();

        marketRepository.initializeDefaultSymbols();
        accountRepository.initialize();

        spSymbol = view.findViewById(R.id.sp_trade_symbol);
        rgTradeType = view.findViewById(R.id.rg_trade_type);
        etEntryPrice = view.findViewById(R.id.et_trade_entry_price);
        etVolume = view.findViewById(R.id.et_trade_volume);
        etStopLoss = view.findViewById(R.id.et_trade_stop_loss);
        etTakeProfit = view.findViewById(R.id.et_trade_take_profit);
        btnOpenTrade = view.findViewById(R.id.btn_open_trade);

        // Preencher spinner de símbolos
        java.util.List<MarketDao.MarketSymbol> symbols = marketRepository.getActiveSymbols();
        String[] symbolNames = new String[symbols.size()];
        for (int i = 0; i < symbols.size(); i++) {
            symbolNames[i] = symbols.get(i).symbol;
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, symbolNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSymbol.setAdapter(adapter);

        // Selecionar BUY por padrão
        ((RadioButton) view.findViewById(R.id.rb_trade_buy)).setChecked(true);

        btnOpenTrade.setOnClickListener(v -> openTrade());

        return view;
    }

    @Override
    public void onViewCreated() {
        // Nada específico a inicializar
    }

    private void openTrade() {
        String symbol = spSymbol.getSelectedItem() != null ? spSymbol.getSelectedItem().toString() : "";
        int radioId = rgTradeType.getCheckedRadioButtonId();
        String type = radioId == R.id.rb_trade_buy ? "BUY" : "SELL";

        String entryPriceStr = etEntryPrice.getText().toString().trim();
        String volumeStr = etVolume.getText().toString().trim();
        String stopLossStr = etStopLoss.getText().toString().trim();
        String takeProfitStr = etTakeProfit.getText().toString().trim();

        if (symbol.isEmpty() || entryPriceStr.isEmpty() || volumeStr.isEmpty()
                || stopLossStr.isEmpty() || takeProfitStr.isEmpty()) {
            Toast.makeText(requireContext(), "Preencha todos os campos", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double entryPrice = Double.parseDouble(entryPriceStr);
            double volume = Double.parseDouble(volumeStr);
            Double stopLoss = Double.parseDouble(stopLossStr);
            Double takeProfit = Double.parseDouble(takeProfitStr);

            double balance = accountRepository.getBalance();

            // --- Validação de tamanho de posição (risco) ---
            RiskManager.PositionSizeResult pos = riskManager.calculatePositionSize(
                    balance, 1.0, entryPrice, stopLoss);
            if (!pos.valid) {
                Toast.makeText(requireContext(), "Risco inválido: " + pos.error, Toast.LENGTH_LONG).show();
                return;
            }

            // --- Validação de Risk/Reward mínimo (1:2) ---
            RiskManager.ValidationResult rr = riskManager.validateRiskReward(
                    entryPrice, stopLoss, takeProfit, type);
            if (!rr.allowed) {
                Toast.makeText(requireContext(), rr.reason, Toast.LENGTH_LONG).show();
                return;
            }

            // --- Validação de perdas diárias e drawdown ---
            RiskManager.ValidationResult canOpen = riskManager.canOpenTrade(0.0, 0);
            if (!canOpen.allowed) {
                Toast.makeText(requireContext(), canOpen.reason, Toast.LENGTH_LONG).show();
                return;
            }

            double riskAmount = pos.riskAmount;
            double riskPercent = pos.riskPercent;

            long tradeId = tradeRepository.openTrade(
                    symbol, type, entryPrice, volume,
                    stopLoss, takeProfit, riskAmount, riskPercent);

            if (tradeId > 0) {
                Toast.makeText(requireContext(),
                        "Operação aberta (simulada): " + symbol + " | Risco: " + String.format("%.2f", riskAmount),
                        Toast.LENGTH_SHORT).show();
                etEntryPrice.setText("");
                etVolume.setText("");
                etStopLoss.setText("");
                etTakeProfit.setText("");
            } else {
                Toast.makeText(requireContext(), "Erro ao abrir operação", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Valores inválidos", Toast.LENGTH_SHORT).show();
        }
    }
}

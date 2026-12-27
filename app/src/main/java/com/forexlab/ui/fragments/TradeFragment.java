package com.forexlab.ui.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.forexlab.R;
import com.forexlab.data.source.DatabaseHelper;
import com.forexlab.data.repository.AccountRepository;
import com.forexlab.data.repository.MarketRepository;
import com.forexlab.data.repository.TradeRepository;
import com.forexlab.data.source.MarketDao;
import com.forexlab.ui.fragments.base.BaseFragment;
import com.forexlab.util.RiskManager;

/**
 * Fragmento de Operação.
 * Permite abrir uma operação virtual simulada com BUY/SELL, preço de entrada, volume, SL e TP.
 * Integra o {@link RiskManager} para validar regras de gestão de risco antes de abrir a operação.
 * Exibe em tempo real o cálculo de tamanho de posição (Position Size Calculator).
 */
public class TradeFragment extends BaseFragment<Object> {

    private Spinner spSymbol;
    private RadioGroup rgTradeType;
    private EditText etEntryPrice;
    private EditText etVolume;
    private EditText etStopLoss;
    private EditText etTakeProfit;
    private Button btnOpenTrade;

    private TextView tvCalcRiskAmount;
    private TextView tvCalcVolume;
    private TextView tvCalcStopDistance;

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
        try {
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

            tvCalcRiskAmount = view.findViewById(R.id.tv_calc_risk_amount);
            tvCalcVolume = view.findViewById(R.id.tv_calc_volume);
            tvCalcStopDistance = view.findViewById(R.id.tv_calc_stop_distance);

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

        // Text watchers para recalcular posição em tempo real
        TextWatcher calcWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                updatePositionCalc();
            }
            @Override public void afterTextChanged(Editable s) {}
        };
        etEntryPrice.addTextChangedListener(calcWatcher);
        etStopLoss.addTextChangedListener(calcWatcher);

        return view;
        } catch (Exception e) {
            android.widget.TextView tv = new android.widget.TextView(requireContext());
            tv.setText("Erro ao carregar Operação: " + e.getMessage());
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

    /**
     * Recalcula e exibe o tamanho de posição com base nos campos preenchidos.
     */
    private void updatePositionCalc() {
        String entryPriceStr = etEntryPrice.getText().toString().trim();
        String stopLossStr = etStopLoss.getText().toString().trim();

        if (entryPriceStr.isEmpty() || stopLossStr.isEmpty()) {
            tvCalcRiskAmount.setText("Risco: --");
            tvCalcVolume.setText("Volume sugerido: --");
            tvCalcStopDistance.setText("Distância SL: --");
            return;
        }

        try {
            double entryPrice = Double.parseDouble(entryPriceStr);
            double stopLoss = Double.parseDouble(stopLossStr);
            double balance = accountRepository.getBalance();

            RiskManager.PositionSizeResult pos = riskManager.calculatePositionSize(
                    balance, 1.0, entryPrice, stopLoss);

            if (pos.valid) {
                tvCalcRiskAmount.setText(String.format("Risco: %.2f (1%% do saldo)", pos.riskAmount));
                tvCalcVolume.setText(String.format("Volume sugerido: %.4f lotes", pos.volume));
                tvCalcStopDistance.setText(String.format("Distância SL: %.5f", pos.stopLossDistance));
                tvCalcRiskAmount.setTextColor(requireContext().getResources().getColor(com.forexlab.R.color.success));
            } else {
                tvCalcRiskAmount.setText("Risco: inválido (" + pos.error + ")");
                tvCalcVolume.setText("Volume sugerido: --");
                tvCalcStopDistance.setText("Distância SL: --");
                tvCalcRiskAmount.setTextColor(requireContext().getResources().getColor(com.forexlab.R.color.danger));
            }
        } catch (NumberFormatException e) {
            tvCalcRiskAmount.setText("Risco: --");
            tvCalcVolume.setText("Volume sugerido: --");
            tvCalcStopDistance.setText("Distância SL: --");
        }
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
                tvCalcRiskAmount.setText("Risco: --");
                tvCalcVolume.setText("Volume sugerido: --");
                tvCalcStopDistance.setText("Distância SL: --");
            } else {
                Toast.makeText(requireContext(), "Erro ao abrir operação", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Valores inválidos", Toast.LENGTH_SHORT).show();
        }
    }
}

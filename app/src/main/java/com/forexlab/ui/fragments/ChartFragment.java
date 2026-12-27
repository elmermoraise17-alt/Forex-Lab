package com.forexlab.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.forexlab.R;
import com.forexlab.data.source.DatabaseHelper;
import com.forexlab.data.source.MarketDao;
import com.forexlab.domain.entities.Candlestick;
import com.forexlab.ui.fragments.base.BaseFragment;
import com.forexlab.ui.views.CandlestickView;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragmento de Gráfico.
 * Exibe um gráfico de candlestick com dados simulados.
 * A View CandlestickView renderiza cada vela com corpo e pavios.
 */
public class ChartFragment extends BaseFragment<Object> {

    private CandlestickView chartView;
    private TextView tvInfo;

    @Override
    protected Object createPresenter() {
        return null;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        try {
            // Usar um LinearLayout vertical para conter o título e a view do gráfico
            LinearLayout root = new LinearLayout(requireContext());
            root.setOrientation(LinearLayout.VERTICAL);
            root.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.MATCH_PARENT));
            root.setPadding(16, 16, 16, 16);

            TextView tvTitle = new TextView(requireContext());
            tvTitle.setText("Gráfico de Candlestick");
            tvTitle.setTextSize(24);
            tvTitle.setTypeface(android.graphics.Typeface.defaultFromStyle(android.graphics.Typeface.BOLD));
            tvTitle.setTextColor(requireContext().getResources().getColor(com.forexlab.R.color.text_primary));
            tvTitle.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            tvTitle.setPadding(0, 0, 0, 16);

            chartView = new CandlestickView(requireContext());
            chartView.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    0, 1f)); // preenche o espaço restante

            tvInfo = new TextView(requireContext());
            tvInfo.setText("Dados simulados - EUR/USD M5");
            tvInfo.setTextSize(12);
            tvInfo.setTextColor(requireContext().getResources().getColor(com.forexlab.R.color.text_secondary));
            tvInfo.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            tvInfo.setPadding(0, 8, 0, 0);

            root.addView(tvTitle);
            root.addView(chartView);
            root.addView(tvInfo);

            // Carregar dados simulados
            loadSimulatedData();

            return root;
        } catch (Exception e) {
            android.widget.TextView tv = new android.widget.TextView(requireContext());
            tv.setText("Erro ao carregar Gráfico: " + e.getMessage());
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
     * Carrega dados simulados de candles para exibição no gráfico.
     * Gera uma série de velas com preços aleatórios baseados em EUR/USD.
     */
    private void loadSimulatedData() {
        List<Candlestick> candles = new ArrayList<>();

        double price = 1.0850;
        long now = System.currentTimeMillis();
        long timeframeMs = 5 * 60 * 1000; // M5 = 5 minutos

        for (int i = 0; i < 50; i++) {
            long openTime = now - (long) (49 - i) * timeframeMs;

            double open = price;
            double close = open + (Math.random() - 0.5) * 0.0020; // variação de ±0.0010
            double high = Math.max(open, close) + Math.random() * 0.0010;
            double low = Math.min(open, close) - Math.random() * 0.0010;
            double volume = 100 + Math.random() * 900;

            Candlestick c = new Candlestick("EUR/USD", "M5", openTime,
                    open, high, low, close, volume);
            candles.add(c);

            price = close; // o open da próxima vela é o close da anterior
        }

        chartView.setCandles(candles);

        // Também salvar no banco de dados se disponível
        saveCandlesToDb(candles);
    }

    /**
     * Salva os candles simulados no banco de dados local.
     */
    private void saveCandlesToDb(List<Candlestick> candles) {
        try {
            DatabaseHelper dbHelper = new DatabaseHelper(requireContext());
            android.database.sqlite.SQLiteDatabase db = dbHelper.getWritableDatabase();

            for (Candlestick c : candles) {
                android.content.ContentValues values = new android.content.ContentValues();
                values.put("symbol", c.getSymbol());
                values.put("timeframe", c.getTimeframe());
                values.put("open_time", c.getOpenTime());
                values.put("open_price", c.getOpenPrice());
                values.put("high_price", c.getHighPrice());
                values.put("low_price", c.getLowPrice());
                values.put("close_price", c.getClosePrice());
                values.put("volume", c.getVolume());
                db.insertWithOnConflict("candles", null, values,
                        android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE);
            }
            db.close();
        } catch (Exception e) {
            // Ignorar erros de BD em dados simulados
        }
    }
}

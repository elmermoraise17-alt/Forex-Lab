package com.forexlab.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;
import android.widget.TextView;

import com.forexlab.R;
import com.forexlab.ui.fragments.base.BaseFragment;

/**
 * Fragmento de Definições.
 * Permite configurar o percentual de risco por operação e exibe as regras de trading.
 */
public class SettingsFragment extends BaseFragment<Object> {

    private SeekBar sbRiskPercent;
    private TextView tvRiskValue;

    @Override
    protected Object createPresenter() {
        return null;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        try {
            View view = inflater.inflate(R.layout.fragment_settings, container, false);

            sbRiskPercent = view.findViewById(R.id.sb_risk_percent);
            tvRiskValue = view.findViewById(R.id.tv_risk_value);

            // SeekBar de 0 a 20, representa 0.0% a 2.0% (dividido por 10)
            sbRiskPercent.setProgress(15); // 1.5% por padrão
            tvRiskValue.setText("1.5%");

            sbRiskPercent.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    double riskPercent = progress / 10.0;
                    tvRiskValue.setText(String.format("%.1f%%", riskPercent));
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {
                    // Nada
                }

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {
                    // Nada
                }
            });

            return view;
        } catch (Exception e) {
            android.widget.TextView tv = new android.widget.TextView(requireContext());
            tv.setText("Erro ao carregar Definições: " + e.getMessage());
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
package com.forexlab.ui.activities;

import android.os.Bundle;
import android.util.Log;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.forexlab.R;
import com.forexlab.ui.fragments.ChartFragment;
import com.forexlab.ui.fragments.DashboardFragment;
import com.forexlab.ui.fragments.HistoryFragment;
import com.forexlab.ui.fragments.MarketsFragment;
import com.forexlab.ui.fragments.PerformanceFragment;
import com.forexlab.ui.fragments.SettingsFragment;
import com.forexlab.ui.fragments.TradeFragment;
import com.forexlab.ui.views.interfaces.MainView;

/**
 * Atividade principal do ForexLab.
 * Gerencia o container de fragmentos e a navegação inferior (BottomNavigation).
 */
public class MainActivity extends AppCompatActivity implements MainView {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        try {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_main);

            bottomNav = findViewById(R.id.bottom_nav);

            // Seleciona Dashboard por padrão
            if (savedInstanceState == null) {
                bottomNav.setSelectedItemId(R.id.nav_dashboard);
                loadFragment(new DashboardFragment(), false);
            }

            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_dashboard) {
                    loadFragment(new DashboardFragment(), true);
                    return true;
                } else if (id == R.id.nav_markets) {
                    loadFragment(new MarketsFragment(), true);
                    return true;
                } else if (id == R.id.nav_chart) {
                    loadFragment(new ChartFragment(), true);
                    return true;
                } else if (id == R.id.nav_trade) {
                    loadFragment(new TradeFragment(), true);
                    return true;
                } else if (id == R.id.nav_history) {
                    loadFragment(new HistoryFragment(), true);
                    return true;
                } else if (id == R.id.nav_settings) {
                    loadFragment(new SettingsFragment(), true);
                    return true;
                } else if (id == R.id.nav_performance) {
                    loadFragment(new PerformanceFragment(), true);
                    return true;
                }
                return false;
            });
        } catch (Exception e) {
            // Registar exceção completa com stack trace para diagnóstico
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            String stackTrace = sw.toString();

            // Log.e com stack trace completo (visível no Logcat)
            Log.e("ForexLabCrash", "Erro durante inicialização", e);

            // Guardar diagnóstico num ficheiro acessível ao utilizador
            try {
                java.io.File crashFile = new java.io.File(getFilesDir(), "crash_diagnostic.txt");
                FileWriter fw = new FileWriter(crashFile);
                fw.write("=== FOREXLAB CRASH DIAGNOSTIC ===\n");
                fw.write("Exception: " + e.getClass().getName() + "\n");
                fw.write("Message: " + e.getMessage() + "\n");
                fw.write("Cause: " + (e.getCause() != null ? e.getCause().getClass().getName() : "none") + "\n");
                if (e.getCause() != null) {
                    fw.write("Cause Message: " + e.getCause().getMessage() + "\n");
                }
                fw.write("\n--- FULL STACK TRACE ---\n");
                fw.write(stackTrace);
                fw.write("\n--- CHAINED CAUSES ---\n");
                Throwable cause = e.getCause();
                int depth = 1;
                while (cause != null && depth < 10) {
                    fw.write("Caused by #" + depth + ": " + cause.getClass().getName() + "\n");
                    fw.write("  Message: " + cause.getMessage() + "\n");
                    StringWriter csw = new StringWriter();
                    PrintWriter cpw = new PrintWriter(csw);
                    cause.printStackTrace(cpw);
                    fw.write(csw.toString());
                    fw.write("\n");
                    cause = cause.getCause();
                    depth++;
                }
                fw.close();
            } catch (IOException ioErr) {
                Log.e("ForexLabCrash", "Não foi possível escrever ficheiro de diagnóstico", ioErr);
            }

            // Mostrar erro em tela com mensagem completa
            android.widget.TextView tv = new android.widget.TextView(this);
            StringBuilder displayMsg = new StringBuilder();
            displayMsg.append("Erro ao iniciar ForexLab\n");
            displayMsg.append("=======================\n");
            displayMsg.append("Exception: ").append(e.getClass().getName()).append("\n");
            displayMsg.append("Message: ").append(e.getMessage()).append("\n");
            if (e.getCause() != null) {
                displayMsg.append("\nCaused by: ").append(e.getCause().getClass().getName()).append("\n");
                displayMsg.append("  ").append(e.getCause().getMessage()).append("\n");
            }
            displayMsg.append("\nStack trace salvo em: crash_diagnostic.txt");
            tv.setText(displayMsg.toString());
            tv.setTextSize(14);
            tv.setTextColor(android.graphics.Color.RED);
            tv.setGravity(android.view.Gravity.CENTER);
            tv.setPadding(24, 24, 24, 24);
            setContentView(tv);
        }
    }

    /**
     * Carrega um fragmento no container principal.
     *
     * @param fragment      instância do fragmento a ser exibido
     * @param addToBackStack se deve adicionar à pilha de retorno
     */
    private void loadFragment(Fragment fragment, boolean addToBackStack) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        if (addToBackStack) {
            transaction.addToBackStack(null);
        }
        transaction.commit();
    }

    // --- Implementação da interface MainView ---

    @Override
    public void navigateToDashboard() {
        bottomNav.setSelectedItemId(R.id.nav_dashboard);
        loadFragment(new DashboardFragment(), true);
    }

    @Override
    public void navigateToMarkets() {
        bottomNav.setSelectedItemId(R.id.nav_markets);
        loadFragment(new MarketsFragment(), true);
    }

    @Override
    public void navigateToChart() {
        bottomNav.setSelectedItemId(R.id.nav_chart);
        loadFragment(new ChartFragment(), true);
    }

    @Override
    public void navigateToTrade() {
        bottomNav.setSelectedItemId(R.id.nav_trade);
        loadFragment(new TradeFragment(), true);
    }

    @Override
    public void navigateToHistory() {
        bottomNav.setSelectedItemId(R.id.nav_history);
        loadFragment(new HistoryFragment(), true);
    }

    @Override
    public void navigateToSettings() {
        bottomNav.setSelectedItemId(R.id.nav_settings);
        loadFragment(new SettingsFragment(), true);
    }

    @Override
    public void navigateToPerformance() {
        bottomNav.setSelectedItemId(R.id.nav_performance);
        loadFragment(new PerformanceFragment(), true);
    }

    @Override
    public void setSelectedNavigationItem(int itemId) {
        bottomNav.setSelectedItemId(itemId);
    }

    // Métodos da BaseView (não utilizados ativamente nesta tela)
    @Override
    public void onViewCreated() {
        // Nenhuma ação necessária
    }

    @Override
    public void onViewDestroyed() {
        // Nenhuma ação necessária
    }

    @Override
    public void showLoading(boolean loading) {
        // Nenhuma ação necessária
    }

    @Override
    public void showError(String message) {
        // Nenhuma ação necessária
    }

    @Override
    public void showSuccess(String message) {
        // Nenhuma ação necessária
    }
}

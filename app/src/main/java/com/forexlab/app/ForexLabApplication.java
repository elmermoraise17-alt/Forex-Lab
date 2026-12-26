package com.forexlab.app;

import android.app.Application;

/**
 * Classe de inicialização da aplicação ForexLab.
 * Serve como ponto central para injeção manual de dependências
 * e estado global da aplicação.
 */
public class ForexLabApplication extends Application {

    private static ForexLabApplication instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
    }

    public static ForexLabApplication getInstance() {
        return instance;
    }
}
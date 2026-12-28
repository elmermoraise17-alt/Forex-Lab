# ForexLab

Aplicação Android nativa de pesquisa financeira e simulação de trading (Forex, Ações, Cripto).
**Apenas simulação — nenhuma ordem real é enviada.**

## Segurança ⚠️

Este repositório segue boas práticas de segurança:

- **Nunca commite chaves API, tokens ou passwords** no repositório.
- O ficheiro `.env` está no `.gitignore` e **não será enviado para o GitHub**.
- Copie `.env.example` para `.env` e preencha com os seus valores locais.
- Revogue e substitua imediatamente qualquer credencial que tenha sido exposta acidentalmente.

## Funcionalidades

1. **Dashboard** — Saldo, equity, drawdown e estatísticas rápidas do dia
2. **Mercados** — Lista de símbolos disponíveis (Forex, Ações, etc.)
3. **Gráfico** — Visualização de candlestick com dados simulados
4. **Operação** — Abertura de trades simuladas com gestão de risco integrada
5. **Histórico** — Listagem de trades fechadas e fechamento de trades abertas
6. **Performance** — Estatísticas de desempenho (win rate, profit factor, drawdown, etc.)
7. **Definições** — Configuração de risco por operação e exibição das regras de trading

## Regras de Trading (Simulação)

- Risco por operação: 1% a 2% do saldo
- Risk/Reward mínimo: 1:2
- Máximo de 2 perdas por dia
- Após 2% de drawdown, o risco é reduzido para 0.5%

## Tecnologia

- Native Android (Java)
- XML Layouts
- SQLite (banco de dados local)
- Arquitetura MVP (Model-View-Presenter)
- API mínima: Android 11 (API 30)
- API alvo: Android 14 (API 34)

## Instalação e Execução

### Pré-requisitos

- Android SDK (API 30+)
- Java JDK 8+
- Gradle 8.4.0
- (Opcional) Chave da Alpha Vantage para dados de mercado reais

### Configuração de API Keys (Alpha Vantage)

1. Obtenha uma chave gratuita em: https://www.alphavantage.co/support/#api-key
2. Copie o ficheiro de exemplo:
   ```bash
   cp .env.example .env
   ```
3. Edite o ficheiro `.env` e preencha `ALPHA_VANTAGE_API_KEY` com a sua chave.
4. O ficheiro `.env` está protegido pelo `.gitignore` e nunca será enviado para o GitHub.

### Build

```bash
cd ForexLab
./gradlew assembleDebug
```

O APK será gerado em `app/build/outputs/apk/debug/`.

### Execução em Dispositivo/Emulador

```bash
./gradlew installDebug
```

### Atualização para o GitHub (comando seguro)

Use o comando `forex-update` para preparar, commitar e enviar alterações de forma segura:

```bash
forex-update
```

Este comando verifica ficheiros sensíveis antes de publicar e nunca envia credenciais.

### Testes Unitários (Java Puro)

Os testes do `RiskManager` podem ser executados sem o Android SDK:

```bash
javac -d out test/java/com/forexlab/util/RiskManagerTest.java \
      app/src/main/java/com/forexlab/util/Constants.java \
      app/src/main/java/com/forexlab/util/RiskManager.java \
      app/src/main/java/com/forexlab/domain/entities/Trade.java \
      app/src/main/java/com/forexlab/domain/entities/BaseEntity.java \
      app/src/main/java/com/forexlab/domain/entities/Account.java

java -cp out com.forexlab.util.RiskManagerTest
```

## Estrutura do Projeto

```
app/src/main/java/com/forexlab/
├── app/                    ForexLabApplication (classe Application)
├── analysis/               SMCAnalyzer (análise SMC/ICT)
├── backtest/               BacktestEngine, BacktestResult, PerformanceStatistics
├── data/
│   ├── repository/         AccountRepository, TradeRepository, MarketRepository
│   └── source/             DatabaseHelper, AccountDao, TradeDao, MarketDao
├── domain/entities/        Account, Trade, Candlestick, OrderBlock, FairValueGap, MarketStructureEvent, BaseEntity
├── ui/
│   ├── activities/         MainActivity
│   ├── adapters/           SymbolAdapter, TradeAdapter
│   ├── fragments/          Dashboard, Markets, Chart, Trade, History, Settings, Performance
│   ├── views/              CandlestickView
│   └── views/interfaces/   BaseView, DashboardView, MainView
└── util/                   Constants, RiskManager
```

## Banco de Dados (SQLite)

Tabelas:
- `account` — saldo, equity, margem utilizada
- `trades` — operações virtuais (abertas e fechadas)
- `daily_stats` — estatísticas diárias
- `market_symbols` — símbolos de mercado disponíveis
- `candles` — dados de candlestick (ohlcv)

## Licença

Simulação educacional — não é uma plataforma de trading real.

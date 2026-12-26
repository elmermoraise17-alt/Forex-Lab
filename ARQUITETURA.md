# Arquitetura do ForexLab

## Visão Geral

O ForexLab segue o padrão **MVP (Model-View-Presenter)** para separar claramente a lógica de negócio da interface do usuário. A aplicação é nativa Android (Java + XML) com banco de dados SQLite local.

## Camadas

### 1. Camada de Domínio (`domain/entities/`)

Entidades puras de negócio, sem dependências do Android:

| Entidade | Responsabilidade |
|----------|-----------------|
| `BaseEntity` | ID e timestamps de criação/atualização |
| `Account` | Conta virtual (saldo, equity, margem, drawdown) |
| `Trade` | Operação virtual (entrada, saída, SL, TP, lucro, status) |
| `Candlestick` | Vela de preço (OHLCV) com métodos de análise (bullish/bearish, corpo, pavios) |
| `OrderBlock` | Bloco de ordem SMC/ICT (zona de preço, tipo, status) |
| `FairValueGap` | Desequilíbrio de preço SMC/ICT (gap, tipo, status) |
| `MarketStructureEvent` | Evento de estrutura (BOS, ChoCh) |

### 2. Camada de Análise SMC/ICT (`analysis/`)

| Classe | Responsabilidade |
|--------|-----------------|
| `SMCAnalyzer` | Detecta Order Blocks, Fair Value Gaps, BOS e ChoCh a partir de uma lista de candles |
| `SMCAnalyzer.SMCResult` | Resultado consolidado da análise |

### 3. Camada de Backtest (`backtest/`)

| Classe | Responsabilidade |
|--------|-----------------|
| `BacktestEngine` | Simula execução de estratégia sobre dados históricos |
| `BacktestTrade` | Operação simulada no backtest |
| `BacktestResult` | Métricas de desempenho (win rate, profit factor, drawdown, expectancy) |
| `PerformanceStatistics` | Classificação qualitativa e recomendação de estratégia |

### 4. Camada de Dados (`data/`)

#### Subcamada Source (DAO)

| Classe | Tabela | Responsabilidade |
|--------|--------|-----------------|
| `DatabaseHelper` | Todas | SQLiteOpenHelper, criação e migração de tabelas |
| `AccountDao` | `account` | CRUD da conta virtual |
| `TradeDao` | `trades` | CRUD de operações (abrir, fechar, cancelar, consultar) |
| `MarketDao` | `market_symbols`, `candles` | CRUD de símbolos e candles |

#### Subcamada Repository

| Classe | Responsabilidade |
|--------|-----------------|
| `AccountRepository` | Regras de negócio da conta (saldo, equity, drawdown) |
| `TradeRepository` | Regras de negócio de operações (abrir, fechar, atualizar conta) |
| `MarketRepository` | Regras de negócio de símbolos de mercado |

### 5. Camada de Utilitários (`util/`)

| Classe | Responsabilidade |
|--------|-----------------|
| `Constants` | Constantes de negócio (risco 1-2%, RR 1:2, max 2 perdas/dia, drawdown 2%) |
| `RiskManager` | Cálculo de posição, validação RR, drawdown, lucro/prejuízo |

### 6. Camada de UI (`ui/`)

#### Activities

| Classe | Responsabilidade |
|--------|-----------------|
| `MainActivity` | Container principal com BottomNavigation e troca de fragmentos |

#### Fragments

| Classe | Presenter | Responsabilidade |
|--------|-----------|-----------------|
| `DashboardFragment` | `DashboardPresenter` | Exibir saldo, equity, drawdown, estatísticas do dia |
| `MarketsFragment` | — | Listar símbolos de mercado |
| `ChartFragment` | — | Exibir gráfico de candlestick |
| `TradeFragment` | — | Abrir operações com Position Size Calculator |
| `HistoryFragment` | — | Listar trades fechadas, fechar trades abertas |
| `SettingsFragment` | — | Configurar risco por operação |
| `PerformanceFragment` | — | Exibir estatísticas de desempenho |

#### Views Personalizadas

| Classe | Responsabilidade |
|--------|-----------------|
| `CandlestickView` | Renderizar candlesticks usando Android Canvas |

#### Interfaces MVP

| Interface | Responsabilidade |
|-----------|-----------------|
| `BaseView` | Ciclo de vida View-Presenter (onViewCreated, onViewDestroyed, showLoading, showError, showSuccess) |
| `DashboardView` | Exibição de saldo, equity, drawdown, trades diárias |
| `MainView` | Navegação entre telas |

### 7. Camada de Aplicação (`app/`)

| Classe | Responsabilidade |
|--------|-----------------|
| `ForexLabApplication` | Classe Application, instância singleton global |

## Fluxo de Dados

```
Usuário → Fragment (View) → Presenter → Repository → DAO → SQLite
                                       ↓
                                 Entidades de Domínio
```

## Regras de Negócio (Constants)

| Constante | Valor | Descrição |
|-----------|-------|-----------|
| `RISK_PERCENT_MIN` | 1.0% | Risco mínimo por operação |
| `RISK_PERCENT_MAX` | 2.0% | Risco máximo por operação |
| `RISK_PERCENT_REDUCED` | 0.5% | Risco reduzido após drawdown ≥ 2% |
| `DRAWDOWN_REDUCE_THRESHOLD` | 2.0% | Limite de drawdown para redução de risco |
| `MAX_DAILY_LOSSES` | 2 | Máximo de perdas por dia |
| `RISK_REWARD_MIN` | 2.0 | Risk/Reward mínimo (1:2) |
| `DEFAULT_INITIAL_BALANCE` | 10000.0 | Saldo inicial da conta virtual |

## Testes

Os testes de unidade são escritos em Java puro (sem dependências Android) e podem ser executados localmente:

```
javac -d out test/java/com/forexlab/util/RiskManagerTest.java \
      app/src/main/java/com/forexlab/util/Constants.java \
      app/src/main/java/com/forexlab/util/RiskManager.java \
      app/src/main/java/com/forexlab/domain/entities/Trade.java \
      app/src/main/java/com/forexlab/domain/entities/BaseEntity.java \
      app/src/main/java/com/forexlab/domain/entities/Account.java

java -cp out com.forexlab.util.RiskManagerTest
```

Resultado: 15 testes aprovados, 0 falhados.

## Banco de Dados SQLite

Localização: `forexlab.db` no diretório interno do aplicativo.

Tabelas criadas automaticamente na primeira execução:
- `account` — 1 registro (saldo, equity, margem)
- `trades` — múltiplos registros (operações abertas/fechadas)
- `daily_stats` — estatísticas agregadas por dia
- `market_symbols` — símbolos pré-carregados (EUR/USD, GBP/USD, USD/JPY, XAU/USD, AAPL)
- `candles` — dados OHLCV para gráficos

## Decisões Arquiteturais

1. **MVP Pattern**: Separação clara entre View (UI), Presenter (lógica de apresentação) e Repository/DAO (dados). Facilita testes e manutenção.

2. **Java Puro para Lógica de Negócio**: Classes como `RiskManager`, `SMCAnalyzer`, `BacktestEngine` e `PerformanceStatistics` são 100% Java puro, sem import do Android. Isso permite execução de testes unitários locais sem emulador.

3. **SQLite Nativo**: Uso do `SQLiteOpenHelper` do Android sem bibliotecas externas (como Room) para reduzir dependências e manter o projeto leve.

4. **View Personalizada**: `CandlestickView` usa `Canvas` do Android para renderização performática de gráficos de candle sem depender de bibliotecas de terceiros.

5. **Simulação Apenas**: Nenhuma integração com corretoras ou APIs de mercado real. Todos os preços são simulados ou definidos pelo usuário.

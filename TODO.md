# TODO - ForexLab

## 🔴 Em execução (Iteração 7)
- [ ] Criar documentação técnica e instruções de instalação
- [ ] Criar checkpoints Git finais

## 🟡 Pendente
- [ ] Verificação final de todas as funcionalidades

## ✅ Concluído
- Estrutura base Android (Gradle, Java 8, minSdk 30, compileSdk 34)
- Arquitetura MVP (Presenter/View/Fragment)
- SQLite com 5 tabelas (account, trades, daily_stats, market_symbols, candles)
- Entidades Account, Trade, BaseEntity, Candlestick, OrderBlock, FairValueGap, MarketStructureEvent
- RiskManager (cálculo posição, RR 1:2, drawdown, perdas diárias)
- UI: Dashboard, Markets, Trade, History, Settings, Chart (candlestick), Performance
- Testes RiskManagerTest (15/15 aprovados)
- SMCAnalyzer: detecção de Order Blocks, FVGs, BOS, ChoCh
- Position Size Calculator integrado na TradeFragment (cálculo em tempo real)
- Equity conectada com trades fechados (atualização de saldo)
- HistoryFragment permite fechar trades abertas
- BacktestEngine: backtesting puro Java com métricas de desempenho
- PerformanceStatistics: classificação e interpretação de métricas
- PerformanceFragment: UI para exibição de estatísticas de desempenho
- Item de navegação "Performance" no BottomNavigation
- Checkpoint Git criado (17291f8)

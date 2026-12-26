# TODO - ForexLab

## 🔴 Em execução (Iteração 5)
- [ ] Implementar backtesting histórico (BacktestEngine puro Java)
- [ ] Integrar backtest na UI

## 🟡 Pendente
- [ ] Implementar performance statistics (métricas de desempenho)
- [ ] Criar documentação e instruções de instalação
- [ ] Criar checkpoints Git

## ✅ Concluído
- Estrutura base Android (Gradle, Java 8, minSdk 30, compileSdk 34)
- Arquitetura MVP (Presenter/View/Fragment)
- SQLite com 5 tabelas (account, trades, daily_stats, market_symbols, candles)
- Entidades Account, Trade, BaseEntity, Candlestick, OrderBlock, FairValueGap, MarketStructureEvent
- RiskManager (cálculo posição, RR 1:2, drawdown, perdas diárias)
- UI: Dashboard, Markets, Trade, History, Settings, Chart (candlestick)
- Testes RiskManagerTest (15/15 aprovados)
- SMCAnalyzer: detecção de Order Blocks, FVGs, BOS, ChoCh (testado com 30 candles)
- Position Size Calculator integrado na TradeFragment (cálculo em tempo real)
- Equity conectada com trades fechados (atualização de saldo)
- HistoryFragment permite fechar trades abertas
- Checkpoint Git criado (d037758)

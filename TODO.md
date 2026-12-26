# TODO - ForexLab

## 🔴 Em execução (Iteração 4)
- [ ] Implementar SMC/ICT analysis básico (Order Blocks, Fair Value Gaps, BOS/ChoCh)
- [ ] Integrar SMC analysis no ChartFragment

## 🟡 Pendente
- [ ] Implementar backtesting histórico
- [ ] Implementar performance statistics
- [ ] Criar documentação e instruções de instalação
- [ ] Criar checkpoints Git

## ✅ Concluído
- Estrutura base Android (Gradle, Java 8, minSdk 30, compileSdk 34)
- Arquitetura MVP (Presenter/View/Fragment)
- SQLite com 5 tabelas (account, trades, daily_stats, market_symbols, candles)
- Entidades Account, Trade, BaseEntity, Candlestick
- RiskManager (cálculo posição, RR 1:2, drawdown, perdas diárias)
- UI: Dashboard, Markets, Trade, History, Settings, Chart (candlestick)
- Testes RiskManagerTest (15/15 aprovados)
- Compilação Java puro (javac) sem erros
- Position Size Calculator integrado na TradeFragment (cálculo em tempo real)
- Equity conectada com trades fechados (atualização de saldo)
- HistoryFragment permite fechar trades abertas
- Checkpoint Git criado (39dd151)

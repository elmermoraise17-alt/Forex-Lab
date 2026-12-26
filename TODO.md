# TODO - ForexLab

## 🔴 Em execução (Iteração 3)
- [ ] Implementar Chart candlestick (ChartFragment + CandlestickView personalizada)
- [ ] Adicionar dados de exemplo de candles no banco de dados

## 🟡 Pendente
- [ ] Implementar SMC/ICT analysis básico
- [ ] Implementar backtesting histórico
- [ ] Implementar performance statistics
- [ ] Criar documentação e instruções de instalação
- [ ] Criar checkpoints Git

## ✅ Concluído
- Estrutura base Android (Gradle, Java 8, minSdk 30, compileSdk 34)
- Arquitetura MVP (Presenter/View/Fragment)
- SQLite com 5 tabelas (account, trades, daily_stats, market_symbols, candles)
- Entidades Account, Trade, BaseEntity
- RiskManager (cálculo posição, RR 1:2, drawdown, perdas diárias)
- UI: Dashboard, Markets, Trade, History, Settings, Chart (placeholder)
- Testes RiskManagerTest (15/15 aprovados)
- Compilação Java puro (javac) sem erros
- Position Size Calculator integrado na TradeFragment (cálculo em tempo real)
- Equity conectada com trades fechados (atualização de saldo)
- HistoryFragment permite fechar trades abertas
- Checkpoint Git criado (f53b58c)

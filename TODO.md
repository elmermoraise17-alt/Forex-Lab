# TODO - ForexLab

## 🔴 Em execução (Iteração 2)
- [ ] Integrar Position Size Calculator na UI (TradeFragment mostrar risco/volume antes de abrir)
- [ ] Conectar equity da conta com trades abertos/fechados (atualizar balance ao fechar trade)

## 🟡 Pendente
- [ ] Implementar Chart candlestick (ChartFragment)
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

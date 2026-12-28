# AGENT-ARCHITECTURE.md

**Projeto:** ForexLab / PI SUPERPOWERS  
**Ambiente:** Android 11 / Termux / ARMv7 32-bit / 4 GB RAM  
**Data:** 27 de dezembro de 2026  
**Status:** Fase 6 — Arquitetura Conceitual de Agentes Especializados

---

## 1. Princípios de Design

| Princípio | Descrição |
|-----------|-----------|
| **Execução sequencial** | Não executar 7 modelos simultaneamente; priorizar arquitetura que funcione com 4 GB RAM |
| **Delegação controlada** | Cada agente especializado tem escopo definido e comunica resultados para o próximo |
| **Memória compartilhada** | Todos os agentes escrevem e leem de PI-MEMORY/ |
| **Modelo único** | Usar o modelo NVIDIA Nemotron configurado (nemotron-3.5-super-vl-120b-a12b) para todos os agentes |
| **Sessões independentes** | Cada agente opera em uma sessão separada do Pi, se necessário |

---

## 2. Arquitetura Conceitual

### 2.1 Fluxo de Delegação

```
Research Agent → Business Analyst → Developer Agent → Marketing Agent → Sales Agent → QA Agent → Operations Agent
     ↓               ↓                 ↓               ↓               ↓             ↓            ↓
  Oportunidade    Viabilidade       Solução          Estratégia       Proposta     Qualidade    Operações
  de mercado      técnica           técnica          de divulgação    comercial    e segurança  e acompanhamento
```

### 2.2 Agentes Especializados

| # | Agente | Função | Entrada | Saída | Recursos Necessários |
|---|--------|--------|---------|-------|---------------------|
| 1 | **Research Agent** | Pesquisar oportunidades comerciais, tendências, concorrentes | Necessidade de mercado | Relatório de oportunidade | curl, PI-MEMORY/market-research/ |
| 2 | **Business Analyst** | Avaliar viabilidade técnica e comercial | Relatório de oportunidade | Análise de viabilidade | PI-MEMORY/business/, models |
| 3 | **Developer Agent** | Construir soluções técnicas | Análise de viabilidade | Código, documentação técnica | android-native-dev skill, node, npm |
| 4 | **Marketing Agent** | Criar estratégias de divulgação | Solução técnica | Plano de marketing | PI-MEMORY/customers/, pesquisa web |
| 5 | **Sales Agent** | Preparar propostas comerciais | Plano de marketing | Proposta comercial | PI-MEMORY/business/, templates |
| 6 | **QA Agent** | Verificar qualidade e segurança | Código, proposta | Relatório de QA | Testes locais, security review |
| 7 | **Operations Agent** | Acompanhar tarefas e resultados | Todos os relatórios | Relatório de operações | PI-MEMORY/lessons-learned/ |

---

## 3. Implementação com Recursos Disponíveis

### 3.1 Modelo Único

Todos os agentes usam o mesmo modelo configurado:
- **Provedor:** NVIDIA
- **Modelo:** nemotron-3.5-super-vl-120b-a12b
- **Contexto:** 1,048,576 tokens
- **Custo:** Gratuito (conforme models-store.json)

### 3.2 Sessões do Pi

O Pi agent suporta sessões independentes (já existem sessões em `~/.pi/agent/sessions/`). Cada agente especializado pode operar em sua própria sessão.

### 3.3 Memória Compartilhada

Todos os agentes leem e gravam em:
- `PI-MEMORY/` — conhecimento persistente
- `CAPABILITY-AUDIT.md` — auditoria de capacidades
- `SKILLS-INVENTORY.md` — skills instaladas
- `MCP-INVENTORY.md` — MCP configurados

---

## 4. Execução — Não Simultânea

Devido às limitações de hardware (ARMv7, 4 GB RAM), os agentes NÃO são executados simultaneamente. O fluxo é:

1. **Research Agent** executa → grava resultado em PI-MEMORY/
2. **Business Analyst** lê PI-MEMORY/ → executa → grava resultado
3. **Developer Agent** lê resultados anteriores → executa → grava código
4. E assim por diante...

Isso garante que apenas um modelo esteja ativo por vez, economizando memória.

---

## 5. Próxima Fase

Fase 7 — Segurança e Autonomia
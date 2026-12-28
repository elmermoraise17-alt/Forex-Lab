# SKILLS-INVENTORY.md

**Projeto:** ForexLab / PI SUPERPOWERS  
**Ambiente:** Android 11 / Termux / ARMv7 32-bit / 4 GB RAM  
**Data:** 27 de dezembro de 2026  
**Status:** Fase 2 em execução  
**Método de pesquisa:** `npx skills find` (indisponível por timeout de rede) + verificação direta de repositórios conhecidos

---

## Resumo Executivo

| Área | Skills Candidatas | Skills Instaladas | Skills Rejeitadas | Motivo da Rejeição |
|------|-------------------|-------------------|-------------------|-------------------|
| A. Inteligência de mercado | — | — | — | Pesquisa em curso |
| B. Desenvolvimento | `android-native-dev` (já instalada) | `android-native-dev` | — | — |
| C. Marketing e vendas | — | — | — | Pesquisa em curso |
| D. Automação | `agent-browser` (já instalada) | `agent-browser` | — | — |

---

## Skills já instaladas (antes desta fase)

### 1. android-native-dev (Projeto — ForexLab)

| Campo | Valor |
|-------|-------|
| Fonte | `.agents/skills/android-native-dev/` |
| Versão | 1.0.0 |
| Categoria | mobile |
| Licença | MIT |
| Compatível ARMv7 | Sim (apenas documentação, sem binários nativos) |
| Utilidade comercial | Alta (desenvolvimento Android nativo para o app ForexLab) |
| Riscos de segurança | Baixo (apenas guias de design e código) |
| Observação | Skill de documentação, não executa código |

### 2. agent-browser (Global — usuário)

| Campo | Valor |
|-------|-------|
| Fonte | `vercel-labs/agent-browser` (GitHub) |
| Commit | e461e8e92fc8b90d1952259f52b0351045ee6594 |
| Skill instalada em | 2026-12-27T12:07:16.880Z |
| CLI instalado via npm | Sim (`agent-browser@0.45.1`) |
| Compatível ARMv7 | **NÃO** — Erro: "Unsupported platform: android-arm" |
| Descrição | CLI de automação de navegador para agentes de IA |
| Utilidade comercial | Alta (automação de navegador, pesquisa web, extração de dados) |
| Riscos de segurança | Médio (acessa páginas web de terceiros; requer sandboxing) |
| Observação | CLI instalado mas não executável neste dispositivo (android-arm não suportado). A skill continua disponível para referência. |

---

## Pesquisa de Skills por Área

### A. Inteligência de Mercado

Pesquisar skills para: market research, competitor analysis, trend research, business opportunity discovery, product validation, customer research.

**Skills conhecidas no ecossistema:**

| Skill | Fonte | Status | Compatibilidade ARMv7 | Utilidade Comercial | Ação |
|-------|-------|--------|----------------------|---------------------|------|
| Não identificadas via `npx skills find` (timeout de rede) | — | Pendente | Não verificado | — | Tentar instalação direta |

**Notas:** O comando `npx skills find` expira consistentemente neste ambiente (timeout de rede). Não foi possível listar skills disponíveis no registro skills.sh. Pesquisa manual necessária.

---

### B. Desenvolvimento

Pesquisar skills para: full-stack development, frontend engineering, backend engineering, API development, database design, responsive web design, software testing, security auditing.

**Skills já instaladas:**
- `android-native-dev` — cobre Android nativo, Kotlin/Compose, Material Design 3, build Gradle

**Skills candidatas (não instaladas):**

| Skill | Fonte | Motivo | Ação |
|-------|-------|--------|------|
| `vercel-labs/agent-skills` (React, Next.js, web design) | vercel-labs | Frontend/web development | Pendente — verificar via `npx skills add` |
| `anthropics/skills` (frontend design, document processing) | anthropics | Document processing | Pendente — verificar via `npx skills add` |

---

### C. Marketing e Vendas

Pesquisar skills para: digital marketing, SEO, copywriting, landing page optimization, lead generation, sales strategy, content strategy, proposal writing.

**Skills candidatas:** Não identificadas (timeout de rede no `npx skills find`).

---

### D. Automação

Pesquisar skills para: workflow automation, MCP integration, API integration, browser automation, data processing, reporting.

**Skills já instaladas:**
- `agent-browser` — browser automation (skill instalada, CLI não instalado)

**Skills candidatas:** Não identificadas (timeout de rede).

---

## Tentativas de Instalação

### Tentativa 1: `npx skills add agent-browser CLI`

Comando: `npm i -g agent-browser`

Status: Não executado ainda (o skill `agent-browser` está instalado mas o CLI não).

### Tentativa 2: `npx skills add` para outras skills

Não foi possível executar `npx skills find` nem `npx skills add` devido a timeouts de rede consistentes neste ambiente.

---

## Recomendações para Fase 2 (próximos passos)

1. **Resolver o problema de rede** com `npx skills` antes de instalar novas skills
2. **Instalar o CLI agent-browser:** `npm i -g agent-browser && agent-browser install`
3. **Pesquisar skills manualmente** no https://skills.sh/ quando a rede estiver estável
4. **Apenas instalar skills** que passem por auditoria de segurança e compatibilidade ARMv7

---

## Próxima Fase

Fase 3 — MCP: Sistema de Ferramentas
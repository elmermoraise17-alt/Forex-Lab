# CAPABILITY-AUDIT.md

**Projeto:** ForexLab  
**Ambiente:** Android 11 / Termux / ARMv7 32-bit / 4 GB RAM  
**Agente:** Pi Coding Agent v1.12.0  
**Modelo configurado:** NVIDIA Nemotron 3.5 Super VL 120B A12B  
**Data da auditoria:** 27 de dezembro de 2026  
**Status:** Fase 1 concluída — nenhuma configuração alterada

---

## 1. Versão do Pi

| Campo | Valor |
|-------|-------|
| Pacote | `@earendil-works/pi-coding-agent` |
| Versão | 1.12.0 |
| Localização binária | `/data/data/com.termux/files/usr/bin/pi` → `../lib/node_modules/@earendil-works/pi-coding-agent/dist/bundle/cli.js` |
| Localização pacote | `/data/data/com.termux/files/usr/lib/node_modules/@earendil-works/pi-coding-agent` |

---

## 2. Versão do Node.js e npm

| Ferramenta | Versão |
|------------|--------|
| Node.js | v24.24.0 |
| npm | 12.2.3 |
| npx | disponível (via npm) |
| corepack | instalado globalmente |

**Observação:** Node.js v24 é recente. Algumas ferramentas ou dependências mais antigas podem não ter compatibilidade total com ARMv7 32-bit nesta versão.

---

## 3. Skills Instaladas

### Skill de Projeto (ForexLab)

| Nome | Escopo | Local | Descrição |
|------|--------|-------|-----------|
| `android-native-dev` | Projeto | `projects/ForexLab/.agents/skills/android-native-dev/` | Android nativo, Material Design 3, Kotlin/Compose, configuração Gradle, troubleshooting de build |

### Skill Global (usuário)

| Nome | Escopo | Local | Fonte | Instalado em |
|------|--------|-------|-------|--------------|
| `agent-browser` | Global | `.agents/skills/agent-browser/` | `vercel-labs/agent-browser` (GitHub) | 2026-12-27T12:07:16.880Z |

**Commit do agent-browser:** `e461e8e92fc8b90d1952259f52b0351045ee6594`  
**Skill folder hash:** `e1c4aba8ccbebe60881bd234b1bd11dce01e4cc2`

### Skills internas do Pi (não instaladas via `npx skills`)

| Nome | Local | Função |
|------|-------|--------|
| `ralph-loop` | `.pi/agent/npm/node_modules/@lnilluv/pi-ralph-loop/skills/ralph-loop/` | Loop autônomo de codificação |
| `ralph-draft` | `.pi/agent/npm/node_modules/@lnilluv/pi-ralph-loop/skills/ralph-draft/` | Criação de RALPH.md e loop prompts |
| `ralph-finalize` | `.pi/agent/npm/node_modules/@lnilluv/pi-ralph-loop/skills/ralph-finalize/` | Finalização e revisão de pacotes ralph |

**Skill lock (`.agents/.skill-lock.json`):** registra `agent-browser` como instalada, escopo global, última seleção de escopo: global.

---

## 4. Extensões Instaladas

| Extensão | Versão | Local | Tipo |
|----------|--------|-------|------|
| `@lnilluv/pi-ralph-loop` | 2.1.3 | `~/.pi/agent/npm/` | Pacote de extensão Pi (dependência declarada em `package.json`) |

**Conteúdo de `~/.pi/agent/npm/package.json`:**
```json
{
  "name": "pi-extensions",
  "private": true,
  "dependencies": {
    "@lnilluv/pi-ralph-loop": "^2.1.3"
  }
}
```

**Dependências transitivas instaladas:** `@isaacs/...`, `balanced-match`, `brace-expansion`, `minimatch`, `yaml`

**Peer dependencies requeridas:** `@earendil-works/pi-ai >=0.85.1`, `@earendil-works/pi-coding-agent >=0.85.1`

---

## 5. Pacotes Pi Instalados

| Paconte | Versão | Escopo | Local |
|---------|--------|--------|-------|
| `@earendil-works/pi-coding-agent` | 1.12.0 | Global (npm) | `/data/data/com.termux/files/usr/lib/node_modules/` |

**Não há pacotes Pi instalados localmente no projeto** (`projects/ForexLab/node_modules/@earendil-works/` não existe).

Pacotes globais npm: `@earendil-works`, `@qwen-code`, `corepack`, `npm` (apenas estes 4 diretórios visíveis).

---

## 6. MCP Disponíveis e Integração

### Configuração MCP (`~/.pi/agent/mcp.json`)

```json
{
  "mcpServers": {
    "github": {
      "url": "https://api.githubcopilot.com/mcp/",
      "headers": {
        "Authorization": "Bearer ${GITHUB_PERSONAL_ACCESS_TOKEN}"
      }
    }
  }
}
```

**Servidor MCP configurado:** 1 (GitHub)

### Autenticação MCP (`~/.pi/agent/mcp-auth.json`)

Configuração OAuth para `mcp__githubcopilot|https://api.githubcopilot.com/mcp/`:
- Authorization server: `https://github.com/login/oauth`
- Scopes suportados: `repo`, `read:org`, `read:user`, `user:email`, `read:packages`, `write:packages`, `read:project`, `project`, `gist`, `notifications`
- Método Bearer: header
- Resource name: GitHub MCP Server

**Observação:** O MCP GitHub está configurado mas depende da variável de ambiente `GITHUB_PERSONAL_ACCESS_TOKEN`, que não foi verificada se está definida. Não há outros MCPs (Filesystem, Fetch, Git, Memory, Browser, Search) configurados.

---

## 7. Configurações do Agente

### `~/.pi/agent/settings.json`

```json
{
  "lastChangelogVersion": "1.12.0",
  "defaultProvider": "nvidia",
  "defaultModel": "nvidia/nemotron-3.5-super-vl-120b-a12b",
  "packages": ["npm:@lnilluv/pi-ralph-loop"]
}
```

| Configuração | Valor |
|--------------|-------|
| Provedor padrão | nvidia |
| Modelo padrão | nvidia/nemotron-3.5-super-vl-120b-a12b |
| Pacotes carregados | `@lnilluv/pi-ralph-loop` |

### `~/.pi/agent/trust.json`

```json
{
  "/data/data/com.termux/files/home/projects/ForexLab": true
}
```

**Diretório de confiança:** Apenas o projeto ForexLab é marcado como confiável.

### `~/.pi/agent/auth.json`

Contém chave de API da NVIDIA (valor presente, não exposto neste relatório por segurança).

---

## 8. Modelos e Fornecedores Configurados

### Fornecedor: NVIDIA

**Base URL:** `https://integrate.api.nvidia.com/v1`  
**API:** OpenAI-compatible completions  
**Custo:** input/output/cache = 0 (todos listados como gratuitos na loja de modelos)

### Modelos disponíveis (14 modelos na `models-store.json`)

| ID | Nome | Contexto | Max Tokens | Input | Reasoning |
|----|------|----------|------------|-------|-----------|
| `nvidia/nemotron-3.5-super-vl-120b-a12b` | Nemotron 3.5 Super VL 120B A12B | 1,048,576 | 131,072 | texto, imagem | Sim |
| `moonshotai/kimi-k3.1-pro` | Kimi K3.1 Pro | 1,048,576 | 65,536 | texto, imagem | Sim |
| `nvidia/nemotron-3.5-lightning-30b-a3b` | Nemotron 3.5 Lightning 30B A3B | 1,048,576 | 1,048,576 | texto | Sim |
| `nvidia/nemotron-3-ultra-550b-a55b` | Nemotron 3 Ultra 550B A55B | 1,000,000 | 65,536 | texto | Sim |
| `qwen/qwen4-35b-a3b` | Qwen4 35B-A3B | 1,048,576 | 1,048,576 | texto, imagem | Sim |
| `stepfun-ai/step-5-preview` | Step 5 Preview | 1,048,576 | 1,048,576 | texto, imagem | Sim |
| `thinkingmachines/inkling-2-mini` | Inkling 2 Mini | 1,048,576 | 65,536 | texto | Sim |
| `thinkingmachines/inkling-2-small` | Inkling 2 Small | 1,048,576 | 131,072 | texto, imagem | Sim |
| `z-ai/glm-5.3-flash` | GLM-5.3-Flash | 1,000,000 | 131,072 | texto, imagem | Sim |
| `nvidia/nemotron-3.5-bolt-e4b` | Nemotron 3.5 Bolt E4B | 65,536 | 65,536 | texto | Sim |
| `nvidia/nemotron-3-nano-omni-30b-a3b-reasoning` | Nemotron 3 Nano Omni | 256,000 | 65,536 | texto, imagem | Sim |
| `minimaxai/minimax-m3.1-flash` | MiniMax-M3.1-Flash | 262,144 | 262,144 | texto, imagem | Sim |
| `poolside/laguna-xs-2.1` | Laguna XS 2.1 | 262,144 | 16,384 | texto | Sim |

**Última modificação da loja de modelos:** 1798205369000  
**Verificado em:** 1798371827096

---

## 9. Permissões de Acesso

| Recurso | Status |
|---------|--------|
| Diretório de confiança | `/data/data/com.termux/files/home/projects/ForexLab` (marcado como true em trust.json) |
| Diretório home do usuário | Acessível (`.pi/agent`, `.agents`, `.npm`) |
| SD Card | Não verificado (comando termux-info expirou) |
| API NVIDIA | Configurada e testada (conforme contexto) |
| GitHub MCP | Configurado mas token não verificado |
| Execução de comandos | Disponível (bash via Termux) |

**Restrição:** O diretório de confiança está limitado ao projeto ForexLab. Qualquer operação fora desse diretório requer atenção.

---

## 10. Ferramentas de Pesquisa e Navegação Disponíveis

| Ferramenta | Versão | Status | Comentário |
|----------|--------|--------|------------|
| `curl` | — | ✅ Funcionando | Teste com example.com retornou HTTP/2 200 |
| `git` | 2.98.0 | ✅ Instalado | Disponível para versionamento |
| `node` | v24.24.0 | ✅ Instalado | Tempo de execução JavaScript |
| `npm` | 12.2.3 | ✅ Instalado | Gerenciador de pacotes |
| `npx` | — | ✅ Disponível | Para execução de pacotes |
| `agent-browser` (skill) | — | ⚠️ Skill instalada, CLI não instalado | Skill está em `.agents/skills/agent-browser/` mas o CLI `agent-browser` requer `npm i -g agent-browser` |
| `termux-info` | — | ❌ Timeout | Não retornou resultado |
| `wget` | — | ❌ Não encontrado | `command -v wget` não retornou |
| `python3` | — | ❌ Não encontrado | |
| `pip3` | — | ❌ Não encontrado | |
| `adb` | — | ❌ Não encontrado | |
| `jq` | — | ❌ Não encontrado | |

**Conectividade de rede:** Confirmada via `curl` para https://example.com (HTTP/2 200, Cloudflare).

---

## Resumo da Auditoria

| Categoria | Itens Encontrados | Status |
|-----------|-------------------|--------|
| Pi | v1.12.0 | ✅ Funcionando |
| Node.js | v24.24.0 | ✅ Funcionando |
| npm | 12.2.3 | ✅ Funcionando |
| Skills (projeto) | 1 (`android-native-dev`) | ✅ Instalada |
| Skills (global) | 1 (`agent-browser`) | ✅ Instalada |
| Extensões | 1 (`@lnilluv/pi-ralph-loop` v2.1.3) | ✅ Instalada |
| Pacotes Pi | 1 (`@earendil-works/pi-coding-agent`) | ✅ Global |
| MCP | 1 (GitHub) | ⚠️ Configurado, token não verificado |
| Modelos | 14 (todos NVIDIA) | ✅ Disponíveis |
| Provedor | NVIDIA | ✅ Configurado e testado |
| Diretório de confiança | 1 (ForexLab) | ✅ Configurado |
| Ferramentas de pesquisa | curl, git, node, npm, npx | ✅ Funcionando |
| Ferramentas ausentes | wget, python3, jq, agent-browser CLI | ⚠️ Não instaladas |

**Limitações identificadas:**
1. ARMv7 32-bit com 4 GB RAM — restrições de memória para builds pesados
2. Node.js v24 muito recente — possíveis incompatibilidades com algumas dependências
3. Sem `agent-browser` CLI instalado (apenas a skill)
4. Sem MCP de filesystem, fetch, memory, search — apenas GitHub MCP
5. Token do GitHub MCP não verificado (`GITHUB_PERSONAL_ACCESS_TOKEN`)
6. Diretório de trust limitado ao projeto ForexLab

**Nenhuma configuração foi alterada durante esta auditoria.**

---

**Próximo passo:** Fase 2 — Construir o sistema de skills (pesquisa e seleção de skills para inteligência de mercado, desenvolvimento, marketing/vendas e automação).
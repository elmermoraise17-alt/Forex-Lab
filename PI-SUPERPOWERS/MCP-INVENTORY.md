# MCP-INVENTORY.md

**Projeto:** ForexLab / PI SUPERPOWERS  
**Ambiente:** Android 11 / Termux / ARMv7 32-bit / 4 GB RAM  
**Data:** 27 de dezembro de 2026  
**Status:** Fase 3 em execução

---

## MCP Atualmente Configurado

### 1. GitHub MCP

| Campo | Valor |
|-------|-------|
| Nome | `github` |
| URL | `https://api.githubcopilot.com/mcp/` |
| Autenticação | Bearer token via `GITHUB_PERSONAL_ACCESS_TOKEN` (variável de ambiente) |
| Scopes | repo, read:org, read:user, user:email, read:packages, write:packages, read:project, project, gist, notifications |
| Método Bearer | header |
| Status | Configurado em `mcp.json`, token não verificado |
| Arquivo | `~/.pi/agent/mcp.json` |

**Observação:** O MCP GitHub está configurado mas depende da variável `GITHUB_PERSONAL_ACCESS_TOKEN` que não foi confirmada como definida.

---

## MCPs Candidatos para Adição

Os seguintes MCP servidores são prioritários conforme a missão:

| # | MCP | Função | Prioridade | Compatível ARMv7 | Status | Motivo |
|---|-----|--------|------------|------------------|--------|--------|
| 1 | Filesystem MCP | Ler e pesquisar ficheiros locais | Alta | Não verificado | Não instalado | Necessário para organizar projetos |
| 2 | Fetch MCP | Obter conteúdos de páginas web | Alta | Não verificado | Não instalado | Necessário para pesquisar documentação, concorrentes |
| 3 | Git MCP | Consultar repositórios Git | Média | Não verificado | Não instalado | Git já disponível via linha de comando |
| 4 | Memory MCP | Guardar conhecimento persistente | Alta | Não verificado | Não instalado | Necessário para PI-MEMORY |
| 5 | Browser Automation MCP | Automação de navegador | Média | Não (agent-browser falhou) | Não instalado | Alternativa ao agent-browser CLI |
| 6 | Search MCP | Pesquisar informação na web | Média | Não verificado | Não instalado | Útil para oportunidades comerciais |

---

## Investigação de Compatibilidade

### Tentativas de instalação via npm

| Comando | Resultado | Motivo |
|---------|-----------|--------|
| `npm i -g @modelcontextprotocol/server-filesystem` | Timeout (60s) | Rede lenta ou pacote não disponível |
| `npm i -g @modelcontextprotocol/server-fetch` | 404 Not Found | Pacote não existe neste nome |
| `npx @modelcontextprotocol/server-filesystem --help` | Timeout (30s) | Não foi possível baixar/executar |

### Limitações identificadas

1. **`npx skills` commands timeout** — `npx skills find`, `npx skills add`, `npx skills check` expiram consistentemente
2. **agent-browser CLI incompatível** — "Unsupported platform: android-arm"
3. **MCP servers via npm** — Não foi possível instalar servidores MCP oficiais (timeouts ou 404)
4. **Node.js v24 no ARMv7 32-bit** — Possíveis incompatibilidades com dependências nativas
5. **4 GB RAM** — Limitação para servidores MCP que consomem muita memória

### Alternativa disponível

O GitHub MCP já está configurado como endpoint HTTP (`https://api.githubcopilot.com/mcp/`). Outros MCPs precisariam ser configurados da mesma forma (via URL) ou executados localmente, mas não foi possível devido às limitações de rede.

---

## Configuração MCP Proposta

Apenas adicionar MCPs que:
1. Sejam leves e compatíveis com ARMv7
2. Não exijam credenciais sensíveis além do necessário
3. Tenham acesso restrito a diretórios autorizados
4. Não desative proteções de rede

### Diretório autorizado para Filesystem MCP

Apenas: `/data/data/com.termux/files/home/projects/ForexLab`

---

## Próximos Passos

1. Tentar instalar `@modelcontextprotocol/server-filesystem` via npm
2. Tentar instalar `@modelcontextprotocol/server-fetch` via npm
3. Configurar `mcp.json` com os servidores compatíveis
4. Testar cada MCP funcionando
5. Documentar MCPs rejeitados com motivos

---

## Próxima Fase

Fase 4 — Ferramentas de Pesquisa e Inteligência
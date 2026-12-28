# SECURITY-REPORT.md

**Projeto:** ForexLab / PI SUPERPOWERS  
**Ambiente:** Android 11 / Termux / ARMv7 32-bit / 4 GB RAM  
**Data:** 27 de dezembro de 2026  
**Status:** Fase 7 — Segurança e Autonomia

---

## 1. Execução Autônoma (não requer autorização)

As seguintes ações podem ser executadas autonomamente pelo agente:

| Categoria | Ações Permitidas | Diretórios |
|-----------|-----------------|------------|
| Pesquisas públicas | Consultar páginas web, APIs públicas, skills.sh, GitHub API | Qualquer URL pública |
| Análises | Analisar dados, concorrentes, mercados, documentos | PI-MEMORY/, projeto ForexLab |
| Criação de documentos | Criar relatórios, documentação, arquitetura, planos | PI-MEMORY/, raiz do projeto |
| Desenvolvimento | Codificar em diretórios autorizados, testar localmente | projects/ForexLab/ |
| Testes locais | Executar testes de código, verificar funcionalidades | projects/ForexLab/ |
| Organização de ficheiros | Organizar ficheiros do projeto, criar estruturas de diretório | projects/ForexLab/, PI-MEMORY/ |
| Instalação de ferramentas | Instalar ferramentas gratuitas aprovadas (após auditoria) | Global npm, ~/.pi/agent/ |

---

## 2. Requer Autorização (NÃO executar sem aprovação explícita)

As seguintes ações REQUIEREM autorização do usuário:

| Categoria | Ações | Motivo |
|-----------|-------|--------|
| Gastos | Gastar dinheiro, contratar serviços pagos | Compromisso financeiro |
| Serviços pagos | Utilizar APIs pagas, serviços premium | Custos recorrentes |
| Mensagens | Enviar e-mails, mensagens, notificações | Comunicação externa |
| Publicação | Publicar conteúdo online, fazer deploy | Exposição pública |
| Pagamentos | Processar qualquer pagamento | Risco financeiro |
| Dados importantes | Alterar dados de produção, bases de dados | Risco de corrupção/perda |
| Apagar ficheiros | Apagar ficheiros fora de diretórios autorizados | Risco de perda de dados |
| Credenciais privadas | Utilizar senhas, chaves privadas, tokens em serviços externos | Risco de segurança |

---

## 3. Diretórios Autorizados

| Diretório | Autorizado | Observação |
|-----------|------------|------------|
| `/data/data/com.termux/files/home/projects/ForexLab/` | ✅ Sim | Diretório de confiança (trust.json) |
| `/data/data/com.termux/files/home/PI-MEMORY/` | ✅ Sim | Parte do projeto ForexLab |
| `/data/data/com.termux/files/home/.pi/agent/` | ⚠️ Parcial | Configuração do agente — não modificar sem necessidade |
| `/data/data/com.termux/files/home/.agents/` | ⚠️ Parcial | Skills instaladas — não modificar sem necessidade |
| Outros diretórios do sistema | ❌ Não | Fora do escopo de confiança |

---

## 4. Credenciais e Chaves

| Item | Status | Local | Ação |
|------|--------|-------|------|
| API NVIDIA | Configurada | `~/.pi/agent/auth.json` | Não expor, não compartilhar |
| GitHub Personal Access Token | Não verificado | Variável de ambiente `GITHUB_PERSONAL_ACCESS_TOKEN` | Não definir sem autorização |
| Senhas privadas | Não presentes | — | Nunca armazenar em PI-MEMORY/ |
| Chaves privadas | Não presentes | — | Nunca armazenar em PI-MEMORY/ |

**Regra:** NUNCA guardar palavras-passe ou chaves privadas na PI-MEMORY/ ou em qualquer documentação do projeto.

---

## 5. Comandos Destrutivos

**NÃO executar comandos destrutivos sem aprovação:**

- `rm -rf` fora de diretórios autorizados
- `git reset --hard`, `git push --force`
- `npm uninstall` de pacotes críticos
- Alteração de configurações do agente (`settings.json`, `mcp.json`, `trust.json`) sem necessidade

---

## 6. Proteções de Rede

- Não desativar proteções de rede
- Não contornar firewalls ou restrições de rede
- Não acessar serviços que exijam bypass de CAPTCHA ou autenticação não autorizada
- Usar apenas APIs públicas e gratuitas para pesquisa

---

## 7. Riscos Identificados

| Risco | Nível | Mitigação |
|-------|-------|-----------|
| ARMv7 32-bit com 4 GB RAM | Médio | Evitar builds pesados, executar um agente por vez |
| Node.js v24 muito recente | Médio | Verificar compatibilidade antes de instalar dependências |
| `npx skills` com timeout de rede | Alto | Documentar limitações, usar instalação direta via npm quando possível |
| agent-browser CLI incompatível (android-arm) | Alto | Usar curl para pesquisa web em vez de automação de navegador |
| MCP GitHub com token não verificado | Médio | Não configurar token sem autorização |
| Rede instável (timeouts frequentes) | Alto | Planejar operações com retry, documentar falhas |

---

## 8. Políticas de Segurança — Resumo

| Pergunta | Resposta |
|----------|----------|
| Pode executar pesquisas públicas? | ✅ Sim |
| Pode criar documentos e código? | ✅ Sim (diretórios autorizados) |
| Pode instalar ferramentas gratuitas aprovadas? | ✅ Sim (após auditoria) |
| Pode gastar dinheiro? | ❌ Não (requer autorização) |
| Pode enviar mensagens/publicar conteúdo? | ❌ Não (requer autorização) |
| Pode usar credenciais privadas? | ❌ Não |
| Pode apagar ficheiros fora de diretórios autorizados? | ❌ Não |
| Pode executar comandos destrutivos sem aprovação? | ❌ Não |

---

## Próxima Fase

Fase 8 — Preparação para Trading Futuro (reserva de área)
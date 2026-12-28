# TOOL-COMPATIBILITY.md

**Projeto:** ForexLab / PI SUPERPOWERS  
**Ambiente:** Android 11 / Termux / ARMv7 32-bit / 4 GB RAM  
**Data:** 27 de dezembro de 2026  
**Status:** Fase 4 — Ferramentas de Pesquisa e Inteligência

---

## 1. Ferramentas de Linha de Comando

| Ferramenta | Versão | Funcionando | Compatível ARMv7 | Uso para Pesquisa |
|------------|--------|-------------|------------------|-------------------|
| `curl` | — | ✅ (testado: example.com, api.github.com, google.com, skills.sh) | Sim | Obter conteúdos de páginas web, consultar APIs públicas |
| `git` | 2.98.0 | ✅ | Sim | Consultar repositórios GitHub, versionar documentos |
| `node` | v24.24.0 | ✅ | Sim | Executar scripts JavaScript, ferramentas baseadas em Node |
| `npm` | 12.2.3 | ✅ | Sim | Instalar pacotes globais (agent-browser instalado com sucesso) |
| `npx` | — | ⚠️ Parcial (timeout em alguns comandos) | Sim | Executar pacotes sem instalação global |
| `wget` | — | ❌ Não encontrado | — | — |
| `python3` | — | ❌ Não encontrado | — | — |
| `pip3` | — | ❌ Não encontrado | — | — |
| `jq` | — | ❌ Não encontrado | — | Processar JSON (alternativa: node) |
| `adb` | — | ❌ Não encontrado | — | — |
| `termux-info` | — | ❌ Timeout | — | Informações do dispositivo |

---

## 2. Conectividade de Rede

| Endpoint | Status | Tempo de resposta | Comentário |
|----------|--------|-------------------|------------|
| https://example.com | ✅ HTTP/2 200 | Rápido | Teste básico de conectividade |
| https://api.github.com | ✅ HTTP/2 200 | Rápido | API do GitHub acessível |
| https://www.google.com | ✅ HTTP/2 200 | Rápido | Google acessível |
| https://www.skills.sh | ✅ HTTP/2 200 | Rápido | Registro de skills acessível |
| https://registry.npmjs.org | ⚠️ Parcial | Lento/timeout | Algumas operações npm expiram |

---

## 3. Ferramentas de Pesquisa Disponíveis

### 3.1 curl — Requisições HTTP

Capacidades:
- GET requests para páginas web e APIs
- Headers personalizados
- Suporte HTTP/2
- Download de conteúdos

Limitações:
- Não processa JavaScript (apenas HTML estático)
- Não contorna CAPTCHAs
- Não autentica automaticamente

Exemplo de uso:
```bash
curl -s https://api.github.com/users/vercel-labs
```

### 3.2 git — Versionamento e Repositórios

Capacidades:
- Clonar repositórios públicos
- Consultar histórico de commits
- Ver branches e tags
- Versionar documentos do projeto

Limitações:
- Requer autenticação para repositórios privados
- Não navega na web (apenas Git)

### 3.3 node + npm — Execução de Pacotes

Capacidades:
- Executar scripts JavaScript
- Instalar pacotes globais
- Processar dados JSON (via scripts)

Limitações:
- ARMv7 32-bit pode ter incompatibilidades com algumas dependências nativas
- 4 GB RAM limita builds pesados

---

## 4. APIs Públicas e Gratuitas para Pesquisa

| Serviço | Tipo | Autenticação | Custo | Uso Pretendido |
|---------|------|--------------|-------|----------------|
| GitHub API | Repositórios, usuários, organizações | Opcional (rate limited sem token) | Gratuito | Analisar concorrentes, repositórios |
| skills.sh | Registro de skills | Não | Gratuito | Pesquisar skills disponíveis |
| Alpha Vantage | Dados financeiros | API key necessária | Gratuito (limite) | Dados de mercado (conforme projeto ForexLab) |

**Restrição:** Não contornar autenticação, CAPTCHAs ou restrições de plataformas. Não inventar dados.

---

## 5. Capacidades de Pesquisa — Teste Rápido

### Teste 1: Consultar página web
```bash
curl -sI https://www.skills.sh
```
Resultado: ✅ HTTP/2 200 — Página acessível

### Teste 2: Consultar API do GitHub
```bash
curl -sI https://api.github.com
```
Resultado: ✅ HTTP/2 200 — API acessível

### Teste 3: Clonar repositório Git
Não testado ainda (pendente)

### Teste 4: Processar JSON com node
Não testado ainda (pendente)

---

## 6. Ferramentas Rejeitadas ou Indisponíveis

| Ferramenta | Motivo da Rejeição/Indisponibilidade |
|------------|--------------------------------------|
| `agent-browser` CLI | "Unsupported platform: android-arm" — não executável neste dispositivo |
| `wget` | Não instalado, não disponível no repositório Termux |
| `python3` / `pip3` | Não instalado |
| `jq` | Não instalado (alternativa: usar node para JSON) |
| `@modelcontextprotocol/server-*` | Timeouts de rede ou 404 no npm registry |

---

## 7. Sistema de Pesquisa Proposto

Dadas as ferramentas disponíveis, o sistema de pesquisa será baseado em:

1. **curl** para consultar páginas web e APIs públicas
2. **git** para consultar repositórios GitHub
3. **node** para processar e analisar dados JSON
4. **PI-MEMORY/** para guardar fontes e evidências (Fase 5)

**Fontes prioritárias (gratuitas, públicas):**
- GitHub API (repositórios, concorrentes)
- skills.sh (registro de skills)
- Documentação técnica pública
- APIs governamentais e de mercado aberto

---

## Próxima Fase

Fase 5 — Sistema de Memória (PI-MEMORY/)
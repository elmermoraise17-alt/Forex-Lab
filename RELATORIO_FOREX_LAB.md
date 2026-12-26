# RELATORIO_FOREX_LAB.md

Análise técnica completa do ambiente de desenvolvimento e arquitetura recomendada para a aplicação Forex Lab (Android nativo em Java).

> Projeto: ForexLab  
> Local: /data/data/com.termux/files/home/projects/ForexLab  
> Dispositivo: Android 11, ARMv7 32-bit, 4 GB RAM, Termux  
> Estado: Planeamento — nenhuma funcionalidade implementada ainda  
> Classificação: Documento técnico interno — não contém chaves API, tokens nem palavras-passe

---

## 1. Diagnóstico completo do Termux

### 1.1 Factos confirmados

| Item | Valor observado | Fonte |
|------|-----------------|-------|
| Diretório de trabalho | `/data/data/com.termux/files/home/projects/ForexLab` | `pwd` |
| Existe repositório Git | Sim (pasta `.git` presente na raiz) | `ls -la` |
| Ficheiro de instruções | `AGENTS.md` (1725 bytes) | `ls -la` |
| Sistema operativo host | Android 11 (API 30) | Variável `ANDROID__BUILD_VERSION_SDK=30` |
| Arquitetura CPU | `armv7l` (ARMv7 32-bit) | `uname -m` |
| Núcleos CPU | 4 processadores (processor 0-3) | `/proc/cpuinfo` |
| Modelo CPU | ARMv7 Processor rev 5 (v7l), implementer 0x41, part 0xc07 | `/proc/cpuinfo` |
| BogoMIPS por núcleo | 52.00 | `/proc/cpuinfo` |
| Features CPU | half thumb fastmult vfp edsp neon vfpv3 tls vfpv4 idiva idivt vfpd32 lpae evtstrm | `/proc/cpuinfo` |
| RAM total | 3.8 GiB | `free -h` |
| RAM livre | ~122 MiB (free), ~701 MiB (available) | `free -h` |
| Swap | 1.4 GiB total, 746 MiB used, 702 MiB free | `free -h` |
| Espaço em disco (`/data/data/com.termux/files/home`) | ~1.9 GiB disponível (97% usado) | `df -h` |
| Pacote openjdk-17 | Instalado (versão 17.0.21.1) | `dpkg -l` |
| Pacote openjdk-17-x | Instalado | `dpkg -l` |
| Pacote git | Instalado (versão 2.98.0) | `dpkg -l` / `git --version` |
| Pacote termux-am | Instalado (0.8.1) | `dpkg -l` |
| Pacote ndk-sysroot | Instalado (versão 30) | `dpkg -l` |
| Pacote python | Instalado (Python 3.14.11) | `python3 --version` |
| Gradle | Não encontrado (`gradle: not found`) | `gradle --version` |
| Android SDK | Ausente (`ANDROID_HOME=` vazio, `ANDROID_SDK_ROOT=` vazio) | `echo $ANDROID_HOME` |
| `aapt`, `aapt2`, `apktool`, `zipalign` | Não encontrados no PATH | `which` (comando não encontrado) e busca por ficheiros |
| `wget`, `curl` | Não encontrados no PATH | `which` |
| Mirror Termux | Não configurado (`pkg search` avisa que é necessário selecionar mirror) | `pkg search` |
| `termux-setup-storage` | Não executado ainda (sem acesso a `/storage` ou `~/storage`) | `ls /storage` (Permission denied) |
| `adb` | Não disponível | Ausência confirmada |

### 1.2 Hipóteses (não verificadas)

- O armazenamento interno do dispositivo está quase esgotado globalmente (53 GB usados de 55 GB), o que limita a instalação de qualquer ferramenta pesada.
- O Termux está a executar no mesmo filesystem que o armazenamento Android compartilhado, o que explica o baixo espaço livre no home do Termux.

### 1.3 Recomendações

- Executar `termux-change-repo` para selecionar um mirror funcional antes de instalar qualquer pacote.
- Executar `termux-setup-storage` para conceder acesso ao armazenamento compartilhado (`/sdcard`) e permitir guardar APKs gerados.
- Limpar cache do Termux (`apt clean`) antes de qualquer tentativa de instalação.

---

## 2. Versões das ferramentas instaladas

### 2.1 Factos confirmados

| Ferramenta | Versão | Estado |
|------------|--------|--------|
| OpenJDK Runtime | 17.0.21.1+0 | Instalado |
| OpenJDK Server VM | 17.0.21.1+0, mixed mode | Instalado |
| `javac` | 17.0.21.1 | Instalado |
| Git | 2.98.0 | Instalado |
| Python | 3.14.11 | Instalado |
| `aapt` (pacote disponível no repo Termux) | 16.0.0.4-4 (stable) | Disponível para instalação, não instalado |
| Gradle | Não instalado | Ausente |
| Android SDK | Não instalado | Ausente |
| Android Gradle Plugin | Não aplicável | Ausente |

### 2.2 Hipóteses

- O OpenJDK 17 é suficiente para compilar código Java puro, mas o Android exige bytecode compatível com versões mais antigas (tipicamente Java 8) para ferramentas como `d8` sem desugaring completo.

### 2.3 Recomendações

- Manter OpenJDK 17 para testes de unidade Java puro localmente.
- Não tentar instalar Gradle localmente (ver secção 4).

---

## 3. Compatibilidade com ARMv7

### 3.1 Factos confirmados

- A arquitetura é ARMv7 32-bit (`armv7l`).
- Não há suporte nativo a instruções de 64-bit.
- O emulador Android não é viável neste dispositivo (requer x86_64 ou ARM64 com aceleração de hardware, indisponíveis no Termux ARMv7).
- O OpenJDK 17 para ARMv7 está instalado e funcional.

### 3.2 Hipóteses

- Ferramentas nativas do Android SDK (`aapt2`, `d8`, `dx`, `zipalign`, `apksigner`) são distribuídas principalmente para x86_64, Linux ARM64 e Android ARMv7 (dentro do SDK oficial, não para Termux). Não há confirmação de que funcionem no userspace do Termux ARMv7 sem o Android SDK completo.
- Compilações locais de Gradle em ARMv7 serão significativamente mais lentas do que em x86_64 devido à CPU de baixo poder (52 BogoMIPS/core).

### 3.3 Recomendações

- Não confiar em emulador Android para testes; usar o dispositivo físico Android 11.
- Evitar bibliotecas nativas (.so) no projeto; manter tudo em Java puro para maximizar compatibilidade.

---

## 4. Análise do Java, Gradle e Android SDK

### 4.1 Java (OpenJDK 17)

**Factos confirmados:**
- Instalado e funcional no Termux.
- Pode compilar e executar código Java puro (`javac`, `java`).

**Limitações para Android:**
- O Android SDK e o Android Gradle Plugin esperam, em geral, Java 11 ou 17 para o próprio Gradle, mas geram bytecode Java 8 para o dispositivo. Sem o SDK, o JDK sozinho não produz APKs.

### 4.2 Gradle

**Factos confirmados:**
- Não instalado (`gradle: not found`).
- Não há pacote `gradle` confirmado nos mirrors Termux atuais (mirror não selecionado).

**Análise de viabilidade local:**
- Mesmo que instalado, o Gradle sozinho não compila APKs Android; requer Android SDK completo.
- O Android SDK completo ocupa vários gigabytes; o dispositivo tem apenas ~1.9 GB livres.
- O Gradle daemon consome centenas de MB de RAM; o dispositivo tem apenas ~700 MB livres.
- Conclusão: instalar Gradle localmente é tecnicamente possível, mas **não viável** para compilar APKs neste dispositivo.

### 4.3 Android SDK

**Factos confirmados:**
- `ANDROID_HOME` e `ANDROID_SDK_ROOT` estão vazios.
- Não existem pastas `platform-tools`, `build-tools`, `platforms` no sistema.
- `android.jar` (API 30) não está presente.

**Consequências:**
- Não é possível gerar `R.java` a partir de recursos XML sem `aapt`/`aapt2` e `android.jar`.
- Não é possível converter bytecode Java para DEX sem `d8` ou `dx`.
- Não é possível assinar ou alinhar APKs sem `apksigner` e `zipalign`.

### 4.4 Recomendações

- **Não instalar Android SDK nem Gradle localmente.**
- Usar o modelo híbrido: desenvolvimento local no Termux (Git + Java puro) e compilação de APK na nuvem (GitHub Actions).

---

## 5. Alternativas para compilação do APK

### 5.1 Alternativa A — Build local manual no Termux (sem Gradle)

**Descrição:** Usar ferramentas avulsas (`aapt`, `d8`, `zipalign`, `apksigner`) + `javac` do OpenJDK 17.

| Prós | Contras |
|------|---------|
| Não depende de Gradle | Requer `aapt` (pacote Termux) + download avulso de `d8`, `zipalign`, `apksigner` |
| Não precisa de Android SDK completo | Espaço em disco crítico (1.9 GB) pode esgotar |
| Build offline após obtenção das ferramentas | Ferramentas nativas para ARMv7 no Termux são incertas/fragmentadas |
| | Processo manual, frágil, propenso a erros de versão |
| | Compilação lenta em ARMv7 |
| | Sem `adb` para instalação automática |

**Veredito:** Possível para um "Hello World", impraticável para projeto com múltiplas telas e recursos XML.

### 5.2 Alternativa B — GitHub Actions (CI/CD remoto, gratuito)

**Descrição:** O código é versionado no GitHub; um workflow compila o APK em runners Linux x86_64 na nuvem.

| Prós | Contras |
|------|---------|
| Zero consumo de espaço e RAM no Termux | Requer conta GitHub e ligação à internet |
| Android SDK e Gradle completos na nuvem | O APK não é instalado automaticamente no dispositivo (download manual via navegador) |
| Build rápido (runners potentes) | Limite de minutos gratuitos (2.000/min mês para repositórios públicos) |
| APK assinado automatizado via GitHub Secrets | |
| Workflow versionado e reproduzível | |

**Veredito:** Viável e recomendada para geração de APKs.

### 5.3 Alternativa C — Modelo híbrido (Desenvolvimento local + Build remoto)

**Descrição:** Código escrito e testado localmente (lógica pura Java com `javac`/`java`); push para GitHub; build do APK via GitHub Actions; instalação manual no Android 11.

| Prós | Contras |
|------|---------|
| Equilibra desenvolvimento local e build na nuvem | Loop de feedback do APK completo é mais lento que build local |
| Testes de unidade Java puro funcionam no Termux | Requer configuração inicial de GitHub Actions |
| Não sobrecarrega o ARMv7 | |
| Profissional e escalável | |

**Veredito:** **Alternativa recomendada** para este projeto.

---

## 6. Arquitetura recomendada para o Forex Lab

### 6.1 Padrão arquitetónico

MVP (Model-View-Presenter) com camada de repositório e SQLite local.

**Camadas:**

| Camada | Responsabilidade | Pacote Java sugerido |
|--------|------------------|----------------------|
| View | Atividades, Fragments, layouts XML, Views customizadas | `com.forexlab.ui` |
| Presenter | Lógica de apresentação, ponte View ↔ Model | `com.forexlab.presenter` |
| Model / Domain | Entidades de negócio, regras de trading | `com.forexlab.domain` |
| Repository | Acesso a dados (SQLite + API simulada) | `com.forexlab.data.repository` |
| Data Source | SQLiteOpenHelper, DAOs, cliente de API simulado | `com.forexlab.data.source` |
| Util | Helpers, calculadoras de risco, formatadores | `com.forexlab.util` |
| App | Application class, injeção manual simples | `com.forexlab.app` |

### 6.2 Regras de negócio fixas (não negociáveis)

- Simulação apenas — sem ordens reais.
- Risco por trade: 1–2%.
- Risk/reward mínimo: 1:2.
- Máximo 2 perdas por dia.
- Após 2% de drawdown, reduzir risco para 0,5%.
- Nunca inventar preços de mercado ao vivo.
- Nunca commitar chaves API ou passwords.

### 6.3 Dependências externas

- **Nenhuma biblioteca externa pesada** (Retrofit, Room, RxJava, Glide, etc.).
- Acesso a dados via `SQLiteOpenHelper` e consultas SQL diretas.
- Dados de mercado simulados/históricos locais; sem integração com Alpha Vantage sem chave do utilizador (nunca commitar chaves).

---

## 7. Estrutura de pastas e ficheiros

```
ForexLab/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/forexlab/
│   │   │   │   ├── app/
│   │   │   │   │   └── ForexLabApplication.java
│   │   │   │   ├── domain/
│   │   │   │   │   ├── Trade.java
│   │   │   │   │   ├── Position.java
│   │   │   │   │   ├── MarketSymbol.java
│   │   │   │   │   ├── Candle.java
│   │   │   │   │   ├── RiskRules.java
│   │   │   │   │   └── DailyStats.java
│   │   │   │   ├── data/
│   │   │   │   │   ├── repository/
│   │   │   │   │   │   ├── TradeRepository.java
│   │   │   │   │   │   ├── MarketRepository.java
│   │   │   │   │   │   └── AccountRepository.java
│   │   │   │   │   └── source/
│   │   │   │   │       ├── DatabaseHelper.java
│   │   │   │   │       ├── TradeDao.java
│   │   │   │   │       ├── MarketDao.java
│   │   │   │   │       └── ApiClient.java (simulado)
│   │   │   │   ├── presenter/
│   │   │   │   │   ├── DashboardPresenter.java
│   │   │   │   │   ├── MarketPresenter.java
│   │   │   │   │   ├── ChartPresenter.java
│   │   │   │   │   ├── TradePresenter.java
│   │   │   │   │   ├── RiskPresenter.java
│   │   │   │   │   └── SettingsPresenter.java
│   │   │   │   ├── ui/
│   │   │   │   │   ├── activities/
│   │   │   │   │   │   ├── MainActivity.java
│   │   │   │   │   │   ├── DashboardActivity.java
│   │   │   │   │   │   ├── MarketActivity.java
│   │   │   │   │   │   ├── ChartActivity.java
│   │   │   │   │   │   ├── TradeActivity.java
│   │   │   │   │   │   ├── HistoryActivity.java
│   │   │   │   │   │   └── SettingsActivity.java
│   │   │   │   │   ├── fragments/
│   │   │   │   │   │   ├── DashboardFragment.java
│   │   │   │   │   │   ├── MarketsFragment.java
│   │   │   │   │   │   ├── ChartFragment.java
│   │   │   │   │   │   ├── TradeFragment.java
│   │   │   │   │   │   ├── HistoryFragment.java
│   │   │   │   │   │   └── SettingsFragment.java
│   │   │   │   │   ├── adapters/
│   │   │   │   │   │   ├── SymbolAdapter.java
│   │   │   │   │   │   ├── TradeAdapter.java
│   │   │   │   │   │   └── CandleAdapter.java
│   │   │   │   │   └── views/
│   │   │   │   │       ├── CandlestickView.java
│   │   │   │   │       └── SmcAnalysisView.java
│   │   │   │   └── util/
│   │   │   │       ├── RiskCalculator.java
│   │   │   │       ├── PositionSizeCalculator.java
│   │   │   │       ├── DateUtils.java
│   │   │   │       ├── FormatUtils.java
│   │   │   │       └── Constants.java
│   │   │   └── res/
│   │   │       ├── layout/
│   │   │       ├── drawable/
│   │   │       ├── values/
│   │   │       ├── menu/
│   │   │       └── AndroidManifest.xml
│   │   └── test/
│   ├── build.gradle (opcional, somente se Gradle for adotado futuramente)
│   └── proguard-rules.pro
├── build-script/
│   └── build-apk.sh (script de compilação on-device sem Gradle — apenas se decidir tentar build local manual)
├── local.properties (sdk.dir — não commitar)
├── .gitignore
├── AGENTS.md
└── RELATORIO_FOREX_LAB.md
```

---

## 8. Dependências necessárias

### 8.1 Para desenvolvimento local (Termux)

| Dependência | Motivo | Estado |
|-------------|--------|--------|
| OpenJDK 17 (`javac`, `java`) | Compilar e testar lógica Java pura | ✅ Instalado |
| Git | Versionamento de código | ✅ Instalado |
| `termux-change-repo` | Configurar mirror para `pkg install` | Pendente |
| `termux-setup-storage` | Acesso a `/sdcard` para guardar APKs | Pendente |

### 8.2 Para compilação de APK (via GitHub Actions — na nuvem)

| Dependência | Motivo | Onde corre |
|-------------|--------|------------|
| Android SDK command line tools | Ferramentas de build Android | Runner GitHub Actions |
| Android Gradle Plugin | Compilação oficial de APK | Runner GitHub Actions |
| Gradle | Automação de build | Runner GitHub Actions |
| Keystore de assinatura | Assinar APK | GitHub Secret (base64) |

### 8.3 Para build local manual (não recomendado, apenas se Fase 0 for executada)

| Dependência | Motivo | Estado |
|-------------|--------|--------|
| `aapt` | Empacotar recursos e gerar `R.java` | Disponível no repo Termux, não instalado |
| `wget` / `curl` | Baixar `android.jar` e build-tools | Não instalado |
| `android.jar` (API 30) | Biblioteca Android para compilação | Não presente |
| `d8` | Converter `.class` para `.dex` | Não presente |
| `zipalign` | Alinhar APK | Não presente |
| `apksigner` | Assinar APK | Não presente |
| `keytool` (JDK) | Gerar keystore de debug | ✅ Presente (via OpenJDK 17) |

---

## 9. Plano de desenvolvimento por fases

| Fase | Objetivo | Entregável | Critério de conclusão |
|------|----------|------------|-----------------------|
| **Fase 0 — Preparação** | Configurar Termux, validar build mínimo | Script de build, "Hello World" APK | APK compila, assina e instala no dispositivo |
| **Fase 1 — Estrutura base** | Projeto, Manifest, resources, navegação principal | `AndroidManifest.xml`, `MainActivity`, `BottomNavigation` | App compila, instala e abre sem crash |
| **Fase 2 — Banco de dados** | SQLite para conta virtual, trades, histórico | `DatabaseHelper`, DAOs, repositórios | Inserir/consultar dados no SQLite funciona |
| **Fase 3 — Dashboard** | Saldo, equity, drawdown, estatísticas rápidas | `DashboardActivity`, `DashboardPresenter` | Exibe dados do banco corretamente |
| **Fase 4 — Mercados** | Lista de pares forex e ações | `MarketActivity`, símbolos estáticos | Lista renderizada com símbolo e preço |
| **Fase 5 — Gráficos** | Candlestick básico | `ChartActivity`, `CandlestickView` | Desenha candles a partir de dados |
| **Fase 6 — SMC/ICT** | Análise de estrutura (order blocks, FVG) | `SmcAnalysisView` | Overlay de SMC no gráfico |
| **Fase 7 — Trading virtual** | Abrir/fechar trades simulados com SL/TP | `TradeActivity`, `Trade`, `Position` | Trade afeta saldo e equity virtualmente |
| **Fase 8 — Gestão de risco** | Calculadora de posição, regras de 1-2%, drawdown | `RiskCalculator`, `RiskRules` | Bloqueia trade se violar regras |
| **Fase 9 — Histórico e estatísticas** | Lista de trades, performance | `HistoryActivity`, `TradeAdapter` | Exibe lista filtrável de trades |
| **Fase 10 — Ajustes e build final** | Configurações, assinatura final, regressão | `SettingsActivity`, APK final assinado | App estável, respeita todas as regras de trading |

**Duração estimada:** 24–30 dias úteis, considerando builds lentos no ARMv7 e testes manuais no dispositivo físico.

---

## 10. Problemas encontrados e respetivas soluções

### 10.1 Espaço em disco crítico (~1.9 GB livres)

**Problema:** Não há espaço para Android SDK completo + Gradle + dependências (vários GB necessários).

**Solução:** Não instalar SDK nem Gradle localmente. Usar build remoto via GitHub Actions. Desenvolver apenas com Git + Java puro no Termux.

### 10.2 RAM insuficiente (~700 MB livres, swap em uso)

**Problema:** O Gradle daemon e processos de build consomem mais RAM do que o disponível.

**Solução:** Evitar Gradle local. Executar testes de unidade Java puro com `javac`/`java` (leve). Deixar o build pesado para a nuvem.

### 10.3 Android SDK ausente

**Problema:** Sem `platform-tools`, `build-tools`, `platform-30`, `android.jar`.

**Solução:** Compilar APK via GitHub Actions (runner com SDK completo). Não tentar montar SDK no Termux.

### 10.4 Gradle ausente

**Problema:** `gradle: not found`.

**Solução:** Não instalar localmente. Usar Gradle apenas no GitHub Actions.

### 10.5 Arquitetura ARMv7 32-bit

**Problema:** Sem emulador Android; ferramentas nativas do SDK indisponíveis para Termux ARMv7; CPU limitada.

**Solução:** Testar no dispositivo físico Android 11. Manter código em Java puro, sem bibliotecas nativas (.so).

### 10.6 Mirror Termux não configurado

**Problema:** `pkg install` não funciona.

**Solução:** Executar `termux-change-repo` antes de qualquer instalação de pacote leve.

### 10.7 Sem `termux-setup-storage`

**Problema:** Sem acesso a `/sdcard` ou `~/storage`.

**Solução:** Executar `termux-setup-storage` para permitir guardar e transferir APKs.

### 10.8 Sem `adb`

**Problema:** Não é possível instalar APK gerado automaticamente a partir do Termux.

**Solução:** Baixar o APK via navegador do Android 11 (a partir do artefacto do GitHub Actions) e instalar manualmente.

---

## Resumo Executivo

**Situação:** O dispositivo (Android 11, ARMv7 32-bit, Termux, OpenJDK 17, 4 GB RAM) tem Java e Git disponíveis, mas falta Android SDK, Gradle, espaço em disco (~1.9 GB livres) e RAM livre (~700 MB) para compilação local de APKs.

**Problema central:** Compilar APKs Android localmente no Termux é inviável devido à ausência do Android SDK, falta de espaço, limitações de RAM e arquitetura ARMv7.

**Solução recomendada (modelo híbrido):**

1. **Desenvolver localmente** no Termux com Git e OpenJDK 17.
2. **Escrever lógica Java pura** (camadas domain, util, data source sem dependências Android) e testá-la com `javac`/`java` no Termux.
3. **Versionar código** com Git localmente.
4. **Fazer push** para um repositório no GitHub.
5. **Compilar o APK na nuvem** via GitHub Actions (runner x86_64 gratuito com Android SDK e Gradle completos).
6. **Assinar o APK** usando GitHub Secrets (keystore codificado em base64).
7. **Baixar o APK** no navegador do Android 11 e instalar manualmente no dispositivo físico.

**Não instalar nada ainda** no Termux além do que já existe (OpenJDK 17, Git). Quando estiver pronto para iniciar a implementação, deve-se configurar `termux-change-repo`, `termux-setup-storage`, criar o repositório GitHub e definir o workflow de build.

Este plano permite desenvolver uma aplicação Android nativa em Java profissional, organizada e funcional, respeitando todas as limitações do dispositivo ARMv7 sem computador.

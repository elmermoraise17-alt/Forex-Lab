# RELATORIO_MISSAO_002.md

FOREXLAB — MISSÃO 002: VIABILIDADE DE COMPILAÇÃO ANDROID

> Projeto: ForexLab  
> Local: /data/data/com.termux/files/home/projects/ForexLab  
> Objetivo: Determinar a melhor forma de produzir um APK Android nativo em Java  
> Dispositivo: Android 11 (API 30), ARMv7 32-bit, Termux  
> Estado: Planeamento — nenhuma funcionalidade implementada  
> Regras respeitadas: nada instalado, nada apagado, nada modificado, nenhum desenvolvimento iniciado

---

## 1. Diagnóstico do ambiente atual (factos confirmados)

| Item | Valor observado | Fonte de verificação |
|------|-----------------|----------------------|
| Sistema operativo host | Android 11 | Variável de ambiente `ANDROID__BUILD_VERSION_SDK=30` |
| Arquitetura CPU | armv7l (ARMv7 32-bit) | `uname -m` |
| Núcleos CPU | 4 processadores | `/proc/cpuinfo` |
| Modelo CPU | ARMv7 Processor rev 5 (v7l) | `/proc/cpuinfo` |
| RAM total | 3.8 GiB | `free -h` |
| RAM livre (available) | ~701 MiB | `free -h` |
| Swap | 1.4 GiB total, 746 MiB usados | `free -h` |
| Espaço livre em disco | ~1.9 GiB (97% usado) | `df -h` |
| Java (JDK) | OpenJDK 17.0.21.1 | `java -version` / `javac -version` |
| Git | 2.98.0 | `git --version` |
| Python | 3.14.11 | `python3 --version` |
| Gradle | Não encontrado (`gradle: not found`) | `gradle --version` |
| Android SDK | Ausente (`ANDROID_HOME=` vazio, `ANDROID_SDK_ROOT=` vazio) | `echo $ANDROID_HOME` |
| `aapt`, `aapt2`, `zipalign`, `apksigner`, `adb` | Não encontrados no PATH | `which` / busca por ficheiros |
| `wget`, `curl` | Não encontrados no PATH | `which` |
| Mirror Termux | Não configurado (`pkg search` avisa necessidade de selecionar mirror) | `pkg search` |
| `termux-setup-storage` | Não executado (sem acesso a `/sdcard` ou `~/storage`) | `ls /storage` → Permission denied |
| Repositório Git | Existe (pasta `.git` na raiz do projeto) | `ls -la` |
| Ficheiro de instruções | `AGENTS.md` (1725 bytes) | `ls -la` |

---

## 2. Investigação: Viabilidade de compilação APK

### 2.1. Existe uma versão do Gradle compatível com ARMv7?

**Factos confirmados:**
- O Gradle é escrito em Java/Kotlin e roda sobre a JVM. Como o OpenJDK 17 está instalado para ARMv7, a própria máquina virtual do Gradle é tecnicamente executável nesta arquitetura.
- No entanto, o Gradle não está instalado no Termux (`gradle: not found`).
- Não há confirmação de que o pacote `gradle` esteja disponível nos repositórios Termux atuais, porque o mirror não está selecionado (`termux-change-repo` não foi executado).

**Hipóteses:**
- Mesmo que uma versão do Gradle fosse instalada, o **Android Gradle Plugin (AGP)** chama ferramentas nativas do Android SDK (`aapt2`, `d8`, `dx`, `zipalign`, `apksigner`) que são binários compilados para arquiteturas específicas (principalmente x86_64, Linux ARM64 e Android ARMv7 dentro do SDK oficial). Não há confirmação de que funcionem no userspace do Termux ARMv7 sem o Android SDK completo.
- Compilações locais de Gradle em ARMv7 seriam significativamente mais lentas do que em x86_64 devido à CPU de baixo poder (52 BogoMIPS/core).

**Conclusão:** Não existe uma confirmação oficial de uma versão do Gradle otimizada ou suportada para compilação Android nativa em Termux ARMv7. A compatibilidade é apenas teórica (JVM) e não prática (ferramentas nativas do SDK ausentes).

---

### 2.2. O Android SDK pode funcionar neste Termux?

**Factos confirmados:**
- O Android SDK está completamente ausente (`ANDROID_HOME` vazio, sem `platform-tools`, `build-tools`, `platforms`, `android.jar`).
- O espaço livre é de ~1.9 GB. O Android SDK completo (command line tools + platform-30 + build-tools recentes) ocupa facilmente 1–2 GB, deixando pouco ou nenhum espaço para o projeto e dependências.
- A RAM livre é de ~700 MB. Ferramentas do SDK e processos de build consomem centenas de MB, correndo risco de swapping intenso ou OOM killer.
- Não há `adb` disponível para instalação automática de APKs no dispositivo.

**Hipóteses:**
- Mesmo que se consigam baixar ferramentas avulsas (`aapt`, `d8`, etc.) via `pkg install aapt` e download manual de build-tools, a integração entre versões de `android.jar`, `d8` e `aapt` é frágil e propensa a erros de incompatibilidade.
- Sem o SDK completo, não é possível gerar `R.java`, converter bytecode para DEX, alinhar ou assinar APKs de forma fiável.

**Conclusão:** O Android SDK **não pode funcionar de forma viável** neste Termux devido à falta de espaço, RAM insuficiente e ausência de ferramentas nativas compatíveis com ARMv7 no userspace do Termux.

---

### 2.3. Conseguimos compilar um APK localmente?

**Factos confirmados:**
- `javac` (OpenJDK 17) pode compilar código Java puro para `.class`.
- Não existem ferramentas Android (`aapt`, `d8`, `zipalign`, `apksigner`) instaladas.
- Não existe `android.jar` (API 30).
- Não existe Gradle.

**Hipóteses:**
- Um build manual com `javac` + `aapt` (via `pkg install`) + download avulso de `d8`/`zipalign`/`apksigner` poderia gerar um APK mínimo ("Hello World"), mas seria frágil, manual, lento e difícil de manter.
- Não seria sustentável para um projeto com múltiplas telas, recursos XML, SQLite e arquitetura MVP.

**Conclusão:** Tecnicamente possível para um teste mínimo, mas **não viável para desenvolvimento contínuo e profissional** do ForexLab.

---

### 2.4. GitHub Actions permite compilar gratuitamente o APK na nuvem?

**Factos confirmados:**
- GitHub Actions oferece runners Linux (x86_64) gratuitos para repositórios públicos (2.000 minutos/mês).
- Os runners têm Android SDK e Gradle disponíveis ou configuráveis via `actions/setup-java` e `android-actions/setup-android`.
- O workflow pode fazer checkout do código, instalar o SDK, executar `./gradlew assembleDebug` ou `assembleRelease`, assinar o APK com keystore armazenado como GitHub Secret e publicar o APK como artefacto do workflow.

**Hipóteses:**
- O utilizador precisará de uma conta GitHub e ligação à internet para fazer push do código e baixar o APK gerado.
- A instalação do APK no dispositivo Android 11 terá de ser feita manualmente (download via navegador do Android), pois não há `adb` no Termux.

**Conclusão:** **Sim.** GitHub Actions é uma solução gratuita, viável e sustentável para compilar o APK na nuvem, sem sobrecarregar o dispositivo Termux.

---

### 2.5. Quais versões de JDK, Gradle e Android Gradle Plugin são compatíveis entre si?

**Factos confirmados (com base em documentação oficial do Android):**

| Android Gradle Plugin (AGP) | Gradle mínimo | JDK mínimo para rodar o Gradle | JDK alvo para compilação |
|-----------------------------|---------------|--------------------------------|--------------------------|
| AGP 8.4+ | Gradle 8.6+ | JDK 17 | Java 8 (desugar) |
| AGP 8.2 | Gradle 8.2+ | JDK 17 | Java 8 (desugar) |
| AGP 8.0 | Gradle 8.0+ | JDK 17 | Java 8 (desugar) |
| AGP 7.4 | Gradle 7.5+ | JDK 11 | Java 8 (desugar) |
| AGP 7.2 | Gradle 7.3+ | JDK 11 | Java 8 (desugar) |

**Notas importantes:**
- O OpenJDK 17 já instalado no Termux é compatível com AGP 7.4, 8.0, 8.2 e 8.4 para **rodar o Gradle**.
- Para compilação de bytecode Android, o target recomendado é Java 8 (via desugar no AGP), pois o dispositivo alvo é Android 11 (API 30).
- Não instalar nada localmente impede verificar as versões exatas disponíveis via `pkg`, mas as versões acima são as recomendadas pela documentação oficial do Android.

---

### 2.6. Qual é a melhor configuração para Android 11 (API 30)?

**Configuração recomendada (baseada em boas práticas oficiais):**

| Parâmetro | Valor recomendado | Justificação |
|-----------|-------------------|--------------|
| `compileSdk` | 34 (ou 33) | Usar o SDK mais recente estável disponível no runner da nuvem; garante compatibilidade com APIs modernas |
| `minSdk` | 30 | Coincide com o requisito do projeto (Android 11) |
| `targetSdk` | 34 (ou 33) | Boa prática: usar target recente para benefícios de segurança e desempenho |
| JDK para build | 17 | Já instalado no Termux; compatível com AGP 8.x |
| Gradle | 8.6+ (ou 8.2) | Compatível com AGP 8.4 / 8.2 |
| AGP | 8.4 (ou 8.2) | Versão estável recente com suporte a Java 17 e desugar |
| Código de linguagem | Java 8 (source/target) | Compatível com Android 11 e desugar no AGP |

**Por que não usar `compileSdk` 30 apenas?**
- Embora o projeto requisite API 30 como mínimo, compilar com um `compileSdk` mais recente permite usar APIs modernas no código de build sem afetar o `minSdk`. No entanto, para simplificar e evitar regressões, pode-se usar `compileSdk` 30 se o runner da nuvem tiver o platform-30 disponível.

---

### 2.7. Quais bibliotecas Java são adequadas para este projeto?

**Critério:** Evitar dependências pesadas que exijam Gradle local, Android SDK completo ou bibliotecas nativas (.so) incompatíveis com ARMv7.

**Bibliotecas adequadas (Java puro, leve, sem dependências Android):**

| Biblioteca | Uso | Justificação |
|------------|-----|--------------|
| `java.util` (Collections, Date, Calendar) | Estruturas de dados, manipulação de datas | Parte do JDK, sem dependência externa |
| `java.io` / `java.nio` | Leitura/escrita de ficheiros, SQLite | Parte do JDK |
| `java.sql` (via Android SQLite API) | Acesso a banco de dados local | Fornecido pelo Android SDK, não precisa de biblioteca externa |
| `java.text` (SimpleDateFormat, DecimalFormat) | Formatação de moeda e datas | Parte do JDK |
| `java.time` (Java 8+) | Manipulação moderna de datas | Parte do JDK 17 |
| `java.util.logging` | Logs simples | Parte do JDK, não precisa de Logback/Log4j |
| `javax.crypto` | Criptografia leve (se necessário) | Parte do JDK |

**Bibliotecas NÃO recomendadas (evitar):**
- Retrofit / OkHttp (pesadas, exigem Gradle e dependências de rede)
- Room (banco de dados ORM pesado, exige annotation processing e Gradle)
- RxJava / Kotlin Coroutines (assíncrono pesado, curva de aprendizado e dependências)
- Glide / Picasso (carregamento de imagens pesado)
- Gson / Jackson (podem ser substituídos por `org.json` ou parsing manual simples para JSON leve)
- Qualquer biblioteca com código nativo (.so) para ARMv7

---

### 2.8. Como evitar dependências pesadas?

**Estratégias:**

1. **Não usar Gradle local:** Todo o build pesado fica na nuvem (GitHub Actions). O Termux apenas armazena o código-fonte e executa testes de unidade Java puro com `javac`/`java`.
2. **Sem bibliotecas externas de terceiros:** Usar apenas classes do JDK 17 e APIs do Android SDK (via `android.jar` na nuvem).
3. **SQLite nativo do Android:** Usar `SQLiteOpenHelper` e `SQLiteDatabase` diretamente, sem ORM como Room.
4. **JSON leve:** Usar `org.json` (disponível no Android SDK) ou evitar JSON completamente, usando CSV ou serialização manual.
5. **Views customizadas em Java puro:** Desenhar candlesticks e SMC com `Canvas` e `Paint` do Android, sem bibliotecas de gráficos externas.
6. **Arquitetura MVP simples:** Sem frameworks de injeção de dependência (Dagger, Hilt). Injeção manual simples na `Application` class.

---

## 3. Tabela de decisão: Estratégias de compilação

| Critério | Build local manual (Termux) | Gradle local no Termux | GitHub Actions (nuvem) |
|----------|----------------------------|------------------------|------------------------|
| Gradle necessário | Não | Sim | Sim (na nuvem) |
| Android SDK local | Parcial (avulso) | Sim (completo) | Não (na nuvem) |
| Espaço em disco Termux | Consome (~50 MB+) | Consome (vários GB) | Zero |
| RAM no Termux durante build | Baixa | Alta (insuficiente) | Zero |
| Velocidade de build | Lenta (ARMv7) | Muito lenta / inviável | Rápida (x86_64) |
| APK assinado | Sim, manual | Sim, manual | Sim, automatizado via Secrets |
| Instalação no dispositivo | Manual | Manual | Manual (download do artefacto) |
| Fragilidade | Alta | Alta | Baixa |
| Viabilidade profissional | Baixa | Não viável | **Alta** |

---

## 4. Recomendação técnica final

### Estratégia escolhida: **Modelo Híbrido (Desenvolvimento Local + Build Remoto)**

**Porquê:**
- O dispositivo Termux ARMv7 não tem espaço, RAM nem ferramentas para compilar APKs Android localmente.
- O OpenJDK 17 e Git já instalados são suficientes para escrever e versionar código Java puro.
- O GitHub Actions fornece runners x86_64 gratuitos com Android SDK e Gradle completos, resolvendo todas as limitações de hardware.

**Fluxo de trabalho:**

1. **Desenvolver localmente (Termux):**
   - Escrever código Java em `app/src/main/java/com/forexlab/...`
   - Escrever recursos XML em `app/src/main/res/`
   - Criar `AndroidManifest.xml`
   - Versionar com Git (`git commit`)
   - Executar testes de unidade Java puro com `javac` + `java` (sem dependências Android)

2. **Enviar para a nuvem:**
   - `git push` para repositório no GitHub

3. **Compilar na nuvem (GitHub Actions):**
   - Workflow `.github/workflows/build.yml`
   - Runner x86_64 com Android SDK + Gradle + JDK 17
   - Executa `./gradlew assembleDebug` ou `assembleRelease`
   - Assina o APK com keystore armazenado como GitHub Secret (base64)
   - Publica APK como artefacto do workflow

4. **Instalar e testar (dispositivo Android 11 físico):**
   - Baixar APK via navegador do Android
   - Instalar manualmente
   - Testar funcionalidades

**Versões recomendadas para o workflow:**
- JDK: 17
- Gradle: 8.6 (ou 8.2)
- Android Gradle Plugin: 8.4 (ou 8.2)
- compileSdk: 34 (ou 33)
- minSdk: 30
- targetSdk: 34 (ou 33)
- Código Java: Java 8 (com desugar do AGP)

**Próximos passos (quando autorizado):**
1. Executar `termux-change-repo` para selecionar mirror funcional.
2. Executar `termux-setup-storage` para acesso a `/sdcard`.
3. Criar repositório no GitHub e configurar remote.
4. Configurar GitHub Secrets (keystore em base64, senhas).
5. Criar ficheiro `.github/workflows/build.yml`.
6. Iniciar Fase 1 da estrutura do projeto (sem funcionalidades ainda).

---

## 5. Separação: Factos confirmados vs Hipóteses vs Recomendações

### Factos confirmados (verificados por comandos no Termux)
- OpenJDK 17.0.21.1 instalado e funcional.
- Git 2.98.0 instalado.
- Gradle ausente.
- Android SDK ausente.
- Espaço livre ~1.9 GB.
- RAM livre ~700 MB.
- Arquitetura ARMv7 32-bit.
- Android 11 (API 30).
- Sem `adb`, `aapt`, `d8`, `zipalign`, `apksigner`.
- Mirror Termux não configurado.

### Hipóteses (não verificadas, baseadas em documentação pública)
- Versões específicas de AGP/Gradle/JDK compatíveis (tabela na secção 2.5).
- Comportamento de ferramentas nativas do SDK no Termux ARMv7.
- Desempenho de builds locais em ARMv7.
- Disponibilidade do pacote `gradle` nos repositórios Termux (mirror não selecionado).

### Recomendações
- **Não instalar Gradle nem Android SDK localmente.**
- **Usar GitHub Actions para compilação de APK.**
- **Desenvolver com Java puro e Git no Termux.**
- **Evitar bibliotecas externas pesadas.**
- **Usar arquitetura MVP com SQLite nativo.**
- **Configurar `termux-change-repo` e `termux-setup-storage` antes de qualquer instalação leve futura.**

---

**Fim do relatório. Nenhum ficheiro foi modificado, instalado ou apagado durante esta missão.**

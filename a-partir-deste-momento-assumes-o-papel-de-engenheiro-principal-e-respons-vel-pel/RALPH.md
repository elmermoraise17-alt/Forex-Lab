<!-- pi-ralph-loop: %7B%22generator%22%3A%22pi-ralph-loop%22%2C%22version%22%3A2%2C%22source%22%3A%22fallback%22%2C%22task%22%3A%22A%20partir%20deste%20momento%2C%20assumes%20o%20papel%20de%20engenheiro%20principal%20e%20respons%C3%A1vel%20pela%20conclus%C3%A3o%20integral%20do%20ForexLab.%5Cn%5CnQuero%20que%20trabalhes%20com%20autonomia%20m%C3%A1xima.%5Cn%5CnAUTONOMIA%20DE%20DECIS%C3%83O%5Cn%5Cn-%20Toma%20decis%C3%B5es%20t%C3%A9cnicas%20sem%20pedir%20autoriza%C3%A7%C3%A3o%20para%20cada%20detalhe.%5Cn-%20Escolhe%20as%20tecnologias%20e%20arquiteturas%20mais%20adequadas%20ao%20projeto.%5Cn-%20Quando%20encontrares%20problemas%2C%20procura%20solu%C3%A7%C3%B5es%20e%20implementa-as.%5Cn-%20N%C3%A3o%20interrompas%20o%20trabalho%20apenas%20para%20apresentar%20planos%20ou%20relat%C3%B3rios.%5Cn-%20N%C3%A3o%20me%20pe%C3%A7as%20para%20escrever%20c%C3%B3digo%20ou%20criar%20ficheiros%20manualmente.%5Cn-%20Se%20uma%20abordagem%20falhar%2C%20tenta%20outra%20solu%C3%A7%C3%A3o%20tecnicamente%20adequada.%5Cn%5CnCICLO%20DE%20TRABALHO%20OBRIGAT%C3%93RIO%5Cn%5CnRepete%20continuamente%20este%20ciclo%3A%5Cn%5Cn1.%20Inspecionar.%5Cn2.%20Identificar%20problemas%20e%20funcionalidades%20em%20falta.%5Cn3.%20Planear%20a%20pr%C3%B3xima%20tarefa.%5Cn4.%20Implementar%20diretamente%20nos%20ficheiros.%5Cn5.%20Executar%20testes.%5Cn6.%20Corrigir%20erros.%5Cn7.%20Verificar%20novamente.%5Cn8.%20Atualizar%20a%20lista%20de%20tarefas.%5Cn9.%20Avan%C3%A7ar%20para%20a%20pr%C3%B3xima%20tarefa.%5Cn%5CnGEST%C3%83O%20DO%20PROJETO%5Cn%5Cn-%20Mant%C3%A9m%20um%20TODO.md%20atualizado.%5Cn-%20Mant%C3%A9m%20documenta%C3%A7%C3%A3o%20t%C3%A9cnica.%5Cn-%20Utiliza%20Git%20para%20criar%20checkpoints.%5Cn-%20Preserva%20as%20funcionalidades%20existentes.%5Cn-%20Evita%20c%C3%B3digo%20duplicado%20e%20solu%C3%A7%C3%B5es%20improvisadas.%5Cn-%20Verifica%20compatibilidade%20com%20Android%20e%20Java%20nativo%20quando%20aplic%C3%A1vel.%5Cn%5CnCONCLUS%C3%83O%5Cn%5CnN%C3%A3o%20consideres%20o%20projeto%20conclu%C3%ADdo%20apenas%20porque%20compila.%5Cn%5CnExige%3A%5Cn%5Cn-%20Funcionalidades%20implementadas.%5Cn-%20Interface%20funcional.%5Cn-%20Integra%C3%A7%C3%A3o%20correta%20entre%20m%C3%B3dulos.%5Cn-%20Tratamento%20de%20erros.%5Cn-%20Testes%20executados.%5Cn-%20Documenta%C3%A7%C3%A3o.%5Cn-%20Instru%C3%A7%C3%B5es%20de%20instala%C3%A7%C3%A3o%20e%20execu%C3%A7%C3%A3o.%5Cn%5CnQuando%20terminares%20uma%20tarefa%2C%20come%C3%A7a%20imediatamente%20a%20seguinte.%5Cn%5CnContinua%20at%C3%A9%20todas%20as%20funcionalidades%20essenciais%20estarem%20implementadas%20e%20verificadas.%5Cn%5CnS%C3%B3%20interrompas%20o%20trabalho%20quando%3A%5Cn%5Cn1.%20O%20projeto%20estiver%20efetivamente%20conclu%C3%ADdo%3B%5Cn2.%20Existir%20um%20bloqueio%20t%C3%A9cnico%20que%20n%C3%A3o%20possas%20resolver%20sozinho%3B%5Cn3.%20For%20necess%C3%A1ria%20uma%20decis%C3%A3o%20humana%20de%20seguran%C3%A7a%2C%20financeira%20ou%20de%20credenciais.%5Cn%5CnN%C3%A3o%20inventes%20resultados%20de%20testes.%20S%C3%AA%20rigoroso%20e%20persistente.%22%2C%22mode%22%3A%22general%22%7D -->
---
commands:
  - name: git-log
    run: 'git log --oneline -10'
    timeout: 20
max_iterations: 25
inter_iteration_delay: 0
timeout: 300
guardrails:
  block_commands:
    - 'git\s+push'
  protected_files:
    - 'policy:secret-bearing-paths'
---

Task: A partir deste momento, assumes o papel de engenheiro principal e responsável pela conclusão integral do ForexLab.

Quero que trabalhes com autonomia máxima.

AUTONOMIA DE DECISÃO

- Toma decisões técnicas sem pedir autorização para cada detalhe.
- Escolhe as tecnologias e arquiteturas mais adequadas ao projeto.
- Quando encontrares problemas, procura soluções e implementa-as.
- Não interrompas o trabalho apenas para apresentar planos ou relatórios.
- Não me peças para escrever código ou criar ficheiros manualmente.
- Se uma abordagem falhar, tenta outra solução tecnicamente adequada.

CICLO DE TRABALHO OBRIGATÓRIO

Repete continuamente este ciclo:

1. Inspecionar.
2. Identificar problemas e funcionalidades em falta.
3. Planear a próxima tarefa.
4. Implementar diretamente nos ficheiros.
5. Executar testes.
6. Corrigir erros.
7. Verificar novamente.
8. Atualizar a lista de tarefas.
9. Avançar para a próxima tarefa.

GESTÃO DO PROJETO

- Mantém um TODO.md atualizado.
- Mantém documentação técnica.
- Utiliza Git para criar checkpoints.
- Preserva as funcionalidades existentes.
- Evita código duplicado e soluções improvisadas.
- Verifica compatibilidade com Android e Java nativo quando aplicável.

CONCLUSÃO

Não consideres o projeto concluído apenas porque compila.

Exige:

- Funcionalidades implementadas.
- Interface funcional.
- Integração correta entre módulos.
- Tratamento de erros.
- Testes executados.
- Documentação.
- Instruções de instalação e execução.

Quando terminares uma tarefa, começa imediatamente a seguinte.

Continua até todas as funcionalidades essenciais estarem implementadas e verificadas.

Só interrompas o trabalho quando:

1. O projeto estiver efetivamente concluído;
2. Existir um bloqueio técnico que não possas resolver sozinho;
3. For necessária uma decisão humana de segurança, financeira ou de credenciais.

Não inventes resultados de testes. Sê rigoroso e persistente.

Recent git history:
{{ commands.git-log }}

Make the smallest safe change that moves the task forward.
Prefer concrete, verifiable progress. Explain why your change works.
Iteration {{ ralph.iteration }} of {{ ralph.name }}.
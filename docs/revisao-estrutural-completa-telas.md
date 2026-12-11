# Segunda passagem estrutural — telas

18/10/2026. Organização e comportamento; acabamento visual definitivo não iniciado.
Capturas dispensadas pelo usuário. Medium Phone não utilizado; somente Android SDK
isolado `Ampara_Integrada35`, API 35, armazenamento persistente preservado.

| Tela | Estado anterior / alteração desta passagem | Evidência |
|---|---|---|
| Splash | Centralizados nome, progresso indeterminado e Carregando; removidos progresso simulado e espera artificial. Callback de restauração preservado. | Build e passagem pelo início nos testes de Activity. Alinhamento ainda sujeito à revisão visual humana. |
| Onboarding | Cinco etapas com perguntas solicitadas; máscara brasileira com edição/cursor; escolha de uso próprio ou configuração para outra pessoa na mesma etapa 5. Removidas escolhas técnicas online; nenhuma criação remota automática. | Testes de máscara/edição, ajuda, e-mail e conclusão real como cuidador e assistido, com releitura Room e recriação. |
| Login | Já correto; mantido sem alterações. | Login/logout e troca A→B→A exercitados. |
| Cadastro / Termos | Termos existentes abertos em modo leitura, sem aceite automático; retorno mantém formulário e senha em memória. Margens/teclado e alinhamento inferior ajustados. | Teste específico verifica retorno, campos, senha e checkbox; consentimento persistido também coberto no fluxo autenticado. |
| Home | Atalhos fixos, limite de três e ausência de Ara já corretos. Mensagem vazia única; última atividade usa somente registro real com estado conhecido. | Teste de acessibilidade exercita lista maior que três e atalhos; Planner usa os mesmos registros locais. Resumo de última atividade sem teste visual específico. |
| Agenda / criação | Navegação anterior/data/próximo em uma linha; textos simplificados; botão + reservado acima da barra inferior, sem sobrepor cartões. Preferência de canal retirada da Agenda e preservada em Ajustes. Horário normalizado já correto e mantido. | CRUD e confirmação reais com releitura Room; testes JVM de horário. |
| Histórico | Terminologia de lembretes; retirado texto técnico de origem do registro; estado junto ao conteúdo para evitar compressão lateral. | Histórico após confirmação/exclusão no teste Planner. Datas, snapshots e regras não alterados. |
| Ajustes | Retirada entrada Identidade online, inclusive Opções avançadas. Integração, sessão remota e cofre preservados. | Navegação de assistido/cuidador; inspeção do menu. Não testada recuperação online nesta etapa. |
| Dados Pessoais | E-mail ausente já visível; removida reserva vazia de mensagem sob Nome, uniformizando espaçamento. | Edição com persistência e papel inalterado, troca de contas e recriação. |
| Acessibilidade | Auto-save, recomendações e personalização já implementados; preservados. | Teste dirigido dos cinco perfis, erro/retry, troca de conta e recriação. |

## Arquivos desta passagem

`TelaSplash.kt`, `TelaOnBoarding.kt`, `TelaDeCadastro.kt`,
`TelaPoliticaPrivacidade.kt`, `TelaHome.kt`, `TelaAgenda.kt`,
`TelaHistoricoAgenda.kt`, `ProjecaoPlanner.kt`, `TelaPerfil.kt`,
`TelaDadosPessoais.kt`, `AmparaNavHost.kt` e componente visual
`PermissoesAlarmes.kt` (somente localização/visibilidade do botão do canal).
Testes: `SegundaPassagemUiTest`, `TelefoneOnboardingTest` no arquivo
`OnboardingEmailTest.kt`, atualização de textos/fluxo nos testes dirigidos existentes.
Alterações anteriores do workspace foram preservadas; não correspondem todas a esta passagem.

## Validação

- `:app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest`: aprovado.
- **85 testes JVM, zero falhas/erros**; inclui máscara 10/11 dígitos e mapeamento do cursor.
- **10 testes Android aprovados**: nove na execução dirigida e um adicional de
  onboarding assistido → Room → Home → recriação. Sessão inválida, login/logout,
  isolamento, Cadastro/Termos, máscara/e-mail, Planner e cinco perfis cobertos.
- Logs locais: `.gradle/estrutura2/build-final.log`, `test-apk.log`, `android.log`,
  `test-assistido-build.log` e `assistido.log`.
- `git diff --check`: aprovado. `git status` conferido; alterações prévias preservadas.

## Limites e preservação

Sem novas capturas, acabamento de cores, sons ou desenvolvimento da Ara.
Nenhuma operação Supabase, alteração de Room v8/migração, autenticação ou motor
de alarmes. Sem limpeza, desinstalação ou reset. Fixtures fictícias dos testes
ficam isoladas por proprietário; testes de Activity restauram a sessão anterior.
TalkBack manual, percepção física e revisão visual humana permanecem pendentes.
Configuração para outro assistido não possui novo teste ponta a ponta nesta passagem;
os caminhos de uso próprio e cuidador foram exercitados. Não houve novo ensaio de
morte de processo; foi validada recriação de Activity, sem equivaler os dois cenários.
Não iniciar outra etapa automaticamente.

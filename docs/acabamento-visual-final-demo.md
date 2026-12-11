# Acabamento visual final — demonstração

18/10/2026. Somente aparência/UX; fluxos, dados e arquitetura preservados.

## Revisão posterior solicitada pelo usuário

- Ajuda do e-mail em caixa azul e controle ouvir/parar com fundo destacado.
- Home com atalhos equivalentes (sem Agenda aparentando seleção) e última
  atividade em cartão, preservando título, estado e horário fornecidos pelos dados.
- Telefone brasileiro de 10/11 dígitos em Dados Pessoais usa a mesma máscara do
  onboarding; representação visual não altera o valor enviado ou as restrições de
  edição de credencial. Formatos legados/internacionais não são truncados.
- Acessibilidade sem textos de auto-save/sucesso e explicações retiradas pelo
  usuário; erros/retry mantidos. Nomes dos perfis curtos, chaves persistidas intactas;
  orientação de TalkBack em painel azul e Sinais de interação sem texto auxiliar.
- Observações com label único, três linhas e alinhamento dentro do formulário.
- Evidências desta revisão em `.gradle/ajustes-demo/`. As 20 capturas abaixo e seu
  manifesto documentam a entrega anterior, antes desta revisão pontual.
- Build e 86 JVM aprovados; nove casos Android aprovados considerando a rechecagem
  isolada de e-mail. Esse caso falhou inicialmente ao localizar o erro e passou
  sem mudança de código ao ser repetido; instabilidade não foi atribuída a causa
  comprovada. Logs inicial e de rechecagem preservados. `git diff --check` aprovado.

## Refinamentos

- Azul acolhedor, fundo claro levemente azulado, cartões brancos e divisórias
  suaves. Tema escuro com azul claro de melhor contraste. Alto contraste preservado.
- Formas Material unificadas (campos/controles/cartões/diálogos); fonte acessível
  existente e suas escalas preservadas. Hierarquia por peso, cor e espaçamento.
- Splash mais leve; progresso fino sem espera adicional. Onboarding com seleção
  delimitada por borda, rádio e cor, progresso mais legível e prévia intacta.
- Cadastro preserva layout central, olho nos campos e força contextual; aceite
  dos Termos em superfície própria. Termos e Login recebem apenas tema compartilhado.
- Home: Agenda como ação tonal, Histórico secundário, ícones e cartões com maior
  respiro; limite de três e atalhos antes da rolagem preservados, sem Ara.
- Agenda: data em superfície delimitada; cartões com bordas discretas e estados
  preservados. Formulário de lembrete com contorno suave; horário/recorrência intactos.
- Histórico: melhor distância entre título, estado e datas. Ajustes com títulos
  de menu mais claros e saída visualmente secundária. Dados Pessoais com orientação
  curta. Acessibilidade com borda explícita na seleção e espaço nos switches.
- Cuidador com cartões e separadores coerentes; Rede de Apoio usa o cabeçalho
  compartilhado e painel de indisponibilidade, sem habilitar integração remota.
- Navegação inferior com indicador tonal e texto/ícone selecionados contrastantes.
- Barras do sistema e fundo da janela acompanham o tema; corrigidos ícones claros
  em fundo claro e faixas claras em alto contraste escuro, verificados nas imagens.

## Arquivos

Tema: `ModoClaro.kt`, `ModoEscuro.kt`, `Theme.kt`. Compartilhados:
`MainTopAppBar.kt`, `BarraInferiorNavegacao.kt`. Telas: Splash, Onboarding, Cadastro,
Home, Agenda, CriarTarefa, Histórico, Perfil, DadosPessoais, Acessibilidade,
HomeScreenApoio e TelaRede. Nenhum arquivo de backend, Room ou motor de alarmes.

Testes/capturas: `AcabamentoVisualTest`, `DemoPublicaTest`, `CapturasDemo` e hooks
opcionais em testes locais existentes. Capturas habilitadas apenas com argumento
instrumentado `capturasDemo=true`, usando fixtures sintéticas isoladas.

## Validação

- `:app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest` aprovados.
- **86 JVM**, zero falhas: contraste ≥4,5:1 para os pares de texto/botão amostrados
  nos quatro modos. Isso não afirma conformidade de todos os elementos do app.
- **12 casos Android dirigidos aprovados**; os quatro fluxos geradores de capturas
  foram reexecutados e aprovados após os ajustes finais. CRUD/horário, histórico,
  onboarding, Cadastro/Termos, papéis e auto-save/isolamento exercitados.
- **20 capturas reais inspecionadas**, incluindo todas as telas solicitadas,
  Home com lembretes e estado vazio, alto contraste e tema escuro.
  [Índice e origem das imagens](capturas-demo-final/README.md), com distinção
  explícita entre navegação com Room e componentes em Activity de teste.
- [Manifesto SHA-256](capturas-demo-final/manifesto.json) identifica APKs/imagens;
  resultados Android sanitizados preservados na mesma pasta.
- `git diff --check` aprovado; alterações anteriores do workspace preservadas.
- Logs locais em `.gradle/demo-final/`; SDK isolado `Ampara_Integrada35`, API35.

## Limites

Sem novas funcionalidades, sons, Ara, Auth, Supabase, SQL, sincronização ou alarmes.
Sem alteração de Room v8, limpeza de dados ou reset. Sessão anterior restaurada
pelos testes com Activity; fixtures sintéticas preservadas, sem misturar proprietários.
TalkBack manual, percepção sonora/tátil e matriz multiversão não repetidos nesta
passagem visual. Capturas são evidência de renderização e apoiam a revisão humana;
não representam validação física de acessibilidade.
Não iniciar outra etapa automaticamente.

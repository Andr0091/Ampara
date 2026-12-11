# Acessibilidade contínua no onboarding

18/10/2026. Escopo local; Room v8, identidades e dados preservados.

## IMPLEMENTADO

- Entrada sem perfil selecionado: prévia clara, alto contraste, fonte extra grande
  e alvos ampliados. Continuar exige escolha explícita; nada é gravado nesta etapa.
- Reutilizado `ConfiguracoesAcessibilidade.recomendada` e `AmparaTheme`, sem estado
  global de prévia: padrão = média/sem contraste extra; idoso = grande; auditivo =
  média e informação textual; visual = extra grande/alto contraste; motor = grande.
  Inicial, idoso, visual e motor usam mínimo de 64 dp; padrão/auditivo mantêm 48 dp.
- Perfil, respostas e etapa em `rememberSaveable`; avançar/voltar não reaplica o
  modo inicial. A fonte do sistema continua sendo respeitada pelo Compose.
- Perfil selecionado fornece feedback tátil nativo (visual com sinal de pressão
  longa), respeitando controles Android. Não se alteram preferências táteis/sonoras
  previamente salvas de usuários nem se promete vibração física no emulador.
- Leitura mínima nativa de perguntas públicas, sem ler nome, telefone, e-mail ou
  senha. Automática no modo inicial/idoso/visual, manual disponível aos demais;
  parar suspende a leitura automática durante o fluxo. Sem fala por recomposição.
- Consulta leitor de tela/exploração por toque; bloqueia fala própria e interrompe
  a fila quando detectado. Orientação abre configurações de acessibilidade, sem
  ativar TalkBack. TTS libera recursos ao sair, interrompe em segundo plano e
  informa falta de voz portuguesa sem impedir navegação.
- Prévia aninhada no onboarding: Login/Cadastro não a recebem; sair limpa perfil
  provisório e volta à etapa inicial se retornar pelo mesmo fluxo público.
- Gravação mantém `UsuarioViewModel.concluirOnboarding` → Repository/DAO com
  transação e releitura integral, UUID/credenciais preservados → sessão → Home.
  Erro mantém a etapa para retry. Recarregadas as preferências também quando o
  onboarding conclui para um UUID já existente, sem depender de troca de sessão.
- Cuidador novo recebe padrão; cuidador existente conserva suas preferências,
  sem copiar o preset destinado ao assistido. Acessibilidade posterior intacta.

## Arquivos

`TelaOnBoarding.kt`, `LeituraOnboarding.kt`, `AmparaNavHost.kt` e manifestação de
visibilidade de serviços TTS no `AndroidManifest.xml` (sem nova permissão).
Testes dirigidos: `OnboardingAcessibilidadeTest`, `CuidadorFluxoTest`,
`OnboardingEmailUiTest`, `SegundaPassagemUiTest`.

## Validação e limites

Build aprovado, **85 JVM e 11 Android dirigidos aprovados**. Testes verificam
fonte renderizada nos cinco perfis e etapas, mínimo motor de 64 dp, restauração
saveable, erro de conclusão, Room/Home/recriação e não transferência ao cuidador;
regressão de Cadastro, e-mail e isolamento/auto-save também aprovada.
Verificação complementar aprovada do Cadastro com tipografia padrão após sair da
prévia e do retorno a um novo onboarding sem seleção: reexecução do caso afetado,
sem contar como novo caso distinto. `git diff --check` aprovado.
logs em `.gradle/onboarding-acessivel/`. Somente SDK isolado API35, instalação
incremental, sem limpeza, desinstalação, testes Supabase ou contas remotas.

Recriação simulada por `StateRestorationTester` não equivale a morte de processo;
recriação real da Activity também exercitada pelo fluxo de assistido/cuidador.
Erro de conclusão foi injetado no callback da UI; isso não comprova falha física
de armazenamento. Não houve corrupção ou falha de I/O induzida no banco persistente.

O emulador possui `GoogleTtsService` instalado (consulta somente leitura); isso
não comprova voz portuguesa disponível nem audição efetiva.

PENDENTE: TalkBack real com TTS concorrente, audição/vibração físicas, instalação
sem motor TTS e medição quadro a quadro da transição de tema para Home. Proteções
de indisponibilidade/leitor foram implementadas, mas não equivalem a ensaio manual.
A leitura é exclusiva do onboarding, sem Ara, arquivos sonoros ou serviços próprios.

Referência da implementação: [TextToSpeech Android](https://developer.android.com/reference/android/speech/tts/TextToSpeech)
e [AccessibilityManager](https://developer.android.com/reference/android/view/accessibility/AccessibilityManager).
Não iniciar outra etapa automaticamente.

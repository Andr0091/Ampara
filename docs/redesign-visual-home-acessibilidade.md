# Reorganização estrutural — Home e acessibilidade

18/10/2026. Primeira passagem estrutural; acabamento visual definitivo NÃO iniciado.
Estrutura implementada e validada localmente; aguarda revisão do usuário.

## IMPLEMENTADO

- Home: atalhos Agenda/Histórico fixos antes da rolagem; até três lembretes reais
  do dia e acesso à lista completa. Um único estado vazio. Bloco grande da Ara removido.
- Por retificação do usuário, FAB da Ara RETIRADO. Não reintroduzido na navegação
  inferior; código existente da Ara permanece preservado, sem desenvolvimento funcional.
- Assistido: Início, Agenda, Histórico, Ajustes. Cuidador: Início, Rede de Apoio,
  Ajustes. Histórico marca sua própria aba; grade de fonte extra grande preservada.
- Cabeçalho compartilhado nas telas principais e nos formulários alterados;
  Voltar desabilitado durante gravação. Sem alteração da paleta ou fonte base.
- Acessibilidade: fonte, contraste, tema e perfil aplicam e salvam a cada escolha;
  não há botão Salvar. Sinais de interação continuam com commit por conta.
  Feedback discreto após confirmação; erro reverte a prévia e oferece retry.
- Seleção explícita de perfil recomenda fonte grande para idoso/motor, extra grande
  com contraste para visual, média para padrão/auditivo. Tema escolhido é preservado.
  Ajustes manuais posteriores prevalecem; restaurar a conta não reaplica recomendações.
  Motor mantém 64 dp; perfil auditivo preserva feedback visual; TalkBack é manual.
- Horário: eliminado o preenchimento automático no terceiro dígito que corrompia
  a digitação seguinte; valor normalizado ao confirmar e horários inválidos rejeitados.
- Agenda limpa a mensagem transitória ao sair. IDs técnicos deixaram de ocupar os
  cartões; UUIDs, identidade de ocorrências, datas e confirmações permanecem nos dados.
- Dados Pessoais sempre mostra campo de e-mail, com ausência explicada e sem permitir
  alteração de credencial sem verificação. Cadastro mostra critérios e força indicativa
  da senha; regras de autenticação não mudaram.
- Identidade online recolhida em Opções avançadas. Integração, SQL e sincronização
  não alterados. Voz/Ara permanecem indisponíveis nos comportamentos suspensos.

## Arquivos

Telas: TelaHome, TelaAgenda, TelaHistoricoAgenda, TelaCriarTarefa,
TelaAcessibilidadePerfil, TelaDadosPessoais, TelaPerfil, TelaDeCadastro,
HomeScreenApoio. Compartilhados: MainTopAppBar, BarraInferiorNavegacao e AmparaNavHost.
Helper de horário: EntradaHorario.kt. Testes: RedesignUxTest, AcessibilidadeUiTest
(atualizado para a nova regra), RedesignFormularioTest, RedesignProcessoTest.
Driver dirigido: scripts/tests/redesign-estrutura.py.

## VALIDAÇÃO

- Build `:app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest` aprovado.
- **81 JVM**, zero falhas/erros/ignorados (3 novos de horário e recomendações).
- **8 execuções Android aprovadas**, no mesmo Ampara_Integrada35 (API35): 6 casos
  funcionais e 2 fases de novo processo. Criar/editar/confirmar/excluir Planner,
  histórico preservado, cadastro/sessão, cuidador, 5 perfis e auto-save com erro/retry.
- Fonte/contraste/tema e dados de A preservados após alternar para B; personalização
  manual não reaplicada por restauração. Recriação e novo PID confirmaram preferências.
- Medição semântica real: atalhos Home >=64 dp, controles amostrados da Agenda
  >=48 dp e Voltar motor >=64 dp. Sem overlay; não se afirma medição de todos os controles.
- `git diff --check` aprovado. Evidências finais em [evidencias-redesign](evidencias-redesign/resumo.json),
  com logs sanitizados, contagens e SHA-256 dos APKs/capturas.
- Três ajustes do harness: assinatura JUnit, toque sem rolagem em diálogo e expectativa
  da rota após recriação. Falhas iniciais preservadas em .gradle/redesign; não contadas
  como aprovações. Nenhuma operação de backend remoto foi necessária.
- [Nove capturas do emulador](capturas-redesign/README.md), somente fixtures locais;
  revisadas por inspeção visual. Mostram estrutura, não acabamento definitivo.

## Preservação e próximos passos

Room v8 e migrações intactos; sem limpeza ou desinstalação. Sessão anterior restaurada
após os testes; registros fictícios adicionados permanecem isolados por proprietário.
AVD35 encerrado normalmente com armazenamento preservado.
Nenhuma mudança em Supabase, autenticação, motor de alarmes ou autorização remota.
Som/vibração físicos e TalkBack manual não são comprovados por emulador sem áudio.
Avaliar as capturas e aprovar a estrutura antes do acabamento visual definitivo.
Não iniciar outra etapa automaticamente.

## Correção posterior — e-mail na etapa 4 do onboarding

Por solicitação do usuário, Próximo exige formato válido e domínio exato gmail.com,
outlook.com ou hotmail.com. Campo vazio, formato incorreto e domínios semelhantes
mantêm a etapa 4 com erro no campo. Espaços externos/maiúsculas são normalizados.
Não se verifica existência ou propriedade da caixa postal; nenhuma chamada remota.
A opção explícita Não sei meu e-mail → Continuar cadastro sem e-mail permanece
para uso offline. A regra é somente do onboarding, sem alterar login de contas existentes.

Arquivos: TelaOnBoarding.kt; OnboardingEmailTest e OnboardingEmailUiTest; caminhos
sem e-mail dos testes CuidadorFluxoTest/RestauracaoLocalUiTest ajustados.
Build aprovado, **83 JVM e 3 Android API35** aprovados (2 testes da etapa 4 e regressão
do cuidador); diff check limpo. A suíte multifásica antiga de restauração não foi
reexecutada. [Evidência Android](evidencias-redesign/onboarding-email-android.txt).

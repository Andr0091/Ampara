# Continuidade atual do Ampara

## Cinco usuários fictícios Supabase autorizados — 19/10/2026

Criados e confirmados remotamente `Teste Ampara 01` a `Teste Ampara 05`, via Auth
anônimo e INSERT/SELECT mínimo reais. Autorização expressa posterior à pendência
registrada abaixo; nenhum outro usuário foi criado. Sessão principal preservada;
cinco cofres de teste privados, isolados e cifrados, com journal para não duplicar.
Nenhum SQL/RLS foi alterado. Ensaio pelo motor/repositório (não pela UI), aprovado
em 29 s. A prova completa UI + Worker após reconexão continua separada.
[Evidências e limites](cadastro-supabase-final.md#autorização-adicional-e-cinco-usuários-reais-fictícios).
Não repetir signup nem apagar cofres. Não iniciar outra etapa.

## Cadastro mínimo Supabase — 19/10/2026

**IMPLEMENTADO / PARCIAL na validação real:** escolha online desmarcada no Cadastro
normal e no onboarding; commit cifrado antes da navegação e envio pelo WorkManager.
Splash/Application já retomavam a fila e não mudaram. Preservadas autorizações
anteriores; cofre de A nunca cedido a B. Corrigida espera do commit local por HTTP
em andamento e protegidos resultados tardios após suspensão/revisão.
Builds e 93 JVM aprovados; Cadastro offline até Home/recriação, opção explícita,
SELECT real do perfil existente e bloqueio da fixture com nome divergente validados.
**PENDENTE:** autorizar uma nova identidade fictícia para provar INSERT pelo novo fluxo
e retomada positiva online. Solicitação apresentada, sem autorização recebida nesta execução.
Nenhum signup remoto, SQL ou migração executado. Três fixtures locais de teste foram
preservadas; sessão original, pedido anterior e rede do AVD27 restaurados.
[Relatório e limites](cadastro-supabase-final.md). Não iniciar outra etapa.

## Vídeos reais para o pitch — 19/10/2026

Nove clipes MP4 verticais, 720×1280/30 fps, 5,47–19,97 s, e prévia opcional de
99,03 s em [videos/pitch-ampara](../videos/pitch-ampara/README.md). Brutos e evidências
preservados; todos os fluxos pela MainActivity, contas/lembretes criados somente UI.
Cadastro local Helena e onboarding local Ana são caminhos distintos. Confirmação,
Termos, perfis e auto-save conferidos no Room; nenhuma identidade remota criada.
Sessão original e ajustes temporários do AVD restaurados; preferências iniciais
da fixture Helena restauradas pela UI. Sem alterações em produção ou dados anteriores.
[Relatório](video-pitch-capturas.md). Captação no Ampara_Integrada35 persistente.
Sem áudio; os clipes não substituem narração/gravação dos quatro integrantes.
Não iniciar outra tarefa automaticamente.

## Ajustes visuais solicitados após revisão no Medium Phone

18/10/2026: ajuda de e-mail e orientação TalkBack em painel azul; ouvir/parar com
fundo. Agenda sem preenchimento de seleção na Home; última atividade em cartão.
Telefone brasileiro em Dados Pessoais com máscara visual, sem alterar credencial.
Acessibilidade com labels curtos e sem textos de auto-save/sucesso/explicações
retirados pelo usuário; erros/retry preservados. Observações alinhado ao formulário,
com label curto e três linhas. Build, 86 JVM e nove casos Android aprovados contando
rechecagem isolada de e-mail (falha inicial preservada, causa não comprovada).
Logs em `.gradle/ajustes-demo/`. Capturas do acabamento anterior mantidas como histórico.
Sem alteração de dados, Room, autenticação ou backend. Não iniciar outra etapa.

## Acabamento visual final — demonstração

18/10/2026: refinados paleta clara/escura, formas, cartões, seleção, menus,
atalhos da Home e navegação. Alto contraste/escalas preservados; barras do sistema
acompanham o tema. Fluxos e dados intactos; sem backend, Ara ou sons novos.
Build, 86 JVM e 12 Android dirigidos aprovados; quatro fluxos rechecados na versão
final. [20 capturas e evidências](capturas-demo-final/README.md) e
[relatório curto](acabamento-visual-final-demo.md). Somente AVD isolado API35,
sem limpeza ou desinstalação. Revisão humana do acabamento e validações físicas
continuam separadas. Não iniciar outra etapa automaticamente.

## Acessibilidade contínua — onboarding

18/10/2026: prévia somente no onboarding, inicialmente ampliada/alto contraste,
sem perfil pré-selecionado; presets reutilizados e mantidos entre cinco etapas.
Room continua confirmando persistência; cuidador não herda preset do assistido.
Leitura de perguntas via TTS nativo com controle ouvir/parar, detecção de leitor
de tela e descarte ao sair. Nada de Ara, Supabase ou nova migração.
Build, 85 JVM e 11 Android dirigidos aprovados; limites de voz/TalkBack físicos
no [relatório](acessibilidade-continua-onboarding.md). Somente SDK isolado API35,
sem limpeza. Não iniciar outra etapa automaticamente.

## Cadastro — senha e layout

18/10/2026: visibilidade independente nos dois campos, força somente após digitar,
fraca bloqueada, média laranja/forte verde permitidas sob validações existentes.
Formulário centralizado e dica curta. Build, 85 JVM e três Android API35 aprovados;
sem alteração de autenticação/dados. [Relatório](cadastro-senha-ux.md).

18/10/2026 — segunda passagem estrutural das telas.

Histórico anterior preservado integralmente em
[outros/CONTINUIDADE_AMPARA.md](outros/CONTINUIDADE_AMPARA.md).
Relatório vigente: [revisao-estrutural-completa-telas.md](revisao-estrutural-completa-telas.md).

- Implementação: onboarding em cinco etapas, máscara brasileira, Termos reais no
  Cadastro com retorno sem perda de campos, Agenda reorganizada, Histórico com
  linguagem simplificada e Identidade online retirada da interface de Ajustes.
- Primeira passagem preservada: atalhos fixos da Home, até três lembretes,
  acessibilidade com aplicação imediata/auto-save e recomendações por perfil.
- Ara sem FAB/bloco/novo atalho; funcionalidades suspensas preservadas.
- Sem alteração de paleta definitiva, Room v8, autenticação, Supabase,
  sincronização ou motor de alarmes. Contenção remota continua vigente.
- Ambiente desta passagem: somente SDK isolado `Ampara_Integrada35`, API35,
  `.gradle/integrada-avds`; serial `emulator-5564`. Usuário cancelou Medium Phone
  e dispensou capturas. Não limpar dados, desinstalar ou resetar AVDs.
- Build de app/testes aprovado; 85 JVM sem falhas; dez testes Android dirigidos
  aprovados, incluindo onboarding assistido → Room → Home e recriação de Activity.
- Evidências locais em `.gradle/estrutura2/`. Sem testes remotos ou suíte geral.
- Pendentes: revisão humana da estrutura, TalkBack manual, acabamento definitivo
  somente após nova autorização. Não iniciar outra etapa automaticamente.

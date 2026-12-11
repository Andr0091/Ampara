# Gravações do pitch — 19/10/2026

**Entregue:** nove clipes MP4 independentes, 720×1280, H.264/30 fps, sem áudio.
[Arquivos, durações e brutos](../videos/pitch-ampara/README.md).

| Arquivo | Duração | Fluxo real |
|---|---:|---|
| 01-home.mp4 | 7,47 s | Abertura com sessão local válida e navegação |
| 02-criar-lembrete.mp4 | 8,47 s | Criação e retorno à Agenda, com releitura do Room |
| 03-historico.mp4 | 6,70 s | Confirmação manual, horário real e Histórico |
| 04-configuracoes.mp4 | 13,00 s | Ajustes, Dados Pessoais e retorno |
| 05-acessibilidade.mp4 | 9,47 s | Perfis e mudança real de fonte/contraste |
| 05b-contraste-tema.mp4 | 8,70 s | Contraste e claro/escuro, com auto-save |
| 06-sair-da-conta.mp4 | 5,47 s | Logout e retorno público, sem apagar conta |
| 07-cadastro.mp4 | 19,80 s | Cadastro normal, Termos/aceite e Home |
| 08-onboarding.mp4 | 19,97 s | Cinco etapas e Home com perfil Idoso persistido |

## Captação e comprovação

- AVD persistente **Ampara_Integrada35, API35**, serial 5564; `adb shell screenrecord`.
  Versão recompilada do código vigente (commit base registrado no manifesto), Home
  com atalhos neutros, cartão de última atividade e sem Ara. Sem edição de produção.
- Todas as cenas pela **MainActivity**, navegação e campos reais. Nenhuma conta ou
  lembrete foi criado por SQL/DAO: o roteiro somente consultou Room para conferir.
- Duas contas locais fictícias: Helena (Cadastro) e Ana (onboarding). Cadastro
  exige e-mail, portanto foi usado domínio reservado `example.invalid`, offline.
  A senha aleatória não foi revelada ou incluída nas evidências.
- Aceite dos Termos, credencial protegida, dois lembretes e confirmação de
  “Tomar medicamento — 14:00” conferidos no Room. Horário de confirmação é real;
  não houve alteração do relógio ou conclusão automática por vencimento.
- Cadastro normal conclui e oferece personalização; onboarding é caminho público
  alternativo. Os clipes respeitam essa diferença, sem simular continuidade entre contas.
- Preferências iniciais de Helena restauradas pela UI após a demonstração. Ana
  conserva Idoso/fonte grande ao concluir. Sessão anterior do AVD restaurada.
- Retomada apenas da cena 04: o retorno era curto na primeira tomada. Usou-se a
  fixture Ana já criada pela UI, retomando sua sessão local fora da cena; não se
  demonstra autenticação nessa tomada. Seus dados foram comparados e não alterados.

## Validação do material

- Builds debug e AndroidTest aprovados; roteiro integrado e retomada 04 aprovados.
  Não foi executada suíte geral de testes ou integração remota.
- MP4 finais e prévia decodificados integralmente pelo FFmpeg 7.0.2, sem erros.
  Quadros iniciais/intermediários/finais inspecionados: ações nos destinos corretos,
  alterações visíveis, estados finais legíveis e senhas mascaradas. Amostras de
  cada clipe são distintas; não são arquivos pretos ou congelados integralmente.
- FFmpeg instalado isoladamente em `.gradle/pitch-tools`, via imageio-ffmpeg 0.6.0.
  Versões finais: pequenos cortes iniciais e prolongamento do último quadro real
  para leitura, sem alterar velocidade das interações ou inventar transições.
- Brutos completos mantidos em `videos/pitch-ampara/brutos/`; prévia opcional de
  99,03 s em `previa.mp4`. Manifesto contém duração, origem, cortes e SHA-256.
- Logs locais `.gradle/pitch/`; roteiros em `scripts/pitch/` e
  `PitchGravacaoTest.kt`. Os eventos posteriores a “fim” no primeiro JSON são
  preparação fora da câmera; não foram usados como evidência de conteúdo do clipe.

## Preservação e limites

Sem limpeza, desinstalação, reset, alteração de Room/auth/alarmes ou código de
produção. Contas/fixtures existentes preservadas; somente dados fictícios novos
pela UI. Captação offline, nenhuma identidade ou operação administrativa Supabase.
Wi-Fi/dados e indicação de toques restaurados a 1/1/ausente, como antes.

Nenhum áudio, música ou narração: o controle de leitura é mostrado visualmente;
não se afirma captura/audição de TTS. Não ficou clipe obrigatório pendente.
Revisão editorial final e inserção no vídeo dos quatro integrantes ficam com a equipe.
Não iniciar outra tarefa automaticamente.

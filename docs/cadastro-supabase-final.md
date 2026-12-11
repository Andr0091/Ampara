# Cadastro mínimo no Supabase — 19/10/2026

## Implementação

**IMPLEMENTADO:** adesão opcional, inicialmente desmarcada, no Cadastro normal e
na etapa 5 do onboarding: “Salvar também meu perfil básico online.” O texto informa
os dados enviados e que a identidade temporária não permite recuperação por e-mail/senha.
Os caminhos locais já existentes foram preservados: Cadastro conclui a conta e oferece
personalização; onboarding mantém suas cinco etapas. Não foi introduzido login remoto.

Após a confirmação/releitura existente do usuário no Room (e do aceite dos Termos no
Cadastro), a sessão local é estabelecida. A escolha é gravada no mesmo cofre cifrado,
em IO, antes de liberar a navegação. Não há chamada Supabase nessa preparação:
WorkManager recebe o pedido em segundo plano, com a restrição de rede já existente.
O diálogo técnico que aguardava o resultado remoto no onboarding foi retirado.

Sem nova adesão, grava-se a decisão local somente se não houver decisão/pedido/vínculo
anterior. Uma autorização válida não é revogada pelo valor inicial desmarcado.
Erros do cofre/agendamento não apagam a conta; o aviso não afirma sucesso online.
Falha no enqueue conserva o pedido cifrado, recuperável na próxima abertura/sessão.
Um teste reproduziu espera indevida do commit local pelo mutex mantido durante HTTP de
outra conta. O motor agora serializa os envios separadamente dos commits locais e só
aplica resultados à mesma revisão ENVIANDO. A guarda passada ao repositório também
interrompe as próximas etapas após suspensão/revisão do pedido. Não há segundo motor
ou nova persistência.

A inicialização já chama `sincronizacao.iniciar()` e observa usuário/sessão; Application,
MainActivity, SessaoManager e Splash não precisaram de mudanças.

**Limite preservado:** um dono remoto protegido por instalação. Se B autorizar enquanto
A ocupa o cofre, o pedido de B fica duravelmente BLOQUEADO, com aviso e uso local
permitido. Não se troca, apaga ou empresta a sessão de A. Resolver múltiplas sessões
remotas na mesma instalação não integra este escopo.

## Contrato e segurança

INSERT exclusivamente em `usuarios`: `id`, `id_local`, `nome`, `papel`,
`onboarding_concluido`; confirmação por SELECT de `id,id_local`. DTO e serviço atuais
correspondem aos grants do SQL 02 revisado/aplicado, documentados anteriormente.
UID Auth e UUID Room continuam distintos. O serviço valida o UID da sessão antes
do acesso; as guardas de conta, reserva anterior ao signup e releitura após resposta
incerta foram reutilizadas. Nenhuma senha, hash, telefone, e-mail ou dado sensível é
incluído no payload. Não houve mudança de SQL, grants, RLS, tabelas sensíveis,
Room v8, autenticação local, alarmes ou layout fora da escolha opcional.

## Verificações desta execução

**VALIDADO:** `:app:assembleDebug`, `:app:testDebugUnitTest` (93 testes, zero falhas),
`:app:assembleDebugAndroidTest` e `git diff --check`. APK final instalado com `-r`
no AVD persistente Ampara_Integrada27 (API 27, porta 5586), sem limpeza de dados.

| Cenário | Evidência e alcance |
|---|---|
| Cadastro normal somente local | Android real, offline: UI → Room → Termos → decisão LOCAL cifrada → Home; Activity recriada conserva usuário e dados |
| Adesão opcional | Dois testes Compose: inicialmente desmarcada, ida/volta aos Termos, escolha do onboarding restaurada após recriação |
| Associação remota | Supabase real: restauração e SELECT confirmam o mesmo UID remoto/UUID Room já existentes; nenhuma nova identidade |
| Pedido offline | Cofre real: pedido PENDENTE confirmado; novo processo e reconexão preservam vínculo |
| Retomada da fixture antiga | Negativa validada: seu nome foi alterado na execução integrada anterior; snapshot autorizado diverge e o Worker bloqueia o pedido corretamente. Perfil real continua legível pelo próprio titular |
| Timeout/resposta perdida/retry | JVM com backend simulado: reserva antes do Auth, releitura após INSERT incerto, idempotência e serialização da fila |
| A/B e autorização anterior | JVM: preservação da decisão anterior, bloqueio de cofre de outra conta, fila de A não enviada por B; Android: conta local nova não recebe vínculo de A |
| Home independente de HTTP | Android offline e JVM com resposta remota retida: commit local de B não espera A; suspensão não permite signup subsequente nem sobrescrita por resposta tardia |
| Payload | JVM confere exatamente cinco campos; serviço de identidade usa somente `usuarios`; tabelas sensíveis não foram chamadas |
| Criação nova autorizada e reconexão positiva | **PENDENTE real**; aprovadas com backend simulado. Não confundir com SELECT de perfil já existente |

Quatro execuções no APK final aprovaram (dois casos offline e dois online);
os dois testes de adesão passaram antes da última correção interna do motor, sem
mudança posterior nessas telas. Repetições anteriores não são casos novos.
A primeira tentativa Android falhou no helper de rolagem do botão de diálogo, corrigido
somente no teste. Outra aguardou 150 s indevidamente pela conclusão da fixture com
nome divergente; o ensaio posterior confirmou o bloqueio esperado, sem mudar seu nome.
Os testes JVM reproduziram a retenção do mutex e a necessidade de interromper a
operação após suspensão; ambas foram corrigidas e a suíte final passou.

[Evidências sanitizadas e hashes](evidencias-cadastro-supabase/resultados.json).
Logs operacionais mantidos em `.gradle/cadastro-*.log`. Os testes criaram três contas
**somente locais**, fictícias e com e-mails distintos; todas foram preservadas, inclusive
a criada na tentativa que falhou depois do commit. Sessão anterior, pedido original da
fixture remota e conectividade original (Wi-Fi/dados ligados) foram restaurados.
Nenhuma identidade remota nova, exclusão de dados ou operação administrativa ocorreu.

Para reproduzir os testes de interface: executar apenas `CadastroSupabaseTest` com
AndroidJUnitRunner. Os ensaios `CadastroLocalFluxoTest`/`CadastroPerfilExistenteTest`
exigem `-e avdIsolado Ampara_Integrada27`. `CadastroRetomadaExistenteTest` exige fases
`-e fase offline` (rede desativada) e `-e fase reconectar` (rede restaurada, novo processo),
nessa ordem; não repetir a primeira se o journal indicar fase pendente. Não executar
suítes remotas antigas que possam conter signup.

## Arquivos

Produção: `ui/screens/auth/TelaDeCadastro.kt`,
`ui/screens/auth/onboarding/TelaOnBoarding.kt`, `ui/navigation/AmparaNavHost.kt`,
`viewmodel/IdentidadeOnlineViewModel.kt`, `sincronizacao/MotorIdentidade.kt`,
`sincronizacao/SincronizacaoIdentidade.kt`.
Testes: `IdentidadeOnlineTest.kt`, `CadastroSupabaseTest.kt`,
`CadastroLocalFluxoTest.kt`, `CadastroPerfilExistenteTest.kt`,
`CadastroRetomadaExistenteTest.kt`.

## Limites de aprovação

A integração de uma conta nova só pode ser declarada validada remotamente após
um INSERT real pelo fluxo autorizado. A solicitação de autorização específica para
uma nova identidade fictícia foi apresentada; sem resposta afirmativa não haverá
signup de teste. Releitura/retomada de um perfil já existente não equivale à prova de
criação de uma nova identidade. Não iniciar outras etapas.

## Autorização adicional e cinco usuários reais fictícios

Em 19/10/2026 o usuário autorizou expressamente a criação de **cinco** usuários
fictícios. **VALIDADO REMOTAMENTE:** `Teste Ampara 01`, `Teste Ampara 02`,
`Teste Ampara 03`, `Teste Ampara 04` e `Teste Ampara 05`. Para cada um, Auth
anônimo, INSERT mínimo em `usuarios` e SELECT próprio confirmaram UUIDs distintos
e vínculo correto. Todos possuem papel `assistido`; não há senha/e-mail remoto.

Execução pelo teste dirigido `CincoUsuariosSupabaseTest`, no AVD27 persistente,
utilizando Motor/Repository/SDK reais e sessões comuns de cliente. Não foi criação
pela interface: este ensaio não substitui a prova completa Cadastro UI → fila →
reconexão automática. Nenhum Worker paralelo foi criado para as fixtures.

Os cinco slots têm journal persistente e cofres separados em diretório privado
`noBackupFilesDir/cinco-usuarios-supabase-20261019/slot-N`, protegidos pelo Keystore.
Não exportar os cofres. Reserva anterior ao Auth impede signup duplicado após
interrupção; não executar novamente para fabricar outros cinco usuários.
A sessão, dono e vínculos da instalação principal permaneceram intactos. Não houve
SQL administrativo, alteração de RLS nem envio para tabelas sensíveis.

`assembleDebugAndroidTest` aprovado; ensaio real aprovado em 29 s (um teste,
cinco perfis). A primeira compilação do novo teste detectou propriedade inexistente
no SDK; corrigida usando o verificador já existente, antes de qualquer signup.
[Evidência sanitizada](evidencias-cadastro-supabase/cinco-usuarios-confirmados.json).
No Dashboard, consultar **Table Editor → public.usuarios** e filtrar os nomes acima.
Os cinco UIDs também aparecem em **Authentication → Users** como anônimos.

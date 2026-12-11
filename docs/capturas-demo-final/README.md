# Capturas finais — Ampara

Este pacote preserva a entrega de acabamento original. Ajustes posteriores de
ajuda, botões, última atividade, telefone e Acessibilidade estão registrados no
[relatório vigente](../acabamento-visual-final-demo.md); não foram substituídas
estas imagens nem seu manifesto histórico.

Android real no AVD isolado API35; somente fixtures fictícias. Imagens inspecionadas
para conferir destino, legibilidade e ausência de credenciais. Conteúdo rolável
continua abaixo da área capturada; não são imagens de páginas completas.

| Tela | Captura |
|---|---|
| Splash | [01](01-splash.png) |
| Onboarding inicial ampliado | [02](02-onboarding-1-inicial.png) |
| Onboarding com perfil padrão | [03](03-onboarding-1-padrao.png) |
| Onboarding e-mail | [04](04-onboarding-4.png) |
| Onboarding etapa 5 | [05](05-onboarding-5.png) |
| Cadastro | [06](06-cadastro.png) |
| Termos | [07](07-termos.png) |
| Home com seis lembretes, resumo limitado a três | [08](08-home-assistido.png) |
| Agenda | [09](09-agenda.png) |
| Criar lembrete | [10](10-criar-lembrete.png) |
| Histórico com confirmação persistida | [11](11-historico-concluido.png) |
| Ajustes | [12](12-ajustes.png) |
| Dados Pessoais | [13](13-dados-pessoais.png) |
| Acessibilidade — perfis | [14](14-acessibilidade-perfis.png) |
| Home cuidador | [15](15-home-cuidador.png) |
| Rede de Apoio indisponível | [16](16-rede-apoio.png) |
| Histórico com horários vencidos, sem confirmação inventada | [17](17-historico-atrasados.png) |
| Alto contraste escuro e fonte grande | [18](18-acessibilidade-alto-contraste.png) |
| Motor e tema escuro | [19](19-acessibilidade-motor.png) |
| Home vazia | [20](20-home-vazia.png) |

## Origem e reprodução

- 08–19: navegação real da MainActivity, com Room e sessão de fixtures locais;
  11 contém confirmação efetiva produzida pelo teste Planner. Nenhuma pessoa real.
- 01–07 e 20: componentes reais em Activity de teste, com entradas sintéticas.
  Splash mantém seu callback sem saída apenas no harness para capturar o estado;
  o app não recebeu atraso artificial. A Home vazia usa uma lista vazia de teste;
  essa imagem, isoladamente, não comprova recuperação de dados pelo Room.
- Testes geradores: `DemoPublicaTest`, `AcessibilidadeUiTest`, `PlannerUiTest` e
  `CuidadorFluxoTest#onboardingCuidadorConfiguracoesRedeERecriacao`.
- Executar no AVD isolado com argumentos instrumentados
  `-e avdIsolado Ampara_Integrada35 -e capturasDemo true`. Arquivos do dispositivo:
  `/sdcard/Android/data/com.example.ampara/files/demo-final/`. A nomenclatura do
  harness é reorganizada conforme este índice após a coleta.
- APKs/capturas identificados por SHA-256 em `manifesto.json`; logs de execução
  em `.gradle/demo-final/`. Nenhum teste de rede/Supabase foi executado.

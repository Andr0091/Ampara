# Ampara

Aplicativo Android para organizar lembretes de medicamentos e compromissos, com foco na autonomia de pessoas idosas e pessoas com deficiência.

Desenvolvido como **projeto final do curso de Desenvolvimento de Sistemas**, o Ampara reúne organização de rotina, armazenamento local e ajustes de acessibilidade em uma interface construída com Kotlin e Jetpack Compose.

**Status:** em desenvolvimento. As funcionalidades disponíveis e os limites da versão atual estão descritos abaixo.

## Sobre o projeto

A proposta é facilitar tarefas do dia a dia: cadastrar uma rotina, consultar o que está previsto, registrar a realização de uma tarefa e adaptar a apresentação do aplicativo às necessidades de cada pessoa.

O funcionamento principal é local: os dados são armazenados no aparelho com Room. A integração online é opcional e não é necessária para experimentar o cadastro local, a agenda e as configurações.

## Funcionalidades

- Cadastro e login locais, com persistência de sessão.
- Onboarding em cinco etapas para configurar o perfil inicial.
- Criação e edição de lembretes de medicamentos e compromissos.
- Agenda, confirmação de tarefas e histórico de ocorrências.
- Alarmes e notificações locais, conforme as permissões do Android.
- Perfil e edição de dados pessoais.
- Ajustes de tamanho de fonte, contraste, tema e feedback.
- Leitura das perguntas do onboarding com o serviço de voz do Android.
- Fluxos de uso pelo próprio usuário ou de configuração para outra pessoa.

## Tecnologias

| Área | Tecnologias |
| --- | --- |
| Linguagem | Kotlin |
| Interface | Jetpack Compose e Material 3 |
| Navegação | Navigation Compose |
| Estado e tarefas assíncronas | ViewModel, Coroutines e Flow |
| Persistência local | Room |
| Injeção de dependências | Hilt |
| Alarmes e trabalho em segundo plano | AlarmManager e WorkManager |
| Integração online opcional | Supabase Auth e PostgREST |
| Testes | JUnit e ferramentas de teste Android |
| Build | Gradle Kotlin DSL e KSP |

As versões das dependências ficam em [gradle/libs.versions.toml](gradle/libs.versions.toml) e [app/build.gradle.kts](app/build.gradle.kts).

## Como funciona

As telas exibem o estado dos ViewModels e encaminham as ações para os repositórios. A persistência local usa DAOs e entidades Room; os alarmes e a sincronização têm componentes próprios.

```mermaid
flowchart TD
    UI["Telas em Jetpack Compose"] --> VM["ViewModels"]
    VM --> R["Repositórios"]
    R --> DB["Room: dados locais"]
    R --> S["Serviço de identidade online"]
    S -. "Configuração própria e autorização do usuário" .-> SB["Supabase opcional"]
```

O cadastro confirma a gravação local antes de concluir a navegação. Quando há configuração de servidor e autorização explícita, o trabalho de identidade online pode ser processado em segundo plano. Essa integração não representa sincronização completa da agenda ou da rede de apoio.

## Estrutura do projeto

```text
app/
├── src/main/
│   ├── java/com/example/ampara/
│   │   ├── alarmes/          # Agendamento, permissões e recebimento de alarmes
│   │   ├── data/
│   │   │   ├── local/        # Banco Room, sessão, DAOs e entidades
│   │   │   ├── remote/       # Serviço e armazenamento da identidade online
│   │   │   └── repository/   # Operações de acesso aos dados
│   │   ├── di/               # Módulos de injeção de dependências
│   │   ├── model/            # Modelos, enumerações e regras de domínio
│   │   ├── seguranca/        # Tratamento de credenciais locais
│   │   ├── sincronizacao/    # Fila e processamento da identidade online
│   │   ├── ui/
│   │   │   ├── components/   # Componentes compartilhados
│   │   │   ├── navigation/   # Rotas e integração entre telas
│   │   │   ├── screens/      # Cadastro, rotina, perfil e rede de apoio
│   │   │   └── theme/        # Cores, tipografia e acessibilidade
│   │   └── viewmodel/        # Estado e ações das telas
│   └── res/                  # Ícones, imagens, textos e recursos Android
└── src/test/                 # Testes locais de regras e comportamentos

gradle/                       # Wrapper e catálogo de dependências
```

## Executar localmente

### Requisitos

- Android Studio compatível com as versões de Gradle e Android Gradle Plugin do projeto.
- JDK 21 para o Gradle.
- Android SDK 36.
- Emulador ou aparelho com Android 8.0 (API 26) ou superior.

### Android Studio

1. Baixe ou clone o repositório e abra a pasta que contém `settings.gradle.kts`.
2. Instale os componentes de SDK solicitados e aguarde a sincronização do Gradle.
3. Selecione um aparelho ou emulador e execute o módulo `app`.
4. No aplicativo, siga o cadastro ou onboarding local.

O Android Studio configura o caminho do SDK em `local.properties`. A primeira compilação precisa de acesso à internet para obter as dependências.

### Terminal

Com o SDK configurado no ambiente ou em `local.properties`:

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

No Windows, use `gradlew.bat`. O APK de depuração é gerado em `app/build/outputs/apk/debug/`.

Para receber lembretes, conceda as permissões de notificações e de alarmes quando solicitadas. A leitura em voz depende do serviço de síntese de voz instalado no aparelho.

## Configuração online

O uso local funciona sem configurar um servidor. A identidade online opcional lê os campos `SUPABASE_URL` e `SUPABASE_PUBLISHABLE_KEY` do arquivo `local.properties`, ignorado pelo Git. Um modelo sem credenciais está disponível em [local.properties.example](local.properties.example).

A configuração exige URL HTTPS, chave de cliente publicável (`sb_publishable_`) e um servidor com Auth e políticas compatíveis com [ServicoSupabaseIdentidade.kt](app/src/main/java/com/example/ampara/data/remote/ServicoSupabaseIdentidade.kt). A identidade é solicitada somente com autorização explícita do usuário.

A implementação online atual se limita à identidade mínima. Pareamento, compartilhamento com cuidadores e sincronização completa da rotina continuam indisponíveis.

## Repositório principal e distribuição pública

Este é o projeto principal. Configurações locais de desenvolvimento e acesso ao servidor permanecem fora do versionamento. Para disponibilizar uma cópia pública, use a distribuição preparada separadamente, com configuração de servidor vazia e identificador de aplicativo próprio.

O `.gitignore` exclui caches, configurações de máquina, credenciais, bancos locais, builds e material interno. Regras de exclusão não removem arquivos já presentes no histórico Git.

## Estado atual e próximos passos

| Recurso | Situação |
| --- | --- |
| Cadastro, sessão e dados locais | Implementados |
| Agenda, lembretes e histórico local | Implementados |
| Configurações de perfil e acessibilidade | Implementadas |
| Identidade online mínima | Opcional; depende de configuração e autorização |
| Pareamento e compartilhamento remoto com cuidadores | Indisponíveis na versão atual |
| Recuperação de senha local | Ainda não disponível |
| Ara | Tela e histórico local; respostas atuais predefinidas, sem serviço de conversação integrado |

O projeto continua em evolução. A presença de uma tela ou de um modelo de dados não significa que o respectivo serviço remoto esteja disponível. Validações de acessibilidade em dispositivos físicos continuam fazendo parte do trabalho.

## Equipe e contexto acadêmico

- **Curso:** Desenvolvimento de Sistemas.
- **Trabalho:** projeto final de curso.
- **Integrantes:** a preencher.
- **Instituição:** a preencher.
- **Orientação:** a preencher.
- **Ano de apresentação:** a preencher.
- **Contato:** a preencher.

## Licença

Consulte os termos da **PolyForm Noncommercial License 1.0.0** em [LICENSE.MD](LICENSE.MD).

# Arquitetura e Organização do Projeto Ampara

O Ampara utiliza uma arquitetura simples e direta baseada na seguinte cadeia:

```
Model → Entity → DAO → Repository → ViewModel → UI

```

> **Diretriz de Design:** Nem toda funcionalidade precisa passar por todas essas etapas. A estrutura deve conter somente o que for estritamente necessário para o funcionamento do aplicativo. Não serão utilizados, neste momento, DTOs, Mappers, Use Cases ou camadas adicionais.

## 1. Organização Geral

A estrutura principal de pacotes do projeto é organizada da seguinte forma:

```
com.example.ampara
│
├── model
│
├── data
│   ├── local
│   │   ├── database
│   │   ├── dao
│   │   └── entity
│   │
│   └── repository
│
├── di
│
└── ui

```

O motivo dessa organização é a **separação de responsabilidades**. Cada pasta representa o tipo de função que o código exerce, e não simplesmente o tipo do arquivo.

## 2. Camada `model`

Contém os **Models**, que representam os conceitos e dados gerais utilizados pela aplicação.

**Exemplos de Models:**

* `Usuario`

* `Lembrete`

* `Consentimento`

* `RedeApoio`

* `TokenPareamento`

Um **Model** descreve o conceito que o aplicativo entende em alto nível.

```
data class Usuario(
    val id: String,
    val nome: String,
    val sobrenome: String
)

```

> **Por que na raiz?** O pacote `model` fica diretamente dentro de `com.example.ampara` porque representa conceitos gerais do domínio da aplicação, e não algo específico do Room, do Supabase ou da Interface de Usuário.

## 3. Camada `data`

A pasta `data` concentra todo o código relacionado à obtenção, armazenamento e acesso aos dados.

```
data/
├── local/
└── repository/

```

* **`local/`**: Representa os dados armazenados localmente no dispositivo.

* **`repository/`**: Representa a organização e mediação do acesso aos dados.

## 4. `data/local`

Contém tudo relacionado ao armazenamento local utilizando **Room**. O nome deixa claro que esses dados pertencem ao dispositivo e podem ser acessados mesmo sem conexão com a internet.

```
data/local/
├── database/
├── dao/
└── entity/

```

## 5. `data/local/entity`

Contém as **Entities** do Room (classes de dados anotadas que mapeiam as tabelas do banco local).

**Exemplos:**

* `UsuarioEntity`

* `LembreteEntity`

* `CheckinLembreteEntity`

```
@Entity(tableName = "usuarios")
data class UsuarioEntity(
    @PrimaryKey
    val id: String,
    val nome: String,
    val sobrenome: String
)

```

### Diferença entre Model e Entity

|

| **Tipo** | **Finalidade** |
| **Model** | Representa o dado para a aplicação e suas regras de negócio. |
| **Entity** | Representa o registro persistido diretamente na tabela do Room. |

## 6. `data/local/dao`

**DAO** (*Data Access Object*) é a interface responsável por interagir diretamente com o Room executando operações SQL.

```
@Dao
interface UsuarioDao {

    @Insert
    suspend fun inserir(usuario: UsuarioEntity)

    @Query("SELECT * FROM usuarios")
    suspend fun pesquisar(): List<UsuarioEntity>
}

```

* **Entity** $\rightarrow$ representa **o que** está no banco.

* **DAO** $\rightarrow$ **acessa** o que está no banco.

> **Regra:** O DAO não deve conter regras de negócio da aplicação, apenas operações de acesso a dados.

## 7. `data/local/database`

Contém a classe abstrata responsável pela configuração do banco de dados Room do projeto.

```
@Database(
    entities = [
        UsuarioEntity::class,
        LembreteEntity::class
    ],
    version = 1
)
abstract class AmparaDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun lembreteDao(): LembreteDao
}

```

## 8. `data/repository`

O **Repository** atua como mediador entre as fontes de dados (Room, Supabase) e o restante do aplicativo (ViewModels).

### Fluxos do Repository

**Acesso Local (Offline):**

```
ViewModel ──> UsuarioRepository ──> UsuarioDao ──> Room

```

**Acesso Remoto (Online):**

```
ViewModel ──> TokenPareamentoRepository ──> Supabase ──> RPC

```

```
class TokenPareamentoRepository @Inject constructor(
    private val supabase: SupabaseClient
) {

    suspend fun gerarTokenPareamento(
        usuarioId: String
    ): TokenPareamento {
        return supabase.postgrest
            .rpc(
                function = "gerar_token_pareamento",
                parameters = mapOf(
                    "p_gerado_por" to usuarioId
                )
            )
            .decodeSingle()
    }
}

```

> O Repository oculta os detalhes de implementação das fontes de dados para que a `ViewModel` não precise saber se os dados vêm do Room ou do Supabase.

## 9. Caso de Exceção: `TokenPareamento`

O `TokenPareamento` é uma **exceção planejada**. Trata-se de uma operação estritamente online:

```
ViewModel ──> TokenPareamentoRepository ──> Supabase ──> RPC

```

Como não há necessidade de persistir o token localmente no dispositivo, **não criamos**:

* `TokenPareamentoEntity`

* `TokenPareamentoDao`

> **Princípio:** Se uma estrutura não é necessária para o funcionamento real, ela não é criada.

## 10. `di` (Injeção de Dependências)

A pasta `di` (*Dependency Injection*) contém os módulos do **Hilt** que ensinam o aplicativo a criar e fornecer as instâncias de objetos necessários.

```
di/
├── SupabaseModule
└── DatabaseModule

```

* **`SupabaseModule`**: Fornece as instâncias de `SupabaseClient`, `Auth` e `Postgrest`.

* **`DatabaseModule`**: Fornece a instância do `AmparaDatabase` e dos DAOs.

```
@Provides
fun provideUsuarioDao(
    database: AmparaDatabase
): UsuarioDao = database.usuarioDao()

```

## 11. `ViewModel`

As ViewModels preparam e gerenciam os dados e os estados exigidos pelas telas da interface de usuário.

```
UI ──> TokenPareamentoViewModel ──> TokenPareamentoRepository ──> Supabase

```

* **Atribuição:** Controla estados da UI (`sucesso`, `erro`, `carregando`).

* **Restrição:** A `ViewModel` **não** deve controlar a navegação entre telas.

## 12. `ui`

Contém a camada de apresentação visual do aplicativo (telas, componentes e temas em Jetpack Compose).

```
Usuário ──> UI ──> ViewModel ──> Repository ──> Fonte de Dados

```

> **Restrição:** A UI nunca deve acessar o `DAO` ou o `SupabaseClient` diretamente.

## 13. Navigation

A navegação faz parte da camada de **UI**. Ela gerencia o fluxo de alternância entre as telas:

```
Login ──> Home ──> Lembretes ──> Configurações

```

A `ViewModel` pode emitir eventos informando que uma operação foi concluída, mas cabe à camada de navegação decidir para onde o usuário será redirecionado.

## 14. Fluxos da Aplicação

### Fluxo Offline (Persistência Local)

```
UI ──> ViewModel ──> Repository ──> DAO ──> Room ──> Entity

```

*Exemplo:* `Lembrete` $\rightarrow$ `LembreteEntity` $\rightarrow$ `LembreteDao` $\rightarrow$ `Room`

### Fluxo Online (Serviços em Nuvem)

```
UI ──> ViewModel ──> Repository ──> Supabase RPC ──> PostgreSQL

```

*Exemplo:* `TokenPareamentoViewModel` $\rightarrow$ `TokenPareamentoRepository` $\rightarrow$ `Supabase`

## 15. Injeção de Dependências com Hilt

O Hilt elimina a necessidade de instanciação manual de dependências encadeadas.

```
// Injeção automática via construtor
class TokenPareamentoRepository @Inject constructor(
    private val supabase: SupabaseClient
)

```

## 16. Resumo das Responsabilidades

| **Componente / Pasta** | **Responsabilidade Principal** |
| **`model`** | Representar as estruturas e modelos de dados da aplicação. |
| **`entity`** | Mapear as tabelas de dados mantidas localmente pelo Room. |
| **`dao`** | Fornecer operações de leitura e escrita no Room. |
| **`database`** | Configurar o banco de dados Room. |
| **`repository`** | Mediar e organizar a origem do acesso aos dados. |
| **`viewmodel`** | Gerenciar o estado da tela e processar eventos de interface. |
| **`ui`** | Renderizar a interface de usuário e capturar interações. |
| **`di`** | Configurar e fornecer dependências via Hilt. |
| **`navigation`** | Controlar a transição entre telas da UI. |

## 17. Regra Principal do Projeto

A arquitetura do Ampara **não deve ser inflada desnecessariamente**. Cada arquivo e camada deve responder diretamente a uma necessidade funcional real.

Antes de criar um novo componente, faça a seguinte pergunta:

> *"O aplicativo realmente precisa disso para funcionar ou isso resolve um problema que de fato temos?"*

Se a resposta for **não**, não crie.

### Matriz de Utilização Atual

| **Componente** | **Adotado?** | **Condição / Observação** |
| **Model** | **SIM** | Sempre utilizado para os dados da aplicação. |
| **Entity** | **SIM** | Somente se houver necessidade de armazenamento local. |
| **DAO** | **SIM** | Somente se houver uma `Entity`/Room associada. |
| **Repository** | **SIM** | Sempre utilizado para abstrair fontes de dados. |
| **ViewModel** | **SIM** | Sempre utilizado por tela/fluxo. |
| **UI** | **SIM** | Jetpack Compose. |
| **Hilt** | **SIM** | Para injeção de dependências. |
| **Room** | **SIM** | Para dados offline/locais. |
| **Supabase / RPC** | **SIM** | Para sincronização e rotinas backend online. |
| **DTO / Mapper** | **NÃO** | Desnecessário no momento. |
| **Use Case** | **NÃO** | A lógica permanece no Repository/ViewModel. |
| **Camadas Extras** | **NÃO** | A arquitetura crescerá apenas se houver necessidade real. | 
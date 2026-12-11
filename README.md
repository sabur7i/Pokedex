# Pokédex

Aplicativo Android, feito em **Jetpack Compose**, que funciona como uma Pokédex. O objetivo é
consultar os Pokémon e acompanhar o treino de cada um: ver as informações (tipos, descrição, altura,
peso, habilidades, evolução e fraquezas), **treinar** para ganhar XP e subir de nível, **evoluir** e
**registrar** os Pokémon na Pokédex.

O app tem três telas conectadas entre si:

1. **Início:** lista com todos os Pokémon.
2. **Registrados:** somente os Pokémon que o usuário registrou.
3. **Detalhes:** informações e treino do Pokémon escolhido em uma das listas.

## Como usar o app

- **Ver um Pokémon:** na tela Início, role a lista e toque em um Pokémon para abrir os Detalhes.
- **Treinar:** em Detalhes, no card *Treinamento*, toque em **Treinar** para ganhar de 10 a 30 de XP
  ou em **Doce raro** para subir um nível de uma vez.
- **Registrar:** no fim do card *Treinamento*, toque em **Registrar na Pokédex**. Para desfazer, toque
  em **Remover do registro**, no mesmo lugar.
- **Ver os registrados:** na tela Início, toque em **Registrados**, no topo. Tocar em um Pokémon dessa
  lista também abre os Detalhes.
- **Evoluir:** quando o Pokémon atinge o nível de evolução, aparece o botão **Evoluir para...**, se a
  evolução fizer parte da Pokédex. Exemplo: Dratini evolui para Dragonair no nível 30. A evolução
  mantém o nível e já fica registrada.
- **Voltar:** use a seta no topo da tela ou o gesto de voltar do Android.

## Pré-requisitos

- **Android Studio** compatível com o Android Gradle Plugin `9.3.3`.
- **Android SDK Platform 37** (*Tools > SDK Manager*).
- Emulador ou dispositivo com **Android 13 (API 33) ou superior**.
- **Internet** na primeira compilação, para o Gradle baixar as dependências e o JDK que ele usa.
- JDK 25

O app não usa API, banco de dados nem credenciais. Por isso **não há nenhuma chave, senha ou arquivo
de configuração** para criar, e ele funciona sem internet.

## Como compilar e executar

1. Clone o repositório:

   ```bash
   git clone https://github.com/sabur7i/Pokedex.git
   ```

2. No Android Studio, escolha **Open** e selecione a pasta raiz do projeto (`Pokedex`).
3. Aguarde o fim da sincronização do Gradle.
4. Selecione o emulador ou dispositivo e execute o módulo `app` (botão ▶ *Run*).

Também é possível instalar pelo terminal, com o emulador ou dispositivo já conectado. É preciso ter
um JDK 17 ou superior no `JAVA_HOME` e o caminho do Android SDK no `ANDROID_HOME` ou no arquivo
`local.properties`, que o Android Studio cria ao abrir o projeto:

```bash
./gradlew installDebug
```

## Arquitetura

```
app/src/main/
├── assets/pokemon_list.json          # dados simulados (mocks)
└── java/com/pokedex/app/
    ├── MainActivity.kt               # única Activity do app
    ├── PokedexApplication.kt         # cria o repositório compartilhado pelas telas
    ├── domain/
    │   └── Pokemon.kt                # modelos imutáveis e regras de treino, sem dependência do Android
    ├── data/
    │   ├── PokemonDto.kt             # formato do JSON e conversão para o modelo de domínio
    │   └── PokemonRepository.kt      # lê o JSON e guarda os Pokémon e o progresso em memória
    └── ui/
        ├── navigation/               # rotas e navegação (Navigation 3)
        ├── list/                     # telas Início e Registrados e o ViewModel das listas
        ├── detail/                   # tela Detalhes e seu ViewModel
        ├── component/                # componentes usados por mais de uma tela
        ├── theme/                    # cores, fontes e tema
        └── PokemonUi.kt              # imagem de cada Pokémon e cor de cada tipo
```

As ações do usuário chamam funções do `ViewModel`, que salva a mudança no `PokemonRepository`. O
repositório emite a nova lista em um `StateFlow`, o `ViewModel` atualiza o estado e a tela é
redesenhada. Assim, um Pokémon treinado em Detalhes já aparece atualizado nas listas.

O progresso fica **apenas em memória**: ao encerrar o app, os valores voltam aos do JSON.

## Onde cada item foi atendido

| Item | Onde |
| --- | --- |
| Três telas conectadas, toda a interface em Compose | `HomeScreen`, `RegisteredScreen` e `PokemonDetailScreen`; não há layouts XML |
| Lista com `LazyColumn` | `PokemonList`, em `PokemonListContent.kt` |
| `ViewModel` para o estado e as ações | `PokemonListViewModel` e `PokemonDetailViewModel` |
| Operação assíncrona com coroutines | `PokemonRepository.load()` lê e desserializa o JSON em `Dispatchers.IO`, chamado no `viewModelScope` |
| Feedback de cada estado | `PokemonListUiState` (carregando, erro, lista vazia e sucesso) e `PokemonDetailUiState` (carregando, erro, não encontrado e sucesso); o erro tem o botão "Tentar novamente" |
| Navigation 3 em uma única `Activity` | `MainActivity` e `PokedexNavigation.kt`; entre as telas é passado somente o `id` do Pokémon |
| Valores opcionais | `hiddenAbility: String?`, `evolvesTo: String?` e `evolutionLevel: Int?` podem faltar no JSON; a tela mostra `—` ou uma mensagem própria |
| `kotlinx.serialization` | `PokemonDto`, desserializado em `PokemonRepository`; as rotas também são `@Serializable` |
| Dados sensíveis fora do repositório e dos logs | o app não usa dados sensíveis e não escreve no Logcat |

## Bibliotecas

- **Jetpack Compose** e **Material 3:** interface.
- **Navigation 3:** navegação entre as telas.
- **Lifecycle:** `ViewModel` e leitura do estado no Compose.
- **kotlinx.coroutines** e **kotlinx.serialization:** carregamento e desserialização dos dados.
- **Fontes Syne e JetBrains Mono:** arquivos `.ttf` em `res/font`, licença SIL Open Font License.

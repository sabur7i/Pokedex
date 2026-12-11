# Pokédex

Aplicativo Android que funciona como uma **Pokédex**: uma lista de Pokémon e uma tela de detalhes
com as informações de cada um (tipos, descrição, altura, peso, habilidades, evolução e fraquezas).
Na tela de detalhes também é possível **treinar** o Pokémon (ganhar XP e subir de nível) e
**registrá-lo na Pokédex**, e a interface é atualizada a cada interação.

Esta é a entrega da **etapa parcial** da disciplina: Android Views (XML), navegação com `Intent`
explícita e dados simulados (mocks), sem API e sem banco de dados.

## Como rodar o projeto localmente

1. Abra o Android Studio (versão compatível com o AGP `9.3.3`) e escolha **Open**, selecionando a
   pasta raiz deste projeto.
2. Aguarde o Gradle sincronizar. O wrapper do Gradle (`gradlew`) e o toolchain do JDK são baixados
   automaticamente na primeira sincronização.
3. Selecione um emulador ou dispositivo com **Android 13 (API 33) ou superior** (`minSdk = 33`).
4. Execute o módulo `app` (botão ▶ *Run*).

Pelo terminal, também é possível rodar:

```bash
./gradlew installDebug
```

Não há chaves, senhas ou arquivos `.env`: todos os dados são mocks definidos no próprio código.
O progresso de treino fica apenas em memória e volta aos valores dos mocks quando o app é encerrado.

## Bibliotecas externas

Nenhuma biblioteca além das que já vêm no template padrão de projeto Android:

- **AndroidX AppCompat / Core KTX / Activity KTX / Lifecycle** — base de uma `Activity` no Android.
- **Material Components (`com.google.android.material`)** — tema Material 3, `MaterialToolbar`,
  `FloatingActionButton`, `LinearProgressIndicator`, `MaterialDivider` e o `RecyclerView`.
- **Fontes Syne e JetBrains Mono** (arquivos `.ttf` em `res/font`, licença SIL Open Font License).

## Estrutura do projeto

```
app/src/main/java/com/pokedex/app/
├── domain/
│   └── Pokemon.kt                # data classes imutáveis (Pokemon e Stats), sem dependência do Android
├── data/
│   ├── PokemonMocks.kt           # lista de mocks
│   └── PokemonRepository.kt      # guarda os Pokémon e o progresso de treino em memória
└── ui/
    ├── HomeActivity.kt           # tela 1: lista da Pokédex (RecyclerView + ListAdapter)
    ├── PokemonDetailActivity.kt  # tela 2: detalhes do Pokémon selecionado
    └── PokemonUi.kt              # imagem de cada Pokémon e cor de cada tipo

app/src/main/res/layout/
├── activity_home.xml           # layout da tela 1
├── home_list_item_layout.xml   # layout de um item da lista
├── activity_pokemon_detail.xml # layout da tela 2
└── badge_layout.xml            # componente XML reutilizável (badge de tipo/fraqueza)
```

## Onde cada requisito foi atendido

| Requisito | Onde |
| --- | --- |
| Duas telas em Android Views com layouts XML | `activity_home.xml` e `activity_pokemon_detail.xml` |
| Views e ViewGroups adequados (`TextView`, `ImageView`, `Space`, `LinearLayout`, `FrameLayout`, `ScrollView`, `RecyclerView`) | layouts acima |
| Navegação por `Intent` explícita com passagem de dados | `HomeListAdapter.onBindViewHolder` envia `EXTRA_POKEMON_ID`; `PokemonDetailActivity` lê o extra |
| Views conectadas ao Kotlin por `ViewBinding` | todas as telas (não há `findViewById` no projeto) |
| Interação que atualiza a interface | botões de treino (`train`) e doce raro (`getNextLevel`) e botão de registro (`toggleRegistered`), em `updateTrainingViews()` |
| Modelos imutáveis com `data class` | `Pokemon`, com `copy()` e validação no `init` |
| Tratamento de valores opcionais | `hiddenAbility` e `evolvesTo` são nullable e exibem `—`; o extra da `Intent` pode ser nulo/ inválido e a tela é encerrada com aviso |
| Dados simulados (mocks) | `pokemonMocks` em `PokemonMocks.kt`, mantidos em memória por `PokemonRepository` |
| **Opcional:** apenas ViewBinding | nenhum `findViewById` no projeto |
| **Opcional:** componente XML reutilizável inflado em runtime | `badge_layout.xml`, usado via `<include>` na lista e inflado com `BadgeLayoutBinding.inflate()` nos badges de tipo e fraqueza |

## Observação sobre as imagens

As imagens dos Pokémon ficam em `res/drawable-nodpi/` (arquivos `pokemon_<nome>.webp`). A
propriedade de extensão `Pokemon.imageRes`, em `PokemonUi.kt`, associa o `id` de cada Pokémon à sua
imagem, e as duas telas a exibem com `setImageResource(pokemon.imageRes)`. Para adicionar ou trocar
uma imagem, basta colocar o arquivo nessa pasta e referenciá-lo nessa propriedade.

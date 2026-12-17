# Notas — bloco de notas para Android (Java)

App de notas com visual limpo, inspirado no Notes da Apple. As notas ficam salvas no próprio celular (banco SQLite via Room), com:

- Negrito, itálico e 5 tamanhos de texto (Título, Cabeçalho, Subtítulo, Corpo, Pequeno)
- Listas automáticas: digite `1. Arroz` e aperte Enter → a próxima linha começa com `2. `. Funciona também com `-`, `•`, `*` e `1)`
- Enter num item vazio encerra a lista; inserir um item no meio renumera os seguintes
- Salvamento automático enquanto digita e ao sair; nota vazia é descartada
- Busca, deslizar para apagar com "Desfazer", tema claro/escuro automático

## Como rodar

1. Instale o **Android Studio** (versão Ladybug 2024.2 ou mais nova).
2. `File > Open` e selecione a pasta `Notas`. Aguarde o Gradle sincronizar (baixa as dependências na primeira vez).
3. Ative a **Depuração USB** no celular (Configurações > Sobre o telefone > toque 7× em "Número da versão"; depois Opções do desenvolvedor > Depuração USB).
4. Conecte o celular e clique em **Run ▶**.

Para gerar um APK e instalar manualmente: `Build > Build App Bundle(s) / APK(s) > Build APK(s)`. O arquivo sai em `app/build/outputs/apk/debug/app-debug.apk`.

Requisitos: Android 8.0 (API 26) ou superior. Java 17 (já vem com o Android Studio).

## Arquitetura

Clean Architecture em 3 camadas + MVVM na apresentação. As dependências apontam sempre para dentro (apresentação → domínio ← dados).

```
com.notas.app
├── domain/                 Regras de negócio. Java puro (exceto LiveData no contrato de leitura).
│   ├── model/Note          Entidade imutável (título e prévia derivados do texto)
│   ├── common/             Clock, IdGenerator, ResultCallback (abstrações)
│   ├── repository/         NoteReadRepository, NoteWriteRepository (interfaces)
│   └── usecase/            ObserveNotes, GetNote, SaveNote, DeleteNote, RestoreNote
├── data/                   Implementações concretas
│   ├── local/              Room: NoteEntity, NoteDao, NotesDatabase
│   ├── mapper/NoteMapper   Entity ⇄ domínio
│   ├── repository/         NoteRepositoryImpl (implementa as duas interfaces)
│   └── system/             SystemTimeClock, UuidIdGenerator
├── presentation/
│   ├── notes/              Lista: Activity, ViewModel, Adapter, swipe
│   ├── editor/             Editor: Activity, ViewModel, EditorUiState
│   │   ├── richtext/       Texto rico: formatter, serializer JSON, spans, controller
│   │   └── list/           Listas automáticas: motor puro + TextWatcher
│   └── common/             Formatação de datas, insets (tela cheia)
├── core/                   AppExecutors, LiveDataOps
└── di/                     AppContainer (injeção de dependência manual), ViewModelFactory
```

### SOLID na prática

| Princípio | Onde aparece |
|---|---|
| **S** — Responsabilidade única | Cada caso de uso faz uma coisa. No editor, a lógica de listas (`ListContinuationEngine`), a aplicação de estilos (`SpanRichTextFormatter`), a persistência do texto rico (`JsonRichTextSerializer`) e a orquestração (`RichTextEditorController`) são classes separadas. |
| **O** — Aberto/fechado | Novo tamanho de texto = nova linha no enum `TextSize`. Novo formato de armazenamento = nova implementação de `RichTextSerializer`, sem mexer no editor. `ViewModelFactory` genérica serve qualquer ViewModel. |
| **L** — Substituição de Liskov | Qualquer implementação de `NoteReadRepository`/`NoteWriteRepository` (Room, fake de teste, nuvem no futuro) funciona nos casos de uso. |
| **I** — Segregação de interfaces | Repositório dividido em leitura e escrita: `SaveNoteUseCase` só enxerga `NoteWriteRepository`. |
| **D** — Inversão de dependência | Domínio e apresentação dependem de interfaces (`Clock`, `IdGenerator`, repositórios, `RichTextFormatter`, `RichTextSerializer`). Só o `AppContainer` conhece as classes concretas. |

### Decisões de projeto

- **Injeção manual (AppContainer)** em vez de Hilt/Dagger: zero mágica de anotações, fácil de ler e suficiente para o tamanho do app. Migrar para Hilt depois é direto.
- **Texto rico salvo em JSON** (`{"text": "...", "spans": [...]}`) em vez de HTML: a conversão é exata nos dois sentidos (o `Html` do Android perde tamanhos de fonte).
- **Colar é sempre sem formatação**: o texto colado recebe o estilo que estiver ativo, evitando formatação estranha de outros apps.
- **LiveData no contrato de leitura**: concessão pragmática comum em apps Java; o resto do domínio não depende do Android.

## Testes

Os testes de unidade cobrem a lógica pura (listas automáticas e caso de uso de salvar):

```
./gradlew test
```

Arquivos em `app/src/test/`.

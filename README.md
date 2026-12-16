# Teclado

Teclado Android experimental, escrito em Kotlin, com código original. O primeiro incremento é um teclado funcional para digitação em português brasileiro. A assistência de IA será discutida e acrescentada depois.

## Estado atual

Fase 0 em implementação. A compilação no CI03 e o teste no aparelho ainda precisam ser confirmados. Nenhum APK é declarado publicado por este documento.

## Escopo da fase 0

- Letras, ç e acentos; maiúsculas; números e símbolos.
- Apagar, espaço e Enter conforme o campo de destino.
- Seleção do teclado, configurações e campo de teste no aplicativo.
- Digitação local, sem rede, backend, IA, leitura de conversas ou perfis.

O aplicativo se chama **Teclado** e usa o identificador `com.escossio.teclado`. Autocorreção, deslize e ditado não fazem parte deste primeiro incremento.

## Experimentar

Instale o APK do piloto, abra Teclado, habilite-o nas configurações de entrada do Android e selecione-o no seletor de teclados. Use o campo de teste antes de experimentar outros aplicativos. Os nomes das telas do sistema podem variar conforme o aparelho.

Faça a verificação curta de [teste manual](docs/TESTE-MANUAL.md). Ativar este teclado não remove os demais teclados instalados.

## Compilar

O CI03 é o ambiente previsto de compilação, com JDK e Android SDK compatíveis com a configuração Gradle do projeto:

```bash
./gradlew assembleDebug
```

Saída esperada: `app/build/outputs/apk/debug/app-debug.apk`. Esse é um APK de desenvolvimento para o piloto. Não há workflows de CI nesta fase.

A distribuição por `apk.escossio.com` já existe; seu fluxo de integração precisa ser conferido antes de anunciar uma versão disponível. Implantação futura no AGT permanece fora desta fase.

## Evolução e licença

O [roadmap](docs/ROADMAP.md) registra o escopo atual e as decisões posteriores. A proposta de arquitetura v0.1 anterior é referência histórica; as decisões mais recentes do usuário orientam o projeto.

A licença do código ainda será definida. Não foi incorporada uma base de teclado de terceiros.

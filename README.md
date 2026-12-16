# Teclado

Teclado Android experimental, escrito em Kotlin, com código original. O primeiro incremento é um teclado funcional para digitação em português brasileiro. A assistência de IA será discutida e acrescentada depois.

## Estado atual

Versão **0.1.0** compilada com sucesso no CI03: `BUILD SUCCESSFUL`, em 1 min 33 s, com 35 tarefas. A instalação e a digitação em aparelho ainda não foram verificadas; este é um piloto para teste manual.

Repositório público: [escossio/teclado-ia](https://github.com/escossio/teclado-ia).

## Escopo da fase 0

- Letras, ç e acentos; maiúsculas; números e símbolos.
- Apagar, espaço e Enter conforme o campo de destino.
- Seleção do teclado, configurações e campo de teste no aplicativo.
- Digitação local, sem rede, backend, IA, leitura de conversas ou perfis.

O aplicativo se chama **Teclado** e usa o identificador `com.escossio.teclado`. Autocorreção, deslize e ditado não fazem parte deste primeiro incremento.

## Experimentar

Instale o [APK 0.1.0 de debug, piloto para teste manual](https://apk.escossio.com/apk/teclado-ia-0.1.0-debug.apk), abra Teclado, habilite-o nas configurações de entrada do Android e selecione-o no seletor de teclados. Use o campo de teste antes de experimentar outros aplicativos. Os nomes das telas do sistema podem variar conforme o aparelho.

Faça a verificação curta de [teste manual](docs/TESTE-MANUAL.md). Ativar este teclado não remove os demais teclados instalados.

## Compilar

Compilação realizada no CI03 com Java 17, Gradle 9.6.0 e Android Gradle Plugin 9.4.0. O projeto usa Android SDK 36 para compilação e destino; a versão mínima é Android 8.0 (API 26). A partir da raiz do repositório:

```bash
cd android
./gradlew assembleDebug
```

Saída a partir da raiz do repositório: `android/app/build/outputs/apk/debug/app-debug.apk`. Esse é um APK de desenvolvimento para o piloto. Não há workflows de CI nesta fase.

Catálogo de distribuição: [apk.escossio.com](https://apk.escossio.com). Implantação futura no AGT permanece fora desta fase.

## Evolução e licença

O [roadmap](docs/ROADMAP.md) registra o escopo atual e as decisões posteriores. A proposta de arquitetura v0.1 anterior é referência histórica; as decisões mais recentes do usuário orientam o projeto.

A licença do código ainda será definida. Não foi incorporada uma base de teclado de terceiros.

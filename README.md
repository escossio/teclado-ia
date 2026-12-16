# Teclado

Teclado Android experimental, escrito em Kotlin, com código original e digitação local em português brasileiro. A assistência de IA será acrescentada em uma fase posterior.

## Estado atual

**0.2.0 compilada no CI03 e publicada** no catálogo de APKs. Assinatura, versão e integridade do download verificadas. O teste de uso das novidades em aparelho ainda está pendente.

A **0.1.0** foi compilada no CI03. O usuário informou instalação e seleção do teclado e aprovou o uso básico no WhatsApp. Isso é um relato do usuário, não uma execução nossa nem a conclusão de todos os itens do roteiro manual.

Repositório público: [escossio/teclado-ia](https://github.com/escossio/teclado-ia).

## Escopo do incremento 0.2.0

- Preservar letras, ç, acentos, maiúsculas, apagar, espaço, Enter, seletor, configurações e campo de teste.
- Teclas aproximadamente 10% mais altas; linha permanente de dígitos com símbolos menores visíveis nas mesmas teclas, inseridos ao segurar.
- Até três sugestões para completar palavras, calculadas offline com vocabulário inicial próprio e aplicadas ao toque.
- Colar texto e, quando o editor aceitar e o provedor permitir acesso, imagens; sem histórico da área de transferência.

O aplicativo se chama **Teclado** e usa `com.escossio.teclado`. Esta versão não inclui rede, backend, IA, aprendizado do texto digitado, contexto de conversas ou perfis. Autocorreção automática, deslize e ditado ficam fora do incremento.

O autocompletar começa com duas letras no fim de uma palavra e tem cobertura limitada ao vocabulário inicial. Fica oculto em senhas, com seleção ou cursor no meio da palavra. Colar usa o conteúdo atual da área de transferência, sem prévia nem armazenamento próprio; imagens dependem de compatibilidade e permissão do provedor. Tirar uma captura não é uma solicitação para o teclado ler a tela ou a galeria.

## Experimentar

Piloto atual: [APK 0.2.0 de debug](https://apk.escossio.com/apk/teclado-ia-0.2.0-debug.apk), 949.254 bytes. Versão anterior preservada: [APK 0.1.0 de debug](https://apk.escossio.com/apk/teclado-ia-0.1.0-debug.apk).

Instale o APK como atualização da 0.1.0: pacote e assinatura foram mantidos, e o código da versão passou para 2. Na primeira instalação, abra Teclado, habilite-o nas configurações de entrada do Android e selecione-o. Use o campo de teste antes de experimentar outros aplicativos; os nomes das telas do sistema podem variar conforme o aparelho.

SHA-256 do APK 0.2.0: `b97283c4f8da5e7e275decc14cbd1b0bea997d250c42af618f4d7c8e440fa1a4`.

Faça a verificação curta de [teste manual](docs/TESTE-MANUAL.md). Ativar este teclado não remove os demais teclados instalados.

## Compilar

Ambiente usado no CI03: Java 17, Gradle 9.6.0 e Android Gradle Plugin 9.4.0; SDK 36 para compilação e destino, mínimo Android 8.0 (API 26). O build final da 0.2.0 terminou com `BUILD SUCCESSFUL` em 16 segundos. A partir da raiz do repositório:

```bash
cd android
./gradlew assembleDebug
```

Saída a partir da raiz do repositório: `android/app/build/outputs/apk/debug/app-debug.apk`. Esse é um APK de desenvolvimento para o piloto. Não há workflows de CI nesta fase.

Catálogo de distribuição: [apk.escossio.com](https://apk.escossio.com). Novo backend ou mudança de infraestrutura no AGT permanece fora desta fase.

## Evolução e licença

O [roadmap](docs/ROADMAP.md) registra o escopo atual e as decisões posteriores. A proposta de arquitetura v0.1 anterior é referência histórica; as decisões mais recentes do usuário orientam o projeto.

A licença do código ainda será definida. Não foi incorporada uma base de teclado de terceiros.

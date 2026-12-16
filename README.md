# Teclado

Teclado Android experimental, escrito em Kotlin, com código original e digitação local em português brasileiro. A integração com OpenAI está em preparação. Repositório: [escossio/teclado-ia](https://github.com/escossio/teclado-ia).

## Estado atual

**0.2.1 continua sendo o último APK publicado**, com assinatura e integridade conferidas. O usuário aprovou a pontuação por relato de uso. Print ainda não apareceu; uma pasta incorreta é hipótese não confirmada. Novos ajustes de imagens e layout estão suspensos.

A **0.2.0** foi compilada e publicada; o usuário confirmou colar texto e então relatou o problema de pontuação. Na **0.1.0**, também compilada no CI03, ele informou instalação, seleção e uso básico satisfatório no WhatsApp. Esses relatos não comprovam todas as funções nem substituem uma execução integral do roteiro.

## Base 0.2.0 e correção 0.2.1

A base oferece letras, ç, acentos, maiúsculas, apagar, espaço, Enter, seletor e campo de teste; teclas maiores e linha permanente de dígitos com símbolos ao segurar. Inclui até três sugestões offline de palavras, pontuação ajustada e colagem compatível, sem histórico próprio da área de transferência.

O aplicativo se chama **Teclado** e usa `com.escossio.teclado`. O APK 0.2.1 não inclui rede, backend, IA, aprendizado do texto digitado, contexto de conversas ou perfis. Autocorreção automática de palavras, deslize e ditado ainda não estão implementados.

O autocompletar começa com duas letras no fim de uma palavra e tem cobertura limitada ao vocabulário inicial. Fica oculto em senhas, com seleção ou cursor no meio da palavra. Colar usa o conteúdo atual da área de transferência; uma captura recém-feita pode não estar ali.

O recurso existente **Capturas recentes** usa uma pasta escolhida pelo usuário, com acesso persistido somente de leitura e opção de desativar. Print depende de imagem compatível dessa pasta, modificada nos últimos 10 minutos, e de campo que aceite imagens; conteúdo copiado depois tem prioridade. Não há captura automática, leitura da tela ou acesso amplo à galeria. **Experimente aqui aceita só texto.**

## Preparação da assistência OpenAI

O fluxo previsto é escrever o rascunho completo, solicitar uma sugestão, revisar e escolher o que aplicar. Por exemplo, `Olá, cono voce está` deve receber ajuda para a frase inteira, além do autocompletar de palavras existente. Não haverá consulta por tecla nem envio autônomo da mensagem. **Essa integração ainda não foi implementada ou ativada.**

A credencial será **nova e exclusiva deste projeto**, mantida no servidor, nunca no APK ou no Git. Não será reutilizada uma chave de outro projeto. O gateway precisa de autenticação antes de expor a API. Preparar credencial, contrato e configuração não significa colocar o serviço em operação: implantação é um passo separado, com configuração concreta e sem mudanças de produção nesta preparação. Anúncios e divulgação estão adiados.

O [desenho da integração](docs/OPENAI.md) registra o contrato, a captura do rascunho completo e a proteção contra sugestões que chegaram depois de o texto mudar.

## Experimentar

Piloto atual: [APK 0.2.1 de debug](https://apk.escossio.com/apk/teclado-ia-0.2.1-debug.apk), 927.452 bytes. Histórico preservado: [APK 0.2.0](https://apk.escossio.com/apk/teclado-ia-0.2.0-debug.apk) e [APK 0.1.0](https://apk.escossio.com/apk/teclado-ia-0.1.0-debug.apk).

Instale o APK como atualização da versão anterior: pacote e assinatura foram mantidos, e o código da versão passou para 3. Na primeira instalação, abra Teclado, habilite-o nas configurações de entrada do Android e selecione-o. A escolha de pasta para capturas permanece opcional e começa desativada.

SHA-256 do APK 0.2.1: `2d59fb52988b2d2179e6ea8403b47d1ae3d3d0e11ccc6c969037bfa4ded572a0`.

O [roteiro manual](docs/TESTE-MANUAL.md) registra verificações para depois da implementação da próxima fase. Ativar este teclado não remove os demais teclados instalados.

## Compilar

Ambiente usado no CI03: Java 17, Gradle 9.6.0 e Android Gradle Plugin 9.4.0; SDK 36 para compilação e destino, mínimo Android 8.0 (API 26). A 0.2.1 compilou com sucesso em 24 segundos. Uma verificação temporária, fora do repositório, executou oito casos da regra de pontuação, incluindo números, URL, email e indentação. Isso não comprova o funcionamento da inserção de imagens em aparelho. A partir da raiz do repositório:

```bash
cd android
./gradlew assembleDebug
```

Saída a partir da raiz do repositório: `android/app/build/outputs/apk/debug/app-debug.apk`. Esse é um APK de desenvolvimento para o piloto. Não há workflows de CI nesta fase.

Catálogo de distribuição: [apk.escossio.com](https://apk.escossio.com). A preparação atual não implanta backend nem altera a infraestrutura de produção no AGT.

O [roadmap](docs/ROADMAP.md) registra as próximas etapas; a arquitetura v0.1 é referência histórica. A licença ainda será definida. Não foi incorporada uma base de teclado de terceiros.

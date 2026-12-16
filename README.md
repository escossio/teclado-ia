# Teclado

Teclado Android experimental, escrito em Kotlin, com código original e digitação local em português brasileiro. A assistência de IA será acrescentada depois. Repositório: [escossio/teclado-ia](https://github.com/escossio/teclado-ia).

## Estado atual

**0.2.1 compilada no CI03 e publicada**: ajuste de pontuação e opção de inserir capturas recentes de uma pasta escolhida pelo usuário. Assinatura e integridade do download conferidas. A regra de pontuação passou por uma verificação focada; a integração em aparelho ainda aguarda avaliação.

A **0.2.0** foi compilada no CI03 e publicada, com assinatura e download conferidos. O usuário confirmou que colar texto funciona e relatou espaços indevidos antes da pontuação; isso não representa aprovação de todas as funções.

A **0.1.0** foi compilada no CI03. O usuário informou instalação e seleção do teclado e aprovou o uso básico no WhatsApp. Isso é um relato do usuário, não uma execução nossa nem a conclusão de todos os itens do roteiro manual.

## Base 0.2.0 e correção 0.2.1

- Preservar letras, ç, acentos, maiúsculas, apagar, espaço, Enter, seletor, configurações e campo de teste.
- Teclas aproximadamente 10% mais altas; linha permanente de dígitos com símbolos menores visíveis nas mesmas teclas, inseridos ao segurar.
- Até três sugestões para completar palavras, calculadas offline com vocabulário inicial próprio e aplicadas ao toque.
- Colar texto e, quando o editor aceitar e o provedor permitir acesso, imagens; sem histórico da área de transferência.
- Corrigir a pontuação após completar palavras e oferecer capturas recentes mediante ativação opcional.

O aplicativo se chama **Teclado** e usa `com.escossio.teclado`. Esta versão não inclui rede, backend, IA, aprendizado do texto digitado, contexto de conversas ou perfis. Autocorreção automática de palavras, deslize e ditado ficam fora do incremento.

O autocompletar começa com duas letras no fim de uma palavra e tem cobertura limitada ao vocabulário inicial. Fica oculto em senhas, com seleção ou cursor no meio da palavra. Colar usa o conteúdo atual da área de transferência; uma captura recém-feita pode não estar ali.

Em **Capturas recentes**, escolha a pasta em que seu aparelho salva screenshots; o nome e a localização variam. O acesso é persistido somente para leitura dessa pasta e pode ser desativado. O atalho **Print** poderá oferecer a imagem compatível mais recente dessa pasta, modificada nos últimos 10 minutos, com uma miniatura local em memória; o usuário toca para inserir. Conteúdo copiado depois tem prioridade. Não há captura automática, leitura da tela ou acesso amplo à galeria. **Experimente aqui aceita só texto**; teste imagens no aplicativo de destino.

## Experimentar

Piloto atual: [APK 0.2.1 de debug](https://apk.escossio.com/apk/teclado-ia-0.2.1-debug.apk), 927.452 bytes. Histórico preservado: [APK 0.2.0](https://apk.escossio.com/apk/teclado-ia-0.2.0-debug.apk) e [APK 0.1.0](https://apk.escossio.com/apk/teclado-ia-0.1.0-debug.apk).

Instale o APK como atualização da versão anterior: pacote e assinatura foram mantidos, e o código da versão passou para 3. Na primeira instalação, abra Teclado, habilite-o nas configurações de entrada do Android e selecione-o. Para Print, abra Capturas recentes e toque em Escolher pasta de capturas; confirme no seletor do Android a pasta usada pelo aparelho. Essa opção começa desativada.

SHA-256 do APK 0.2.1: `2d59fb52988b2d2179e6ea8403b47d1ae3d3d0e11ccc6c969037bfa4ded572a0`.

Faça a verificação curta de [teste manual](docs/TESTE-MANUAL.md). Ativar este teclado não remove os demais teclados instalados.

## Compilar

Ambiente usado no CI03: Java 17, Gradle 9.6.0 e Android Gradle Plugin 9.4.0; SDK 36 para compilação e destino, mínimo Android 8.0 (API 26). A 0.2.1 compilou com sucesso em 24 segundos. Uma verificação temporária, fora do repositório, executou oito casos da regra de pontuação, incluindo números, URL, email e indentação. Isso não comprova o funcionamento da inserção de imagens em aparelho. A partir da raiz do repositório:

```bash
cd android
./gradlew assembleDebug
```

Saída a partir da raiz do repositório: `android/app/build/outputs/apk/debug/app-debug.apk`. Esse é um APK de desenvolvimento para o piloto. Não há workflows de CI nesta fase.

Catálogo de distribuição: [apk.escossio.com](https://apk.escossio.com). Novo backend ou mudança de infraestrutura no AGT permanece fora desta fase.

O [roadmap](docs/ROADMAP.md) registra as próximas etapas; a arquitetura v0.1 é referência histórica. A licença ainda será definida. Não foi incorporada uma base de teclado de terceiros.

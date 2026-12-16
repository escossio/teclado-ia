# Orientações do projeto

## Direção vigente

- Priorize as decisões mais recentes do usuário sobre propostas históricas.
- Fase 0: teclado Android mínimo, original, em Kotlin; pacote `com.escossio.teclado` e nome Teclado.
- Preserve o que já funciona. Antes de alterar, leia os arquivos pertinentes e confira as mudanças existentes.
- Não inclua rede, backend, IA, captura de tela, memória de conversas ou perfis nesta fase.
- Não incorpore um fork de teclado nem escolha uma licença sem uma decisão do projeto.

## Verificação proporcional

- O usuário quer criar e experimentar; não exige bateria de testes automatizados ou workflows de CI.
- Compile o APK no CI03 a partir de `android/` com `./gradlew assembleDebug` e faça a rodada de até sete verificações em `docs/TESTE-MANUAL.md`.
- Registre o resultado real. Diferencie compilação, instalação e teste de uso; uma etapa não comprova as demais.
- Não declare funcionamento em aparelho, publicação ou aprovação na Play Store sem evidência correspondente.

## Ambiente e dados

- Confira a integração existente de `apk.escossio.com` antes de distribuir uma versão.
- Não implante backend nem altere infraestrutura de produção no AGT nesta fase. A distribuição autorizada do APK deve usar o canal existente, preservando outros aplicativos e sua configuração.
- Nunca adicione segredos, keystores, dados reais de conversas, arquivos de SDK local ou APKs ao Git.
- Nas fases futuras, o contexto previsto fica no celular. Perfis representam situações escolhidas pelo usuário, sem pressupor identificação automática de pessoas entre aplicativos.

Explique mudanças e limitações em português. Mantenha esta documentação curta e atualize o estado apenas após verificar.

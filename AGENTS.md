# Orientações do projeto

## Direção vigente

- Priorize as decisões mais recentes do usuário sobre propostas históricas.
- Teclado Android original em Kotlin, pacote `com.escossio.teclado`, nome Teclado. Preserve a base 0.1.0 e a 0.2.0: teclas cerca de 10% mais altas, linha permanente de dígitos e símbolos ao segurar, três sugestões offline e colagem compatível.
- Correção 0.2.1 autorizada: pontuação e Capturas recentes, com uma pasta escolhida via SAF, acesso persistido somente de leitura e opção de desativar. Oferecer captura dos últimos 10 minutos apenas em campo que aceite imagens; inserir somente ao toque.
- Preserve o que já funciona. Antes de alterar, leia os arquivos pertinentes e confira as mudanças existentes.
- Use vocabulário inicial próprio; sem aprendizado do texto digitado ou histórico da área de transferência. Não inclua rede, backend, IA, captura automática de tela, memória de conversas ou perfis neste incremento.
- A escolha da pasta exige iniciativa do usuário. Não solicite acesso amplo à galeria, gravação de arquivos ou MediaProjection; não abra o seletor automaticamente na instalação.
- Não incorpore um fork de teclado nem escolha uma licença sem uma decisão do projeto.

## Verificação proporcional

- O usuário quer criar e experimentar; não exige bateria de testes automatizados ou workflows de CI.
- Compile o APK no CI03 a partir de `android/` com `./gradlew assembleDebug` e faça a rodada de até sete verificações em `docs/TESTE-MANUAL.md`.
- Registre o resultado real. Diferencie compilação, instalação, relato do usuário e execução do roteiro; uma etapa não comprova as demais.
- O campo Experimente aqui aceita só texto. Valide a inserção de imagens no aplicativo de destino compatível.
- Não declare funcionamento em aparelho, publicação ou aprovação na Play Store sem evidência correspondente.

## Ambiente e dados

- Confira a integração existente de `apk.escossio.com` antes de distribuir uma versão.
- Não implante backend nem altere infraestrutura de produção no AGT nesta fase. A distribuição autorizada do APK deve usar o canal existente, preservando outros aplicativos e sua configuração.
- Nunca adicione segredos, keystores, conversas ou fotos pessoais, arquivos de SDK local ou APKs ao Git. Não publique o screenshot recebido como evidência.
- Nas fases futuras, o contexto previsto fica no celular. Perfis representam situações escolhidas pelo usuário, sem pressupor identificação automática de pessoas entre aplicativos.
- Voz com transcrição e melhoria de clareza, preservando o sentido e permitindo revisão antes do envio, é futura; não escolher nem integrar fornecedor ou backend agora.

Explique mudanças e limitações em português. Mantenha esta documentação curta e atualize o estado apenas após verificar.

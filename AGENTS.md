# Orientações do projeto

## Direção vigente

- Priorize as decisões mais recentes do usuário sobre propostas históricas.
- Teclado Android original em Kotlin, pacote `com.escossio.teclado`, nome Teclado. Preserve a base 0.1.0 e a 0.2.0: teclas cerca de 10% mais altas, linha permanente de dígitos e símbolos ao segurar, três sugestões offline e colagem compatível.
- A 0.2.1 é o último APK publicado. A pontuação foi aprovada por relato do usuário; Print continua sem diagnóstico confirmado. Suspenda novos ajustes de imagens e layout.
- Preserve o que já funciona. Antes de alterar, leia os arquivos pertinentes e confira as mudanças existentes.
- A fase atual é iniciar a integração OpenAI para sugestões do rascunho inteiro, começando pelo contrato, credencial dedicada e gateway. A proibição de rede e IA descreve as entregas até 0.2.1; não bloqueia essa implementação. Não declare consulta implementada ou ativada sem evidência.
- Fluxo previsto: rascunho em texto, pedido explícito, revisão e aplicação escolhida pelo usuário. Sem consulta por tecla, envio autônomo, captura automática, aprendizado do texto digitado, memória de conversas ou perfis nesta etapa.
- Preserve a opção SAF existente, somente de leitura e iniciada pelo usuário. Não adicione acesso amplo à galeria ou MediaProjection; não retome refinamentos de imagens ou layout nesta preparação. Anúncios e divulgação ficam adiados.
- Não incorpore um fork de teclado nem escolha uma licença sem uma decisão do projeto.

## Verificação proporcional

- O usuário quer criar e experimentar; não exige bateria de testes automatizados ou workflows de CI.
- Quando houver código Android novo, compile no CI03 a partir de `android/` com `./gradlew assembleDebug` e use o roteiro manual curto. Preparação documental ou de credencial não comprova integração.
- Registre o resultado real. Diferencie compilação, instalação, relato do usuário e execução do roteiro; uma etapa não comprova as demais.
- O campo Experimente aqui aceita só texto; não retome a investigação de imagens nesta etapa.
- Não declare funcionamento em aparelho, publicação ou aprovação na Play Store sem evidência correspondente.

## Ambiente e dados

- Confira a integração existente de `apk.escossio.com` antes de distribuir uma versão.
- Use chave OpenAI nova e exclusiva deste projeto, apenas no servidor; nunca no APK ou Git. Não reutilize nem altere credenciais de outros projetos.
- Configure autenticação no gateway antes de expor a API. Implantação do backend é um passo separado, com configuração concreta; esta preparação não altera produção nem comprova operação. A distribuição autorizada de APK usa o canal existente, preservando os demais aplicativos.
- Nunca adicione segredos, keystores, conversas ou fotos pessoais, arquivos de SDK local ou APKs ao Git. Não publique o screenshot recebido como evidência.
- Nas fases futuras, o contexto previsto fica no celular. Perfis representam situações escolhidas pelo usuário, sem pressupor identificação automática de pessoas entre aplicativos.
- Voz com transcrição e melhoria de clareza, preservando o sentido e permitindo revisão antes do envio, continua futura. A escolha atual de OpenAI para texto não inclui implementar microfone agora.

Explique mudanças e limitações em português. Mantenha esta documentação curta e atualize o estado apenas após verificar.

# Roadmap curto

## Fase 0 — digitar e experimentar

O teclado mínimo em Kotlin, versão 0.1.0, foi compilado com sucesso no CI03. O próximo passo é instalar o APK do piloto e experimentar no aparelho; esse teste de uso ainda não foi realizado. A distribuição usa o catálogo existente de `apk.escossio.com`.

O critério inicial é digitar em português, alternar letras e símbolos, apagar, usar Enter e trocar de teclado. IA e infraestrutura remota ficam para os incrementos seguintes.

## Depois do teclado básico

1. Melhorar a digitação a partir do uso observado, preservando a base funcional.
2. Acrescentar assistência ao rascunho: o usuário escreve, solicita sugestões e escolhe o que aplicar.
3. Avaliar contexto opcional, incluindo screenshot, com armazenamento local no celular e regras explícitas de uso.
4. Avaliar perfis de situação escolhidos pelo usuário, como conhecer alguém e continuar a conversa entre Tinder e WhatsApp.

Um perfil não comprova identidade nem autoriza vincular automaticamente interlocutores de aplicativos diferentes. O envio de conteúdo a um modelo, se necessário, será uma decisão separada de seu armazenamento local.

## Decisões ainda abertas

Licença, fornecedor de IA, autenticação, limites de uso, retenção de contexto, implantação futura no AGT e requisitos de publicação na Play Store. Nenhum desses itens está implementado ou validado pela fase 0.

A arquitetura v0.1 anterior serve como referência de discussão, sem impor backend, nuvem ou testes além do escopo atual.

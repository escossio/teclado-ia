# Teste manual do piloto

Histórico: uso básico na 0.1.0, colar texto na 0.2.0 e pontuação na 0.2.1 aprovados por relato do usuário. A 0.2.1 foi publicada e a regra de pontuação passou em oito casos focados no CI03. Print continua sem confirmação; ajustes de imagens e layout estão suspensos. A integração OpenAI ainda não foi implementada ou ativada: o roteiro abaixo fica para depois da implementação, sem presumir execução. Registre versão, aparelho, Android e resultados, usando apenas dados fictícios.

1. Conferir a base de digitação: acentos, maiúsculas, apagar, Enter, símbolos, colar texto e pontuação em `Olá, tudo bom?`, `3,14` e `https://exemplo.com/a?b=1`.
2. Digitar `Olá, cono voce está` e solicitar ajuda: receber uma sugestão para a frase inteira, preservando o sentido, além do autocompletar de palavras existente.
3. Revisar, aplicar ou descartar a sugestão; o texto deve continuar editável e a mensagem nunca deve ser enviada automaticamente.
4. Digitar sem solicitar ajuda e usar uma senha fictícia: não deve haver consulta automática por tecla nem captura de tela para completar o contexto.
5. Alterar o rascunho ou trocar de campo enquanto a consulta está pendente; uma resposta antiga não deve substituir o texto atual sem nova escolha do usuário.
6. No ambiente de teste do gateway, conferir recusa de acesso sem autenticação antes de expor a API e confirmar que a chave exclusiva não está no APK, no Git ou nos logs.
7. Simular indisponibilidade ou demora da consulta; o teclado deve preservar o rascunho e permitir continuar digitando, sem aplicar texto ou enviar mensagem por conta própria.

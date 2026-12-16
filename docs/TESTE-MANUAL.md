# Teste manual do piloto

0.1.0: uso básico aprovado por relato do usuário. 0.2.0: compilada e publicada; o usuário confirmou colar texto e relatou problema de pontuação. 0.2.1: **compilada e publicada; roteiro em aparelho não executado**. A regra de pontuação passou em oito casos focados no CI03. Esses registros não equivalem à execução integral deste roteiro. Registre APK, aparelho, Android, data e resultado; use apenas texto, senha fictícia e imagem de teste, sem publicar dados pessoais.

1. Atualizar e selecionar Teclado; conferir troca de teclado, acentos, maiúsculas, apagar, Enter e linha permanente de dígitos com símbolos ao segurar, sem teclas cortadas ou envio involuntário.
2. Completar `Olá` por sugestão, inserir vírgula e continuar até `Olá, tudo bom?`; conferir ausência de espaço antes da pontuação. Escrever também `3,14` e `https://exemplo.com/a?b=1`, preservando números e endereço sem espaços acrescentados.
3. Aplicar sugestões no fim da palavra; conferir que desaparecem com seleção, cursor no meio da palavra, mudança de campo e campo de senha fictícia, sem alterar texto alheio à palavra.
4. Copiar e colar texto com acentos e quebra de linha; conferir clipboard vazio e ausência de histórico. Se houver uma imagem copiada e acessível, testar colagem em editor compatível e indisponibilidade nos demais.
5. Confirmar que Capturas recentes começa desativado e não abre o seletor sozinho. Escolher manualmente a pasta usada pelo aparelho, conferir o status e reabrir o aplicativo para verificar a persistência; cancelar o seletor deve manter a escolha anterior.
6. Criar uma captura de teste e, em até 10 minutos, abrir um campo que aceite imagens no aplicativo de destino; tocar em Print para inserir. Nada deve ser inserido ou enviado automaticamente. Experimente aqui aceita só texto e não deve exibir Print; capturas antigas não devem ser oferecidas.
7. Desativar Capturas recentes e reabrir o aplicativo: acesso e atalho devem permanecer desativados. Se o provedor revogar o acesso, conferir indisponibilidade sem travamento ou perda do rascunho.

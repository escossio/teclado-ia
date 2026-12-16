# OpenAI: preparação da assistência ao rascunho

**Estado:** proposta técnica para o próximo incremento. Este documento não implementa nem ativa consultas.
OpenAI está confirmada para texto. O usuário informou que gerou a chave exclusiva; sua instalação e autenticação ainda não foram confirmadas. Modelo e implantação do backend continuam pendentes.

## Direção confirmada

- Usar uma chave OpenAI nova e exclusiva deste projeto, somente no servidor; nunca no APK, Git ou logs.
- Melhorar o rascunho inteiro em português brasileiro, preservando sentido, tom e informações.
- Consultar apenas após ação explícita; apresentar a sugestão para revisão e aplicar somente por escolha do usuário.
- Preservar a digitação e as sugestões locais existentes. Voz, imagens como contexto e memória de conversas ficam fora deste incremento.

## Fluxo proposto

1. O usuário escreve e toca em **Melhorar mensagem**.
2. O teclado captura o texto completo do campo e envia o pedido ao gateway autenticado.
3. O gateway valida identidade, limites e entrada, consulta a Responses API e devolve uma sugestão.
4. O teclado apresenta o texto completo com **Usar** e **Descartar**; aplicar não envia a mensagem no aplicativo de destino.

Não consultar por tecla, abertura do teclado ou atualização da barra. Não enviar clipboard, capturas ou conteúdo de outros campos.
Desabilitar a assistência em senhas e campos incompatíveis. Explicar que o rascunho solicitado será processado pelo servidor e pela OpenAI.

## Contrato Android → gateway

Proposta: `POST /v1/suggestions`, HTTPS, JSON e `Authorization: Bearer <token_individual_do_piloto>`.
Essa credencial autentica o aplicativo no gateway; não é a chave OpenAI.

Pedido ilustrativo, com `request_id` único por solicitação:

```json
{"request_id":"UUID_DO_PEDIDO","draft":"nao vou conseguir ir hj podemos remarcar pra amanha?","locale":"pt-BR"}
```

Resposta ilustrativa:

```json
{"request_id":"UUID_DO_PEDIDO","suggestion":"Não vou conseguir ir hoje. Podemos remarcar para amanhã?"}
```

O servidor controla modelo, instruções e limites; esses parâmetros não são aceitos do cliente.
Erros retornam código estável e mensagem genérica, sem detalhes internos, rascunho ou credenciais.
Autenticação ausente/inválida, entrada inválida, cota excedida e indisponibilidade precisam de tratamento distinto.

## Snapshot e aplicação segura

Criar um `DraftSnapshot` em memória com pedido, sessão, conexão, texto integral, seleção e intervalo de substituição.
A captura precisa comprovar que representa o campo inteiro. Se for parcial, indisponível ou exceder o limite, não consultar nem substituir um fragmento silenciosamente.
Não reutilizar a leitura de 64 caracteres de `currentWord()` como se fosse a mensagem completa.

Ao receber a resposta e novamente ao tocar **Usar**, conferir pedido atual, sessão visível, mesma conexão, seleção e texto relido do campo.
Se o usuário editar, mudar de campo ou ocultar o teclado, invalidar a sugestão e cancelar o pedido local.
Aplicar somente sobre o intervalo conferido, sem apagar primeiro como tentativa de substituição e sem acionar `performEditorAction`.
O cancelamento local não garante que uma consulta já recebida pelo provedor deixe de consumir recursos.

## Gateway e Responses API

Um serviço pequeno é suficiente; autenticação deve estar pronta antes de expor o endpoint.
Proposta para o piloto: credencial individual provisionada após a instalação, com expiração e revogação; nenhum segredo compartilhado embutido no APK.
Identidades e contadores de cota podem exigir armazenamento pequeno; não é necessário persistir mensagens, criar filas ou guardar histórico.

O adaptador usa `POST https://api.openai.com/v1/responses`, com modelo configurável no servidor.
Separar instruções fixas do rascunho, enviado como conteúdo do usuário; preservar nomes, números, datas e negações, sem inventar fatos ou responder como destinatário.
Usar `store: false`, limite de saída configurável e resposta completa, sem streaming, ferramentas ou encadeamento de conversas nesta proposta.
Para uma sugestão textual, o gateway pode extrair o texto e montar o JSON do aplicativo.
Aceitar somente geração concluída e texto válido; tratar recusa, saída vazia, resposta incompleta e falha de API sem aplicar conteúdo parcial.
O modelo e seus parâmetros específicos serão definidos após comparar qualidade, latência e custo com rascunhos sintéticos.

## Limites e privacidade propostos

- Limite inicial de 4.000 caracteres, validado também no servidor, sem truncamento silencioso.
- Uma solicitação em andamento por identidade; prazo inicial de 20 segundos e cotas configuráveis, por exemplo 5 pedidos/minuto e 50/dia.
- Não repetir automaticamente pedidos cujo processamento anterior seja incerto. Falhas de rede preservam o rascunho e a digitação local.
- Registrar somente dados operacionais necessários: identificador técnico, duração, status e consumo; nunca corpo do pedido, resposta ou credenciais.
- Tratar rascunho e sugestão como dados transitórios, sem histórico no aplicativo ou gateway.

`store: false` não promete retenção zero na OpenAI: controles de abuso podem reter conteúdo por até 30 dias por padrão, com exceções documentadas.
A política de dados e os controles efetivos da organização/projeto precisam ser considerados antes da ativação.

## Configurar a chave no AGT

O script [configurar-openai-agt.py](../scripts/configurar-openai-agt.py) recebe a chave em uma entrada oculta no terminal e grava somente `OPENAI_API_KEY` em `/etc/teclado-ia/openai.env`, fora do repositório e do catálogo público de APKs. O diretório fica com permissão `700`; o arquivo, `600`, pertencente a `root:root`.

O utilitário foi instalado no AGT. Para inserir a chave já gerada, execute no terminal do servidor:

```bash
sudo /usr/local/sbin/teclado-configurar-openai
```

Cole a chave no prompt e pressione Enter. A chave não é aceita como argumento. Se o arquivo já existir, o script pede confirmação antes de substituí-lo. A entrada exige terminal com eco desativado; destinos com link simbólico são recusados. A gravação usa arquivo temporário com acesso restrito e substituição atômica.

Para instalar o mesmo utilitário a partir de uma cópia deste repositório:

```bash
sudo install -o root -g root -m 0755 scripts/configurar-openai-agt.py /usr/local/sbin/teclado-configurar-openai
```

Verificação focada executada no AGT com chave fictícia e diretório temporário: entrada oculta, permissões, preservação do arquivo ao cancelar ou informar formato inválido e recusa de link simbólico. Nenhuma chave real foi lida ou chamada de API realizada. O script não valida autenticação, não inicia serviços nem altera credenciais de outros projetos. O backend ainda precisa ser configurado para carregar esse arquivo.

## Próxima etapa

Depois da inserção da chave, confirmar sua presença sem revelar o conteúdo e preparar o gateway e a captura/revisão no teclado com este contrato. Definir a implantação do backend separadamente.
Este checkpoint inclui somente o utilitário de configuração no AGT; não inclui backend em operação, consulta funcionando em aparelho ou nova publicação de APK.

## Fontes oficiais

- [Início rápido da API](https://developers.openai.com/api/docs/quickstart)
- [Responses API](https://developers.openai.com/api/reference/resources/responses/methods/create)
- [Segurança de chaves](https://help.openai.com/en/articles/5112595-best-practices-for-api-key-safety)
- [Respostas estruturadas, recusas e saídas incompletas](https://developers.openai.com/api/docs/guides/structured-outputs?api-mode=responses)
- [Controles de dados e retenção](https://developers.openai.com/api/docs/guides/your-data)

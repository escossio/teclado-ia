package com.escossio.teclado

import java.text.Normalizer
import java.util.Locale

/**
 * Completação local por prefixo com um vocabulário inicial escrito para este projeto.
 * A ordem das palavras é uma prioridade editorial, não uma frequência medida.
 * Não usa correção por aproximação, previsão da próxima palavra ou aprendizado.
 * O chamador decide quando apresentar e aplicar as sugestões.
 */
object PortugueseAutocomplete {
    private enum class Capitalization { LOWER, INITIAL, UPPER }
    private data class Entry(val word: String, val folded: String)

    private val portuguese = Locale.forLanguageTag("pt-BR")
    private val combiningMarks = Regex("\\p{M}+")

    // Lista própria, escrita manualmente. Não foi importado um dicionário externo.
    private val vocabulary = """
        obrigado obrigada você vocês amanhã agora hoje ontem depois antes aqui ali lá bem bom boa sim não talvez claro certo
        oi olá opa tchau valeu desculpa desculpe desculpas perdão por favor beleza combinado tranquilo tranquila tudo nada algo alguém
        preciso precisamos precisa precisar consigo consegue conseguimos posso pode podemos quero quer queremos gostaria
        vamos vou vai vão fui foi fomos estou está estamos estão estava estavam estarei estávamos tenho tem temos têm tinha tinham
        ser estar ter ir fazer faz faço fazemos saber sabe sabemos sei dizer diz digo falar falo fala falamos
        conversar conversa conversando conversamos conversas mensagem mensagens responder resposta respostas respondeu respondendo enviar envio enviando enviado enviada
        chegar chego chega chegando chegou saindo sair saio sai saiu voltar volto volta voltando voltou passar passo passa passando passou
        ver vejo vê vemos vimos olhar olho olha olhando olhada ouvir ouço ouve escutar entender entendo entende entendido entendida explicar
        dia dias noite noites tarde tardes manhã cedo horário hora horas minuto minutos segundo segundos semana semanas mês meses ano anos
        tempo vez vezes momento pouco pouca poucos poucas muito muita muitos muitas mais menos ainda já sempre nunca quase também apenas
        se quando onde como qual quais quem quanto quantos quanta quantas que quê isso isto aquilo esse essa esses essas este esta estes estas
        para pelo pela pelos pelas até desde durante sobre entre sem com contra após perto longe dentro fora acima abaixo junto juntos juntas
        trabalho trabalhar trabalhando trabalhei serviço serviços empresa empresas equipe equipes colega colegas chefe cliente clientes projeto projetos reunião reuniões
        assunto assuntos detalhe detalhes ideia ideias plano planos proposta propostas situação situações problema problemas solução soluções dúvida dúvidas pergunta perguntas
        informação informações confirmação confirmar confirmado confirmada conferir confira revisão revisar ajustar ajuste ajustes mudar mudança mudanças melhorar melhor
        pior ótimo ótima excelente perfeito perfeita legal interessante importante necessário necessária urgente rápido rápida devagar fácil difícil simples complicado complicada
        feliz felicidade triste tristeza cansado cansada preocupado preocupada contente saudade saudades carinho amor amo gosto gostei gostar abraço abraços beijo beijos
        casa apartamento quarto sala cozinha banheiro porta janela chave chaves carro moto ônibus bicicleta rua avenida bairro cidade estado país endereço
        caminho viagem viajar viajando estrada trânsito esquina centro local lugar lugares destino saída entrada chegada retorno ida parada estacionamento
        família mãe pai filho filha filhos filhas irmão irmã irmãos irmãs avó avô avós primo prima tio tia amigo amiga amigos amigas
        almoço almoçar jantar café chá água suco leite pão queijo fruta frutas comida comer comendo fome sede lanche mercado supermercado padaria restaurante
        compra compras comprar comprei comprou pedido pedidos pedir pedi pede solicitado solicitar entregue entregar entrega entregas receber recebido recebida recebemos
        valor valores preço preços desconto descontos dinheiro cartão cartões conta contas pagar pago paga paguei pagamento pagamentos boleto saldo orçamento
        acesso acessar aberto aberta abrir abriu fechado fechada fechar fechou ligado ligada ligar ligou desligar telefone celular computador notebook tablet internet
        rede sinal conexão conectado desconectado sistema aplicativo aplicativos programa programas arquivo arquivos pasta pastas foto fotos imagem imagens vídeo vídeos áudio áudios
        texto textos teclado teclas tela botão botões número números contato contatos ligação ligações chamada chamadas código senha documento documentos anexo anexos
        funcionando funciona funcionar teste testes testar testei verificar verifiquei instalar instalação atualizar atualização versão versões opção opções configuração configurar configurações
        mande mandar manda mandou mandei mandando encaminhar encaminhei compartilhar compartilhei baixar download salvar salvo salva apagar removido remover copiar colar
        atenção cuidado cuidados ajuda ajudar ajudo ajudando apoio apoiar aceito aceitar aceitou aceitamos recusar recusei decisão decidir decidi escolhi escolher escolha
        certeza acredito acho achamos penso pensar pensando pensei espero esperar esperando esperei aguardando aguardar aguardo aguardamos lembrando lembrar lembro lembrei esqueci esquecer
        deixar deixo deixa deixei deixou levar levo leva levei levou trazer trago traz trouxe buscar busco busca buscou pegar pego pega peguei pegou
        começar começo começa comecei começou continuar continuo continua continuando terminar termino termina terminei terminou acabar acabei acabou cancelar cancelo cancelei cancelado cancelada
        resolver resolvo resolve resolvi resolvido resolvida tentar tento tenta tentei tentou fazendo feito feita feitos feitas conseguiria consegui conseguiu acontecer acontece aconteceu
        estudar estudo estudos estudando escola faculdade curso cursos aula aulas professor professora aluno aluna aprender aprendo aprendi leitura ler li livro livros caderno
        consulta médico médica hospital farmácia saúde descanso descansar dormir dormi acordar acordei acordado acordada exercício caminhada treino treinar força forte fraco recuperação
        segunda terça quarta quinta sexta sábado domingo janeiro fevereiro março abril maio junho julho agosto setembro outubro novembro dezembro aniversário feriado férias fim
        chuva chovendo sol calor vento previsão praia parque praça encontro passeio festa evento convite convidar convidado convidada celebrar parabéns sucesso sorte paz
        prioridade compromisso compromissos combinar combinamos combinaríamos atendimento atendendo atender atendo atendido atendida prazo prazos duração limite limites
    """.trimIndent().split(Regex("\\s+")).distinct()

    private val entries = vocabulary.map { Entry(it, fold(it)) }

    /**
     * Até [limit] palavras para prefixos de 2 a 48 caracteres, sem espaços.
     * Acentos são ignorados apenas na busca; as sugestões preservam a grafia da lista.
     * Uma palavra completa sem acento pode sugerir a versão acentuada primeiro.
     * Prefixos com mistura interna de maiúsculas/minúsculas não recebem sugestões.
     */
    fun suggest(prefix: String, limit: Int = 3): List<String> {
        if (limit <= 0 || prefix.length !in 2..48) return emptyList()
        val input = Normalizer.normalize(prefix, Normalizer.Form.NFC)
        if (input.length !in 2..48 || input.any { !it.isLetter() }) return emptyList()
        val capitalization = when {
            input.all { it.isUpperCase() } -> Capitalization.UPPER
            input.first().isUpperCase() && input.drop(1).all { it.isLowerCase() } ->
                Capitalization.INITIAL
            input.all { it.isLowerCase() } -> Capitalization.LOWER
            else -> return emptyList()
        }
        val key = fold(input)
        val result = ArrayList<String>(minOf(limit, entries.size))

        // Primeiro, correspondências completas normalizadas (ex.: voce -> você).
        // Depois, extensões do prefixo, mantendo a ordem editorial do vocabulário.
        for (exactMatch in listOf(true, false)) {
            for (entry in entries) {
                if ((entry.folded == key) != exactMatch || !entry.folded.startsWith(key)) continue
                val suggestion = when (capitalization) {
                    Capitalization.LOWER -> entry.word
                    Capitalization.INITIAL -> entry.word.replaceFirstChar { it.titlecase(portuguese) }
                    Capitalization.UPPER -> entry.word.uppercase(portuguese)
                }
                if (suggestion == input || suggestion in result) continue
                result.add(suggestion)
                if (result.size == limit) return result
            }
        }
        return result
    }

    private fun fold(value: String): String = combiningMarks.replace(
        Normalizer.normalize(value, Normalizer.Form.NFD), ""
    ).lowercase(portuguese)
}

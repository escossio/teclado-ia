package com.escossio.teclado

/** Planeja uma edição local; não lê o editor nem modifica texto por conta própria. */
object PortuguesePunctuation {
    data class Edit(val deleteBefore: Int, val text: String)

    private const val signs = ".,!?;:"
    private const val closing = ".,!?;:)]}\"'»”’…"
    private const val technicalCharacters = "@/_\\=+#.:"
    private val schemes = setOf("http", "https", "ftp", "file", "mailto", "tel", "sms", "ws", "wss")

    /**
     * O chamador deve limitar o uso a prosa, sem seleção, e revalidar o editor.
     * Só espaços ASCII imediatamente anteriores podem ser removidos.
     * Tokens técnicos reconhecíveis não recebem espaço automático.
     */
    fun plan(before: String, after: String, input: String): Edit? {
        if (input.length != 1 || input[0] !in signs) return null
        val literal = Edit(0, input)
        val spaces = before.takeLastWhile { it == ' ' }.length
        val left = before.dropLast(spaces)
        val previous = left.lastOrNull() ?: return literal
        // Não atravessar tabulação/quebra de linha nem consumir a indentação.
        if (previous.isWhitespace() || previous.isISOControl() ||
            Character.getType(previous) == Character.FORMAT.toInt()) return literal

        val sign = input[0]
        val next = after.firstOrNull()
        val token = left.takeLastWhile { !it.isWhitespace() }
            .trimStart('(', '[', '{', '\"', '\'', '“', '‘', '«')
        val technical = token.any { it in technicalCharacters } ||
            (token.any { it.isLetter() } && token.any { it.isDigit() }) ||
            (token.any { it.isLowerCase() } && token.drop(1).any { it.isUpperCase() }) ||
            (sign == '.' && token.equals("www", ignoreCase = true)) ||
            (sign == ':' && schemes.any { token.equals(it, ignoreCase = true) }) ||
            next?.let { it in "@/_\\=#" } == true
        val numericJoin = sign in ".,:" &&
            (previous.isDigit() || next?.isDigit() == true)
        val rightHasSeparator = next?.let { it.isWhitespace() || it in closing } == true

        // Sem espaço prévio, o ponto pode estar formando domínio, email ou número.
        val mayAddSpace = !technical && !numericJoin && !rightHasSeparator &&
            (sign != '.' || (spaces > 0 && previous.isLetter()))
        return Edit(spaces, input + if (mayAddSpace) " " else "")
    }
}

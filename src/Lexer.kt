import token.Token
import token.TokenType

class Lexer(private val input: String) {
    private var pos = 0
    private var currentChar: Char? = if (input.isNotEmpty()) input[0] else null
    var currentLineNum = 1

    private fun advance() {
        pos++
        currentChar = if (pos < input.length) input[pos] else null

        if (currentChar != null && currentChar == '\n') {
            currentLineNum++
        }
    }

    private fun skipWhitespace() {
        while (currentChar != null && currentChar!!.isWhitespace()) advance()
    }

    private fun readNumber(): String {
        val sb = StringBuilder()
        while (currentChar != null && currentChar!!.isDigit()) {
            sb.append(currentChar)
            advance()
        }
        return sb.toString()
    }

    private fun readIdentifier(): String {
        val sb = StringBuilder()
        while (currentChar != null && (currentChar!!.isLetterOrDigit() || currentChar == '_')) {
            sb.append(currentChar)
            advance()
        }
        return sb.toString()
    }

    fun nextToken(): Token {
        while (currentChar != null) {
            when {
                currentChar!!.isWhitespace() -> {
                    skipWhitespace()
                    continue
                }
                currentChar!!.isDigit() -> {
                    val num = readNumber()
                    return Token(TokenType.INTC, num)
                }
                currentChar!!.isLetter() -> {
                    val id = readIdentifier()
                    return when (id.uppercase()) {
                        "PROGRAM" -> Token(TokenType.PROGRAM, id)
                        "TYPE" -> Token(TokenType.TYPE, id)
                        "VAR" -> Token(TokenType.VAR, id)
                        "PROCEDURE" -> Token(TokenType.PROCEDURE, id)
                        "BEGIN" -> Token(TokenType.BEGIN, id)
                        "END" -> Token(TokenType.END, id)
                        "INTEGER" -> Token(TokenType.INTEGER, id)
                        "CHAR" -> Token(TokenType.CHAR, id)
                        "ARRAY" -> Token(TokenType.ARRAY, id)
                        "OF" -> Token(TokenType.OF, id)
                        "RECORD" -> Token(TokenType.RECORD, id)
                        "IF" -> Token(TokenType.IF, id)
                        "THEN" -> Token(TokenType.THEN, id)
                        "ELSE" -> Token(TokenType.ELSE, id)
                        "FI" -> Token(TokenType.FI, id)
                        "WHILE" -> Token(TokenType.WHILE, id)
                        "DO" -> Token(TokenType.DO, id)
                        "ENDWH" -> Token(TokenType.ENDWH, id)
                        "READ" -> Token(TokenType.READ, id)
                        "WRITE" -> Token(TokenType.WRITE, id)
                        "RETURN" -> Token(TokenType.RETURN, id)
                        else -> Token(TokenType.ID, id)
                    }
                }
                else -> {
                    val c = currentChar!!
                    advance()
                    when (c) {
                        ':' -> {
                            if (currentChar == '=') {
                                advance()
                                return Token(TokenType.ASSIGN, ":=")
                            } else throw RuntimeException("Invalid token ':'")
                        }
                        '<' -> return Token(TokenType.LT, "<")
                        '=' -> return Token(TokenType.EQ, "=")
                        '+' -> return Token(TokenType.PLUS, "+")
                        '-' -> return Token(TokenType.MINUS, "-")
                        '*' -> return Token(TokenType.MULT, "*")
                        '/' -> return Token(TokenType.DIV, "/")
                        '[' -> return Token(TokenType.LBRACKET, "[")
                        ']' -> return Token(TokenType.RBRACKET, "]")
                        '.' -> {
                            if (currentChar == '.') {
                                advance()
                                return Token(TokenType.DOTDOT, "..")
                            } else return Token(TokenType.DOT, ".")
                        }
                        ',' -> return Token(TokenType.COMMA, ",")
                        ';' -> return Token(TokenType.SEMI, ";")
                        '(' -> return Token(TokenType.LPAREN, "(")
                        ')' -> return Token(TokenType.RPAREN, ")")
                        else -> throw RuntimeException("Invalid character: $c")
                    }
                }
            }
        }
        return Token(TokenType.EOF, "")
    }
}
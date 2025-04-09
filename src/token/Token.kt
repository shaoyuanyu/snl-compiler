package token

class Token(val type: TokenType, val value: String) {
    override fun toString(): String = "token.Token($type, '$value')"
}
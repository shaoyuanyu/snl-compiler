class Token(val type: TokenType, val value: String) {
    override fun toString(): String = "Token($type, '$value')"
}
class Token(val type: TokenType, private val value: String) {
    override fun toString(): String = "Token($type, '$value')"
}
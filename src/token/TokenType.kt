package token

enum class TokenType {
    // Keywords
    PROGRAM, TYPE, VAR, PROCEDURE, BEGIN, END, INTEGER, CHAR, ARRAY, OF, RECORD,
    IF, THEN, ELSE, FI, WHILE, DO, ENDWH, READ, WRITE, RETURN,
    // Operators
    ASSIGN, LT, EQ, PLUS, MINUS, MULT, DIV,
    // Symbols
    LBRACKET, RBRACKET, DOTDOT, DOT, COMMA, SEMI, LPAREN, RPAREN,
    // Literals and identifiers
    ID, INTC,
    // End of file
    EOF
}
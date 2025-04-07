class Parser(private val lexer: Lexer) {
    private var currentToken = lexer.nextToken()

    private fun eat(type: TokenType) {
        if (currentToken.type == type) {
            println(currentToken)
            currentToken = lexer.nextToken()
        } else {
            error("[line ${lexer.lineNum}]: Expected $type, found ${currentToken.type}")
        }
    }

    fun parse() {
        parseProgram()
        eat(TokenType.EOF)
    }

    // 总程序
    private fun parseProgram() {
        parseProgramHead()
        parseDeclarePart()
        parseProgramBody()
    }

    // 程序头
    private fun parseProgramHead() {
        eat(TokenType.PROGRAM)
        parseProgramName()
    }
    private fun parseProgramName() {
        eat(TokenType.ID)
    }

    // 程序声明
    private fun parseDeclarePart() {
        parseTypeDec()
        parseVarDec()
        parseProcDec()
    }

    // 类型声明
    private fun parseTypeDec() {
        if (currentToken.type == TokenType.TYPE) {
            eat(TokenType.TYPE)
            parseTypeDecList()
        }
    }
    private fun parseTypeDecList() {
        parseTypeId()
        eat(TokenType.EQ)
        parseTypeName()
        eat(TokenType.SEMI)
        parseTypeDecMore()
    }
    private fun parseTypeDecMore() {
        if (currentToken.type == TokenType.ID) parseTypeDecList()
    }
    private fun parseTypeId() {
        eat(TokenType.ID)
    }

    // 类型
    private fun parseTypeName() {
        when (currentToken.type) {
            TokenType.INTEGER, TokenType.CHAR -> parseBaseType()
            TokenType.ARRAY, TokenType.RECORD -> parseStructureType()
            TokenType.ID -> eat(TokenType.ID)
            else -> error("Unexpected type name")
        }
    }
    private fun parseBaseType() {
        when (currentToken.type) {
            TokenType.INTEGER -> eat(TokenType.INTEGER)
            TokenType.CHAR -> eat(TokenType.CHAR)
            else -> error("Expected base type")
        }
    }
    private fun parseStructureType() {
        when (currentToken.type) {
            TokenType.ARRAY -> parseArrayType()
            TokenType.RECORD -> parseRecType()
            else -> error("Expected structure type")
        }
    }
    private fun parseArrayType() {
        eat(TokenType.ARRAY)
        eat(TokenType.LBRACKET)
        parseLow()
        eat(TokenType.DOTDOT)
        parseTop()
        eat(TokenType.RBRACKET)
        eat(TokenType.OF)
        parseBaseType()
    }
    private fun parseLow() = eat(TokenType.INTC)
    private fun parseTop() = eat(TokenType.INTC)
    private fun parseRecType() {
        eat(TokenType.RECORD)
        parseFieldDecList()
        eat(TokenType.END)
    }
    private fun parseFieldDecList() {
        when (currentToken.type) {
            TokenType.INTEGER, TokenType.CHAR -> {
                parseBaseType()
                parseIdList()
            }
            TokenType.ARRAY -> {
                parseArrayType()
                parseIdList()
            }
            else -> error("Expected field declaration")
        }
        eat(TokenType.SEMI)
        parseFieldDecMore()
    }
    private fun parseFieldDecMore() {
        if (currentToken.type in listOf(TokenType.INTEGER, TokenType.CHAR, TokenType.ARRAY)) {
            parseFieldDecList()
        }
    }
    private fun parseIdList() {
        eat(TokenType.ID)
        parseIdMore()
    }
    private fun parseIdMore() {
        if (currentToken.type == TokenType.COMMA) {
            eat(TokenType.COMMA)
            parseIdList()
        }
    }

    // 变量声明
    private fun parseVarDec() {
        if (currentToken.type == TokenType.VAR) {
            eat(TokenType.VAR)
            parseVarDecList()
        }
    }
    private fun parseVarDecList() {
        parseTypeName()
        parseVarIdList()
        eat(TokenType.SEMI)
        parseVarDecMore()
    }
    private fun parseVarDecMore() {
        if (currentToken.type in listOf(TokenType.ID, TokenType.INTEGER, TokenType.CHAR, TokenType.ARRAY, TokenType.RECORD)) {
            parseVarDecList()
        }
    }
    private fun parseVarIdList() {
        eat(TokenType.ID)
        parseVarIdMore()
    }
    private fun parseVarIdMore() {
        if (currentToken.type == TokenType.COMMA) {
            eat(TokenType.COMMA)
            parseVarIdList()
        }
    }

    // 过程声明
    private fun parseProcDec() {
        if (currentToken.type == TokenType.PROCEDURE) {
            parseProcDeclaration()
        }
    }
    private fun parseProcDeclaration() {
        eat(TokenType.PROCEDURE)
        parseProcName()
        eat(TokenType.LPAREN)
        parseParamList()
        eat(TokenType.RPAREN)
        eat(TokenType.SEMI)
        parseProcDecPart()
        parseProcBody()
        parseProcDecMore()
    }
    private fun parseProcDecMore() = parseProcDec()
    private fun parseProcName() = eat(TokenType.ID)

    // 参数声明
    private fun parseParamList() {
        if (currentToken.type != TokenType.RPAREN) parseParamDecList()
    }
    private fun parseParamDecList() {
        parseParam()
        parseParamMore()
    }
    private fun parseParamMore() {
        if (currentToken.type == TokenType.SEMI) {
            eat(TokenType.SEMI)
            parseParamDecList()
        }
    }
    private fun parseParam() {
        val isVar = currentToken.type == TokenType.VAR
        if (isVar) eat(TokenType.VAR)
        parseTypeName()
        parseFormList()
    }
    private fun parseFormList() {
        eat(TokenType.ID)
        parseFidMore()
    }
    private fun parseFidMore() {
        if (currentToken.type == TokenType.COMMA) {
            eat(TokenType.COMMA)
            parseFormList()
        }
    }

    // 过程中的声明部分
    private fun parseProcDecPart() = parseDeclarePart()

    // 过程体
    private fun parseProcBody() = parseProgramBody()

    // 主程序体
    private fun parseProgramBody() {
        eat(TokenType.BEGIN)
        parseStmList()
        eat(TokenType.END)
    }

    // 语句序列
    private fun parseStmList() {
        parseStm()
        parseStmMore()
    }
    private fun parseStmMore() {
        if (currentToken.type == TokenType.SEMI) {
            eat(TokenType.SEMI)
            parseStmList()
        }
    }

    // 语句
    private fun parseStm() {
        when (currentToken.type) {
            TokenType.IF -> parseConditionalStm()
            TokenType.WHILE -> parseLoopStm()
            TokenType.READ -> parseInputStm()
            TokenType.WRITE -> parseOutputStm()
            TokenType.RETURN -> parseReturnStm()
            TokenType.ID -> {
                eat(TokenType.ID)
                parseAssCall()
            }
            else -> error("Unexpected statement")
        }
    }
    private fun parseAssCall() {
//        when (currentToken.type) {
//            TokenType.ASSIGN -> parseAssignmentRest()
//            TokenType.LPAREN -> parseCallStmRest()
//            else -> error("Expected assignment or call")
//        }
        when (currentToken.type) {
            TokenType.LPAREN -> parseCallStmRest()
            else -> parseAssignmentRest()
        }
    }

    // 赋值语句
    private fun parseAssignmentRest() {
        parseVariableMore()
        eat(TokenType.ASSIGN)
        parseExp()
    }

    // 条件语句
    private fun parseConditionalStm() {
        eat(TokenType.IF)
        parseRelExp()
        eat(TokenType.THEN)
        parseStmList()
        eat(TokenType.ELSE)
        parseStmList()
        eat(TokenType.FI)
    }

    // 循环语句
    private fun parseLoopStm() {
        eat(TokenType.WHILE)
        parseRelExp()
        eat(TokenType.DO)
        parseStmList()
        eat(TokenType.ENDWH)
    }

    // 输入语句
    private fun parseInputStm() {
        eat(TokenType.READ)
        eat(TokenType.LPAREN)
        eat(TokenType.ID)
        eat(TokenType.RPAREN)
    }

    // 输出语句
    private fun parseOutputStm() {
        eat(TokenType.WRITE)
        eat(TokenType.LPAREN)
        parseExp()
        eat(TokenType.RPAREN)
    }

    // 返回语句
    private fun parseReturnStm() {
        eat(TokenType.RETURN)
        eat(TokenType.LPAREN)
        parseExp()
        eat(TokenType.RPAREN)
    }

    // 过程调用语句
    private fun parseCallStmRest() {
        eat(TokenType.LPAREN)
        parseActParamList()
        eat(TokenType.RPAREN)
    }
    private fun parseActParamList() {
        if (currentToken.type != TokenType.RPAREN) {
            parseExp()
            parseActParamMore()
        }
    }
    private fun parseActParamMore() {
        if (currentToken.type == TokenType.COMMA) {
            eat(TokenType.COMMA)
            parseActParamList()
        }
    }

    // 条件表达式
    private fun parseRelExp() {
        parseExp()
        if (currentToken.type in listOf(TokenType.LT, TokenType.EQ)) {
            eat(currentToken.type)
            parseExp()
        }
    }

    // 算术表达式
    private fun parseExp() {
        parseTerm()
        parseOtherTerm()
    }
    private fun parseOtherTerm() {
        if (currentToken.type in listOf(TokenType.PLUS, TokenType.MINUS)) {
            eat(currentToken.type)
            parseExp()
        }
    }

    // 项
    private fun parseTerm() {
        parseFactor()
        parseOtherFactor()
    }
    private fun parseOtherFactor() {
        if (currentToken.type in listOf(TokenType.MULT, TokenType.DIV)) {
            eat(currentToken.type)
            parseTerm()
        }
    }

    // 因子
    private fun parseFactor() {
        when (currentToken.type) {
            TokenType.LPAREN -> {
                eat(TokenType.LPAREN)
                parseExp()
                eat(TokenType.RPAREN)
            }
            TokenType.INTC -> eat(TokenType.INTC)
            else -> parseVariable()
        }
    }
    private fun parseVariable() {
        eat(TokenType.ID)
        parseVariableMore()
    }
    private fun parseVariableMore() {
        when (currentToken.type) {
            TokenType.LBRACKET -> {
                eat(TokenType.LBRACKET)
                parseExp()
                eat(TokenType.RBRACKET)
            }
            TokenType.DOT -> {
                eat(TokenType.DOT)
                parseFieldVar()
            }
            else -> {}
        }
    }
    private fun parseFieldVar() {
        eat(TokenType.ID)
        parseFieldVarMore()
    }
    private fun parseFieldVarMore() {
        if (currentToken.type == TokenType.LBRACKET) {
            eat(TokenType.LBRACKET)
            parseExp()
            eat(TokenType.RBRACKET)
        }
    }

    private fun error(msg: String): Nothing {
        throw RuntimeException(msg)
    }
}
import ast.*

class Parser(private val lexer: Lexer) {
    private var currentToken = lexer.nextToken()

    private fun eat(type: TokenType) {
        if (currentToken.type == type) {
            println(currentToken)
            currentToken = lexer.nextToken()
        } else {
            error("[line ${lexer.currentLineNum}]: Expected $type, found ${currentToken.type}")
        }
    }

    private fun error(msg: String): Nothing {
        throw RuntimeException(msg)
    }

    fun parse(): ASTreeNode {
        val ast = parseProgram()
        eat(TokenType.EOF)

        return ast
    }

    /**
     * 总程序
     *
     * Program ::= ProgramHead DeclarePart ProgramBody
     */
    private fun parseProgram(): ASTreeNode {
        val head = parseProgramHead()
        val declarePart = parseDeclarePart()
        val programBody = parseProgramBody()

        return ASTreeNode(RootNode).apply { this.children = listOf(head, declarePart, programBody) }
    }

    /**
     * 程序头
     *
     * ProgramHead ::= PROGRAM ProgramName
     */
    private fun parseProgramHead(): ASTreeNode {
        eat(TokenType.PROGRAM)
        val name = parseProgramName()

        return ASTreeNode(ProgramHeadNode).apply { this.children = listOf(name) }
    }
    // ProgramName ::= ID
    private fun parseProgramName(): ASTreeNode {
        val currentLine = lexer.currentLineNum
        val programName = currentToken.value

        eat(TokenType.ID)

        return ASTreeNode(IdentifierNode(lineNum = currentLine, identifier = programName))
    }

    /**
     * 程序声明
     *
     * DeclarePart ::= TypeDec VarDec ProcDec
     */
    private fun parseDeclarePart(): ASTreeNode {
        val typeDecList = parseTypeDec()
        val varDecList = parseVarDec()
        val procDecList = parseProcDec()

        // test
        return ASTreeNode(DeclarePartNode).apply { this.children = typeDecList + varDecList + procDecList }
    }

    /**
     * 类型声明
     *
     * TypeDec ::= ε | TypeDeclaration
     *
     * TypeDeclaration ::= TYPE TypeDecList
     */
    private fun parseTypeDec(): List<ASTreeNode> {
        return if (currentToken.type == TokenType.TYPE) {
            eat(TokenType.TYPE)
            parseTypeDecList()
        } else {
            emptyList()
        }
    }
    // TypeDecList ::= TypeId = TypeName; TypeDecMore
    private fun parseTypeDecList(): List<ASTreeNode> {
        val id = parseTypeId()
        eat(TokenType.EQ)
        val typeName = parseTypeName()
        eat(TokenType.SEMI)
        val more = parseTypeDecMore()

        // test
        return listOf(ASTreeNode(TypeDeclareNode).apply { children = listOf(typeName) + id }) + more
    }
    // TypeDecMore ::= ε | TypeDecList
    private fun parseTypeDecMore(): List<ASTreeNode> {
        return if (currentToken.type == TokenType.ID) parseTypeDecList() else emptyList()
    }
    // TypeId ::= ID
    private fun parseTypeId(): ASTreeNode {
        val line = lexer.currentLineNum
        val id = currentToken.value
        eat(TokenType.ID)

        return ASTreeNode(IdentifierNode(lineNum = line, identifier = id))
    }

    /**
     * 类型
     *
     * TypeName ::= BaseType | StructureType | ID
     */
    private fun parseTypeName(): ASTreeNode {
        return when (currentToken.type) {
            TokenType.INTEGER, TokenType.CHAR -> parseBaseType()
            TokenType.ARRAY, TokenType.RECORD -> parseStructureType()
            TokenType.ID -> {
                val line = lexer.currentLineNum

                eat(TokenType.ID)

                ASTreeNode(IdentifierDecNode(lineNum = line))
            }
            else -> error("[line ${lexer.currentLineNum}] Unexpected type name: ${currentToken.type}")
        }
    }
    private fun parseBaseType(): ASTreeNode {
        return when (currentToken.type) {
            TokenType.INTEGER -> {
                val line = lexer.currentLineNum

                eat(TokenType.INTEGER)

                ASTreeNode(IntegerDecNode(lineNum = line))
            }
            TokenType.CHAR -> {
                val line = lexer.currentLineNum

                eat(TokenType.CHAR)

                ASTreeNode(CharDecNode(lineNum = line))
            }
            else -> error("[line ${lexer.currentLineNum}] Expected INTEGER or CHAR, but found ${currentToken.type}")
        }
    }
    private fun parseStructureType(): ASTreeNode {
        return when (currentToken.type) {
            TokenType.ARRAY -> parseArrayType()
            TokenType.RECORD -> parseRecType()
            else -> error("[line ${lexer.currentLineNum}] Expected structure type: ${currentToken.type}")
        }
    }
    private fun parseArrayType(): ASTreeNode {
        val line = lexer.currentLineNum

        eat(TokenType.ARRAY)
        eat(TokenType.LBRACKET)
        parseLow()
        eat(TokenType.DOTDOT)
        parseTop()
        eat(TokenType.RBRACKET)
        eat(TokenType.OF)
        parseBaseType()

        return ASTreeNode(ArrayDecNode(lineNum = line))
    }
    private fun parseLow() = eat(TokenType.INTC)
    private fun parseTop() = eat(TokenType.INTC)
    private fun parseRecType(): ASTreeNode {
        val line = lexer.currentLineNum

        eat(TokenType.RECORD)
        parseFieldDecList()
        eat(TokenType.END)

        return ASTreeNode(RecordDecNode(lineNum = line))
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
            else -> error("[line ${lexer.currentLineNum}] Expected field declaration INTEGER, CHAR or ARRAY, but found ${currentToken.type}")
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
    private fun parseVarDec(): List<ASTreeNode> {
        return if (currentToken.type == TokenType.VAR) {
            eat(TokenType.VAR)
            parseVarDecList()
        } else {
            emptyList()
        }
    }
    private fun parseVarDecList(): List<ASTreeNode> {
        val type = parseTypeName()
        val idList = parseVarIdList()
        eat(TokenType.SEMI)
        val more = parseVarDecMore()

        return listOf(ASTreeNode(VarDeclareNode).apply { children = listOf(type) + idList }) + more
    }
    private fun parseVarDecMore(): List<ASTreeNode> {
        return if (currentToken.type in listOf(TokenType.ID, TokenType.INTEGER, TokenType.CHAR, TokenType.ARRAY, TokenType.RECORD)) {
            parseVarDecList()
        } else {
            emptyList()
        }
    }
    private fun parseVarIdList(): List<ASTreeNode> {
        val line = lexer.currentLineNum
        val id = currentToken.value

        eat(TokenType.ID)
        val more = parseVarIdMore()

        return listOf(ASTreeNode(IdentifierNode(lineNum = line, identifier = id))) + more
    }
    private fun parseVarIdMore(): List<ASTreeNode> {
        return if (currentToken.type == TokenType.COMMA) {
            eat(TokenType.COMMA)
            parseVarIdList()
        } else {
            emptyList()
        }
    }

    // 过程声明
    private fun parseProcDec(): List<ASTreeNode> {
        return if (currentToken.type == TokenType.PROCEDURE) {
            parseProcDeclaration()
        } else {
            emptyList()
        }
    }
    private fun parseProcDeclaration(): List<ASTreeNode> {
        eat(TokenType.PROCEDURE)
        val procName = parseProcName()
        eat(TokenType.LPAREN)
        val paramList = parseParamList()
        eat(TokenType.RPAREN)
        eat(TokenType.SEMI)
        val procDecPart = parseProcDecPart()
        val procBody = parseProcBody()
        val more = parseProcDecMore()

        return listOf(ASTreeNode(ProcDeclareNode).apply { children = listOf(procName) + paramList + procDecPart + procBody }) + more
    }
    private fun parseProcDecMore() = parseProcDec()
    private fun parseProcName(): ASTreeNode {
        val line = lexer.currentLineNum
        val id = currentToken.value

        eat(TokenType.ID)

        return ASTreeNode(IdentifierNode(lineNum = line, identifier = id))
    }

    // 参数声明
    private fun parseParamList(): List<ASTreeNode> {
        return if (currentToken.type != TokenType.RPAREN) parseParamDecList() else emptyList()
    }
    private fun parseParamDecList(): List<ASTreeNode> {
        val param = parseParam()
        val more = parseParamMore()

        return listOf(param) + more
    }
    private fun parseParamMore(): List<ASTreeNode> {
        return if (currentToken.type == TokenType.SEMI) {
            eat(TokenType.SEMI)
            parseParamDecList()
        } else {
            emptyList()
        }
    }
    private fun parseParam(): ASTreeNode {
        val isVar = currentToken.type == TokenType.VAR
        if (isVar) eat(TokenType.VAR)
        val typeName = parseTypeName()
        val children = parseFormList()

        typeName.children = children

        return if (isVar) {
            ASTreeNode(VarDeclareNode).apply { this.children = listOf(typeName) }
        } else {
            typeName
        }
    }
    private fun parseFormList(): List<ASTreeNode> {
        val line = lexer.currentLineNum
        val id = currentToken.value

        eat(TokenType.ID)
        val more = parseFidMore()

        return listOf(ASTreeNode(IdentifierNode(lineNum = line, identifier = id))) + more
    }
    private fun parseFidMore(): List<ASTreeNode> {
        return if (currentToken.type == TokenType.COMMA) {
            eat(TokenType.COMMA)
            parseFormList()
        } else {
            emptyList()
        }
    }

    // 过程中的声明部分
    private fun parseProcDecPart(): ASTreeNode = parseDeclarePart()

    // 过程体
    private fun parseProcBody(): ASTreeNode = parseProgramBody()

    // 主程序体
    private fun parseProgramBody(): ASTreeNode {
        eat(TokenType.BEGIN)
        parseStmList()
        eat(TokenType.END)

        return ASTreeNode(StmListNode)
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
            else -> error("[line ${lexer.currentLineNum}] Unexpected statement: ${currentToken.type}")
        }
    }
    private fun parseAssCall() {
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
}
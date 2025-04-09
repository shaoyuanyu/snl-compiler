import ast.*
import token.TokenType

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
        return listOf(ASTreeNode(TypeDeclareNode).apply { children = listOf(id, typeName) }) + more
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
                val id = currentToken.value

                eat(TokenType.ID)

                ASTreeNode(IdentifierDecNode(lineNum = line)).apply { children = listOf(ASTreeNode(IdentifierNode(lineNum = line, identifier = id))) }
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
        val low = parseLow()
        eat(TokenType.DOTDOT)
        val top = parseTop()
        eat(TokenType.RBRACKET)
        eat(TokenType.OF)
        val type = parseBaseType()

        return ASTreeNode(ArrayDecNode(lineNum = line)).apply { children = listOf(low, top, type) }
    }
    private fun parseLow(): ASTreeNode {
        val line = lexer.currentLineNum
        val value = currentToken.value

        eat(TokenType.INTC)

        return ASTreeNode(ConstantNode(lineNum = line, constant = value))
    }
    private fun parseTop(): ASTreeNode {
        val line = lexer.currentLineNum
        val value = currentToken.value

        eat(TokenType.INTC)

        return ASTreeNode(ConstantNode(lineNum = line, constant = value))
    }
    // RecType ::= RECORD FieldDecList END
    private fun parseRecType(): ASTreeNode {
        val line = lexer.currentLineNum

        eat(TokenType.RECORD)
        val fieldDecList = parseFieldDecList()
        eat(TokenType.END)

        return ASTreeNode(RecordDecNode(lineNum = line)).apply { children = fieldDecList }
    }
    private fun parseFieldDecList(): List<ASTreeNode> {
        val dec = when (currentToken.type) {
            TokenType.INTEGER, TokenType.CHAR -> {
                val type = parseBaseType()
                val idList = parseIdList()

                type.apply { children = idList }
            }
            TokenType.ARRAY -> {
                val type = parseArrayType()
                val idList = parseIdList()

                type.apply { children += idList }
            }
            else -> error("[line ${lexer.currentLineNum}] Expected field declaration INTEGER, CHAR or ARRAY, but found ${currentToken.type}")
        }
        eat(TokenType.SEMI)
        val more = parseFieldDecMore()

        return listOf(dec) + more
    }
    private fun parseFieldDecMore(): List<ASTreeNode> {
        return if (currentToken.type in listOf(TokenType.INTEGER, TokenType.CHAR, TokenType.ARRAY)) {
            parseFieldDecList()
        } else {
            emptyList()
        }
    }
    private fun parseIdList(): List<ASTreeNode> {
        val line = lexer.currentLineNum
        val id = currentToken.value

        eat(TokenType.ID)
        val more = parseIdMore()

        return listOf(ASTreeNode(IdentifierNode(lineNum = line, identifier = id))) + more
    }
    private fun parseIdMore(): List<ASTreeNode> {
        return if (currentToken.type == TokenType.COMMA) {
            eat(TokenType.COMMA)
            parseIdList()
        } else {
            emptyList()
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

        var node = typeName
        while (node.children.isNotEmpty()) {
            node = node.children.first()
        }
        node.children = children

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
        val stmList = parseStmList()
        eat(TokenType.END)

        return ASTreeNode(StmListNode).apply { children = stmList }
    }

    // 语句序列
    private fun parseStmList(): List<ASTreeNode> {
        val stm = parseStm()
        val more = parseStmMore()

        return listOf(stm) + more
    }
    private fun parseStmMore(): List<ASTreeNode> {
        return if (currentToken.type == TokenType.SEMI) {
            eat(TokenType.SEMI)
            parseStmList()
        } else {
            emptyList()
        }
    }

    // 语句
    private fun parseStm(): ASTreeNode {
        return when (currentToken.type) {
            TokenType.IF -> parseConditionalStm()
            TokenType.WHILE -> parseLoopStm()
            TokenType.READ -> parseInputStm()
            TokenType.WRITE -> parseOutputStm()
            TokenType.RETURN -> parseReturnStm()
            TokenType.ID -> {
                val id = parseVariable()
                val assCall = parseAssCall()

                assCall.apply { this.children = listOf(id) + this.children }
            }
            else -> error("[line ${lexer.currentLineNum}] Unexpected statement: ${currentToken.type}")
        }
    }
    private fun parseAssCall(): ASTreeNode {
        return when (currentToken.type) {
            TokenType.LPAREN -> parseCallStmRest()
            else -> parseAssignmentRest()
        }
    }

    // 赋值语句
    private fun parseAssignmentRest(): ASTreeNode {
        val line = lexer.currentLineNum

        eat(TokenType.ASSIGN)
        val exp = parseExp()

        return ASTreeNode(AssignNode(lineNum = line)).apply { children = listOf(exp) }
    }

    // 条件语句
    private fun parseConditionalStm(): ASTreeNode {
        val line = lexer.currentLineNum

        eat(TokenType.IF)
        val relExp = parseRelExp()
        eat(TokenType.THEN)
        val stmListThen = parseStmList()
        eat(TokenType.ELSE)
        val stmListElse = parseStmList()
        eat(TokenType.FI)

        return ASTreeNode(IfNode(lineNum = line)).apply { children = listOf(relExp) + ASTreeNode(StmListNode).apply { children = stmListThen } + ASTreeNode(StmListNode).apply { children = stmListElse } }
    }

    // 循环语句
    private fun parseLoopStm(): ASTreeNode {
        val line = lexer.currentLineNum

        eat(TokenType.WHILE)
        val relExp = parseRelExp()
        eat(TokenType.DO)
        val stmList = parseStmList()
        eat(TokenType.ENDWH)

        // tbc
        return ASTreeNode(WhileNode(lineNum = line)).apply { children = listOf(relExp) + ASTreeNode(StmListNode).apply { children = stmList } }
    }

    // 输入语句
    private fun parseInputStm(): ASTreeNode {
        val line = lexer.currentLineNum

        eat(TokenType.READ)
        eat(TokenType.LPAREN)
        val id = currentToken.value
        eat(TokenType.ID)
        eat(TokenType.RPAREN)

        // tbc
        return ASTreeNode(ReadNode(lineNum = line)).apply { children = listOf(ASTreeNode(IdentifierNode(lineNum = line, identifier = id))) }
    }

    // 输出语句
    private fun parseOutputStm(): ASTreeNode {
        val line = lexer.currentLineNum

        eat(TokenType.WRITE)
        eat(TokenType.LPAREN)
        val exp = parseExp()
        eat(TokenType.RPAREN)

        // tbc
        return ASTreeNode(WriteNode(lineNum = line)).apply { children = listOf(exp) }
    }

    // 返回语句
    private fun parseReturnStm(): ASTreeNode {
        val line = lexer.currentLineNum

        eat(TokenType.RETURN)
        eat(TokenType.LPAREN)
        val exp = parseExp()
        eat(TokenType.RPAREN)

        return ASTreeNode(ReturnNode(lineNum = line)).apply { children = listOf(exp) }
    }

    // 过程调用语句
    private fun parseCallStmRest(): ASTreeNode {
        val line = lexer.currentLineNum

        eat(TokenType.LPAREN)
        val paramList = parseActParamList()
        eat(TokenType.RPAREN)

        return ASTreeNode(CallNode(lineNum = line)).apply { children = paramList }
    }
    private fun parseActParamList(): List<ASTreeNode> {
        return if (currentToken.type != TokenType.RPAREN) {
            val exp = parseExp()
            val more = parseActParamMore()

            listOf(exp) + more
        } else {
            emptyList()
        }
    }
    private fun parseActParamMore(): List<ASTreeNode> {
        return if (currentToken.type == TokenType.COMMA) {
            eat(TokenType.COMMA)
            parseActParamList()
        } else {
            emptyList()
        }
    }

    // 条件表达式
    private fun parseRelExp(): ASTreeNode {
        val exp = parseExp()
        return if (currentToken.type in listOf(TokenType.LT, TokenType.EQ)) {
            val line = lexer.currentLineNum
            val op = currentToken.value

            eat(currentToken.type)

            ASTreeNode(OperatorNode(lineNum = line, operator = op)).apply { children = listOf(exp, parseExp()) }
        } else {
            exp
        }
    }

    // 算术表达式
    private fun parseExp(): ASTreeNode {
        val term = parseTerm()
        val right = parseOtherTerm()

        return right?.apply { children = listOf(term) + children } ?: term
    }
    private fun parseOtherTerm(): ASTreeNode? {
        return if (currentToken.type in listOf(TokenType.PLUS, TokenType.MINUS)) {
            val line = lexer.currentLineNum
            val op = currentToken.value

            eat(currentToken.type)

            ASTreeNode(OperatorNode(lineNum = line, operator = op)).apply { children = listOf(parseExp()) }
        } else {
            null
        }
    }

    // 项
    private fun parseTerm(): ASTreeNode {
        val factor = parseFactor()
        val right = parseOtherFactor()

        return right?.apply { children = listOf(factor) + children } ?: factor
    }
    private fun parseOtherFactor(): ASTreeNode? {
        return if (currentToken.type in listOf(TokenType.MULT, TokenType.DIV)) {
            val line = lexer.currentLineNum
            val op = currentToken.value

            eat(currentToken.type)

            ASTreeNode(OperatorNode(lineNum = line, operator = op)).apply { children = listOf(parseTerm()) }
        } else {
            null
        }
    }

    // 因子
    private fun parseFactor(): ASTreeNode {
        return when (currentToken.type) {
            TokenType.LPAREN -> {
                eat(TokenType.LPAREN)
                val exp = parseExp()
                eat(TokenType.RPAREN)

                exp
            }
            TokenType.INTC -> {
                val line = lexer.currentLineNum
                val value = currentToken.value

                eat(TokenType.INTC)

                ASTreeNode(ConstantNode(lineNum = line, constant = value))
            }
            else -> parseVariable()
        }
    }
    private fun parseVariable(): ASTreeNode {
        val line = lexer.currentLineNum
        val id = currentToken.value

        eat(TokenType.ID)
        val children = parseVariableMore()

        return ASTreeNode(IdentifierNode(lineNum = line, identifier = id)).apply { this.children = children }
    }
    private fun parseVariableMore(): List<ASTreeNode> {
        return when (currentToken.type) {
            TokenType.LBRACKET -> {
                eat(TokenType.LBRACKET)
                val exp = parseExp()
                eat(TokenType.RBRACKET)

                listOf(exp)
            }
            TokenType.DOT -> {
                eat(TokenType.DOT)
                val fieldVar = parseFieldVar()

                fieldVar
            }
            else -> emptyList()
        }
    }
    private fun parseFieldVar(): List<ASTreeNode> {
        val line = lexer.currentLineNum
        val id = currentToken.value

        eat(TokenType.ID)
        val children = parseFieldVarMore()

        return listOf(ASTreeNode(IdentifierNode(lineNum = line, identifier = id)).apply { this.children = children })
    }
    private fun parseFieldVarMore(): List<ASTreeNode> {
        return if (currentToken.type == TokenType.LBRACKET) {
            eat(TokenType.LBRACKET)
            val exp = parseExp()
            eat(TokenType.RBRACKET)

            listOf(exp)
        } else {
            emptyList()
        }
    }
}
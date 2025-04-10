import ast.*
import symbol.*

class SemanticAnalyzer {
    private val scopeStack = mutableListOf(SymbolTable())
    private var currentScope: SymbolTable = scopeStack.last()
    private val errors = mutableListOf<String>()

    private fun addError(message: String, node: ASTreeNode?) {
        println("[error]")
        val line = (node?.data as? ASTNodeWithLine)?.lineNum ?: -1
        errors.add("[Line $line] $message")
    }

    private fun enterScope() {
        val newScope = SymbolTable(currentScope).apply {
            for (s in currentScope.symbols) {
                add(s.value)
            }
        }
        scopeStack.add(newScope)
        currentScope = scopeStack.last()
    }
    private fun enterBlankScope() {
        val newScope = SymbolTable()
        scopeStack.add(newScope)
        currentScope = scopeStack.last()
    }
    private fun exitScope() {
        scopeStack.removeLast()
        currentScope = scopeStack.lastOrNull() ?: run {
            scopeStack.add(SymbolTable())
            scopeStack.last()
        }
    }

    fun analyze(astRoot: ASTreeNode) {
        processNode(astRoot)
        if (errors.isNotEmpty()) {
            throw SemanticError(errors.joinToString("\n"))
        }
    }

    private fun processNode(node: ASTreeNode) {
        println("-----------------------------------------")
        println("[debug] processing ${node.data}")

        when (node.data) {
            is RootNode -> node.children.forEach { processNode(it) }
            is ProgramHeadNode -> processProgramHead(node)
            is DeclarePartNode -> processDeclarePart(node)
            is TypeDeclareNode -> processTypeDeclaration(node)
            is VarDeclareNode -> processVarDeclaration(node)
            is ProcDeclareNode -> processProcedure(node)
            is StmListNode -> processStmList(node)
            is IfNode -> node.children.forEach { processNode(it) }
            is WhileNode -> node.children.forEach { processNode(it) }
            is OperatorNode -> checkOperator(node.data.operator, node.children)
            is AssignNode -> checkAssignment(node)
            is CallNode -> checkCall(node)
            is ReadNode -> checkRead(node)
            is WriteNode -> checkWrite(node)
            is ReturnNode -> checkReturn(node)
            else -> node.children.forEach { processNode(it) }
        }

//        println("[Symbol Table Of GLOBAL Scope]")
//        println(globalScope)
    }

    private fun processProgramHead(node: ASTreeNode) {
        val programName = node.children.firstOrNull()?.data as? IdentifierNode
        currentScope.add(SymbolEntry(name = programName?.identifier ?: "", kind = SymbolKind.PROCEDURE))
    }

    private fun processDeclarePart(node: ASTreeNode) {
        node.children.forEach { processNode(it) }
    }

    private fun processTypeDeclaration(node: ASTreeNode) {
        println("[debug] type declaration:\n${node.toTreeString()}\n")

        val (typeNameNode, typeDefNode) = node.children.take(2)
        val typeName = (typeNameNode.data as? IdentifierNode)?.identifier ?: run {
            addError("Missing type name", node)
            return
        }

        val type = when (typeDefNode.data) {
            is ArrayDecNode -> resolveArrayType(typeDefNode)
            is RecordDecNode -> resolveRecordType(typeDefNode)
            is IntegerDecNode -> Type.IntegerType
            is CharDecNode -> Type.CharType
            is IdentifierDecNode -> resolveTypeRef(typeDefNode)
            else -> {
                addError("Invalid type definition for $typeName", typeDefNode)
                Type.ErrorType
            }
        }

        println("[debug] type name: $typeName, type: $type\n")

        currentScope.add(SymbolEntry(typeName, SymbolKind.TYPE, type))

//        println("[Symbol Table Of Current Scope]")
//        println(currentScope)
    }

    private fun resolveArrayType(node: ASTreeNode): Type {
        val constants = node.children
            .filter { it.data is ConstantNode }
            .take(2)

        val low = (constants.getOrNull(0)?.data as? ConstantNode)?.constant?.toIntOrNull() ?: run {
            addError("Invalid array lower bound", node)
            return Type.ErrorType
        }

        val high = (constants.getOrNull(1)?.data as? ConstantNode)?.constant?.toIntOrNull() ?: run {
            addError("Invalid array upper bound", node)
            return Type.ErrorType
        }

        if (low > high) {
            addError("Array bounds reversed: $low..$high", node)
        }

        val elementNode = node.children.getOrNull(2) ?: run {
            addError("Missing array element type", node)
            return Type.ErrorType
        }

        val elementType = resolveType(elementNode)
        return Type.ArrayType(elementType, low, high)
    }

    private fun resolveRecordType(node: ASTreeNode): Type {
//        println("[debug] record type:\n${node.toTreeString()}")

        enterBlankScope()

        // TODO:bug
        println("[Symbol Table Of RECORD Scope]")
        println(currentScope)

        node.children.forEach { processFieldDeclaration(it) }

        val type = Type.RecordType(currentScope)
        exitScope()

        return type
    }
    private fun processFieldDeclaration(node: ASTreeNode) {
//        println("[debug] field declaration:\n${node.toTreeString()}")

        val fieldType = resolveType(node)

        node.children
            .filter { it.data is IdentifierNode }
            .forEach { fieldNode ->
                val fieldName = (fieldNode.data as IdentifierNode).identifier
                currentScope.add(SymbolEntry(fieldName, SymbolKind.FIELD, fieldType))
            }
    }

    private fun resolveTypeRef(node: ASTreeNode): Type {
//        println("[debug] resolve type ref:\n${node.toTreeString()}")

        val typeName = (node.children.firstOrNull()?.data as? IdentifierNode)?.identifier ?: run {
            addError("Missing type reference", node)
            return Type.ErrorType
        }

//        println("[debug] [current scope] resolve type ref\n$currentScope")

        val entry = currentScope.lookup(typeName) ?: run {
            addError("Undefined type: $typeName", node)
            return Type.ErrorType
        }

        return when (entry.kind) {
            SymbolKind.TYPE -> entry.type ?: Type.ErrorType
            else -> {
                addError("$typeName is not a type", node)
                Type.ErrorType
            }
        }
    }

    private fun processVarDeclaration(node: ASTreeNode) {
        println("[debug] var declaration:\n${node.toTreeString()}\n")

        val typeNode = node.children.firstOrNull() ?: run {
            addError("Missing variable type", node)
            return
        }

        val varType = resolveType(typeNode)

        node.children.filter { it.data is IdentifierNode }
            .forEach { idNode ->
                val varName = (idNode.data as IdentifierNode).identifier
                currentScope.add(SymbolEntry(varName, SymbolKind.VARIABLE, varType))
            }

//        println("[Symbol Table Of Current Scope]")
//        println(currentScope)
    }

    private fun resolveType(node: ASTreeNode): Type {
        return when (node.data) {
            is IntegerDecNode -> Type.IntegerType
            is CharDecNode -> Type.CharType
            is ArrayDecNode -> resolveArrayType(node)
            is RecordDecNode -> resolveRecordType(node)
            is IdentifierDecNode -> resolveTypeRef(node)
            else -> {
                addError("Unsupported type", node)
                Type.ErrorType
            }
        }
    }

    private fun processProcedure(node: ASTreeNode) {
        println("[debug] procedure:\n${node.toTreeString()}\n")

        val procNameNode = node.children.firstOrNull() ?: run {
            addError("Anonymous procedure not allowed", node)
            return
        }
        val procName = (procNameNode.data as? IdentifierNode)?.identifier ?: run {
            addError("Invalid procedure name", procNameNode)
            return
        }

        val params = processParameters(node)

        println("[debug] params: $params")

        val procSymbol = SymbolEntry(procName, SymbolKind.PROCEDURE, parameters = params)
        currentScope.add(procSymbol)

        // Process procedure body
        enterScope()

        params.forEach { param ->
            currentScope.add(param.copy(kind = SymbolKind.PARAMETER))
        }

        node.children.filter { it.data is DeclarePartNode }
            .flatMap { it.children }
            .forEach { processNode(it) }

//        println("[debug] declare part end")

        node.children.filter { it.data is StmListNode }
            .forEach { processStmList(it) }

//        println("[debug] stm list end")

        println("[Symbol Table Of Current Scope]")
        println(currentScope)

        exitScope()
    }
    private fun processParameters(node: ASTreeNode): List<SymbolEntry> {
        return node.children.let {
                // 读取形参
                val paramList = mutableListOf<ASTreeNode>()
                for (child in it.drop(1)) {
                    if (child.data !is DeclarePartNode) {
                        paramList.add(child)
                    } else {
                        break
                    }
                }
                paramList
            }.map { paramNode ->
                lateinit var paramType: Type
                lateinit var paramName: String
                val isVar = paramNode.data is VarDeclareNode
                var typeNode = paramNode

                if (isVar) {
                    typeNode = paramNode.children.firstOrNull() ?: run {
                        addError("Missing param type", node)
                        return emptyList()
                    }
                }

                paramType = resolveType(typeNode)
                paramName = if (typeNode.data is IdentifierDecNode) {
                    (typeNode.children.firstOrNull()?.children?.firstOrNull()?.data as? IdentifierNode)?.identifier ?: run {
                        addError("Anonymous param not allowed", node)
                        return emptyList()
                    }
                } else {
                    (typeNode.children.firstOrNull()?.data as? IdentifierNode)?.identifier ?: run {
                        addError("Anonymous param not allowed", node)
                        return emptyList()
                    }
                }

                println("[debug] paramName: $paramName, paramType: $paramType")

                SymbolEntry(paramName, SymbolKind.PARAMETER, paramType, isVar)
            }
    }

    private fun processStmList(node: ASTreeNode) {
        node.children.forEach {
            processNode(it)
        }
    }

    private fun checkConditional(node: ASTreeNode) {
        println("[debug] check condition:\n${node.toTreeString()}\n")
        val conditionNode = node.children.first()
        val op = (conditionNode.data as OperatorNode).operator
        checkOperator(op, conditionNode.children)
    }

    private fun checkLoop(node: ASTreeNode) {
        println("[debug] check loop:\n${node.toTreeString()}\n")
        val conditionNode = node.children.first()
        val op = (conditionNode.data as OperatorNode).operator
        checkOperator(op, conditionNode.children)
    }

    private fun checkAssignment(node: ASTreeNode) {
        println("[debug] check assignment:\n${node.toTreeString()}\n")


        val targetType = resolveLValueType(node.children.first())
        val exprType = resolveExprType(node.children[1])

//        println("[debug] targetType:$targetType exprType:$exprType")

        if (targetType != exprType && targetType !is Type.ErrorType && exprType !is Type.ErrorType) {
            addError("Type mismatch in assignment: $targetType vs $exprType", node)
        }
    }
    private fun resolveLValueType(node: ASTreeNode): Type {
//        println("[debug] resolveLValueType:\n${node.toTreeString()}")
        return when {
            node.data is IdentifierNode -> {
                val varName = node.data.identifier
                val entry = currentScope.lookup(varName) ?: run {
                    addError("Undefined variable: $varName", node)
                    return Type.ErrorType
                }
                when (entry.kind) {
                    SymbolKind.VARIABLE, SymbolKind.PARAMETER -> when (entry.type) {
                        is Type.ArrayType -> entry.type.elementType
                        is Type.RecordType -> {
//                            println("[debug] record:\n${node.toTreeString()}")
                            val fieldItemName = (node.children.first().data as IdentifierNode).identifier

                            when (entry.type.fields.lookup(fieldItemName)?.type) {
                                is Type.ArrayType -> (entry.type.fields.lookup(fieldItemName)!!.type as Type.ArrayType).elementType
                                null -> Type.ErrorType
                                else -> entry.type.fields.lookup(fieldItemName)!!.type!!
                            }
                        }
                        null -> Type.ErrorType
                        else -> entry.type
                    }
                    else -> {
                        addError("$varName is not assignable", node)
                        Type.ErrorType
                    }
                }
            }
            node.children.any { it.data is OperatorNode } -> resolveExprType(node)
            else -> {
                addError("Invalid left-hand side in assignment", node)
                Type.ErrorType
            }
        }
    }
    private fun resolveExprType(node: ASTreeNode): Type {
//        println("[debug] resolveExprType:\n${node.toTreeString()}")

        return when (val data = node.data) {
            is ConstantNode -> when (data.constant.toIntOrNull()) {
                null -> Type.CharType
                else -> Type.IntegerType
            }
            is IdentifierNode -> {
                val entry = currentScope.lookup(data.identifier)
                when (entry?.type) {
                    is Type.ArrayType -> entry.type.elementType
                    is Type.RecordType -> {
                        if (node.children.isNotEmpty()) {
                            val fieldItemName = (node.children.first().data as IdentifierNode).identifier

                            when (entry.type.fields.lookup(fieldItemName)?.type) {
                                is Type.ArrayType -> (entry.type.fields.lookup(fieldItemName)!!.type as Type.ArrayType).elementType
                                null -> Type.ErrorType
                                else -> entry.type.fields.lookup(fieldItemName)!!.type!!
                            }
                        } else {
                            entry.type
                        }
                    }
                    null -> Type.ErrorType
                    else -> entry.type
                }
            }
            is OperatorNode -> {
                checkOperator(data.operator, node.children)
            }
            else -> node.children.firstOrNull()?.let { resolveExprType(it) } ?: Type.ErrorType
        }
    }
    private fun checkOperator(op: String, operands: List<ASTreeNode>): Type {
        val (t1, t2) = operands.map { resolveExprType(it) }
//        println("[debug] check op: $t1, $t2")

        return when (op) {
            "+", "-", "*", "/" -> {
                if (t1 == Type.IntegerType && t2 == Type.IntegerType) Type.IntegerType
                else {
                    addError("Operator $op requires integer operands", operands.firstOrNull())
                    Type.ErrorType
                }
            }
            "<", "=" -> {
                if (t1 == t2) Type.IntegerType else {
                    addError("Comparison operands type mismatch", operands.firstOrNull())
                    Type.ErrorType
                }
            }
            else -> Type.ErrorType
        }
    }

    private fun checkCall(node: ASTreeNode) {
        println("[debug] check call:\n${node.toTreeString()}")

        val procNameNode = node.children.firstOrNull() ?: return
        val procName = (procNameNode.data as? IdentifierNode)?.identifier ?: return

        val procSymbol = currentScope.lookup(procName) ?: run {
            addError("Undefined procedure: $procName", node)
            return
        }

        val actualParams = node.children.drop(1)
        val formalParams = procSymbol.parameters

        if (actualParams.size != formalParams.size) {
            addError("Parameter count mismatch for $procName (expected ${formalParams.size}, got ${actualParams.size})", node)
            return
        }

        actualParams.zip(formalParams).forEach { (actual, formal) ->
            val actualType = resolveExprType(actual)
            if (actualType != formal.type) {
                addError("Parameter type mismatch in $procName: expected ${formal.type}, got $actualType", actual)
            }
            if (formal.isVar && !isValidLValue(actual)) {
                addError("VAR parameter must be assignable", actual)
            }
        }
    }
    private fun isValidLValue(node: ASTreeNode): Boolean {
        return when {
            node.data is IdentifierNode -> true
            node.children.any { it.data is OperatorNode } -> false
            else -> node.children.any { isValidLValue(it) }
        }
    }

    private fun checkRead(node: ASTreeNode) {
        println("[debug] check read:\n${node.toTreeString()}")

        val readIdentifierType = resolveLValueType(node.children.first())

        if (readIdentifierType == Type.ErrorType) {
            addError("READ() needs legal id, found ${node.children.first().data}", node.children.first())
        }
    }

    private fun checkWrite(node: ASTreeNode) {
        println("[debug] check write:\n${node.toTreeString()}")

        val writeExprType = resolveExprType(node.children.first())

        if (writeExprType == Type.ErrorType) {
            addError("WRITE() needs legal expr, found ${node.children.first().toTreeString()}", node.children.first())
        }
    }

    private fun checkReturn(node: ASTreeNode) {
        println("[debug] check return:\n${node.toTreeString()}")

        val returnExprType = resolveExprType(node.children.first())

        if (returnExprType == Type.ErrorType) {
            addError("RETURN() needs legal expr, found ${node.children.first().toTreeString()}", node.children.first())
        }
    }
}

class SemanticError(message: String) : RuntimeException(message)

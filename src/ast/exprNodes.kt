package ast

data class OperatorNode(
    val lineNum: Int = 0,
    val operator: String,
): ASTNode

data class ConstantNode(
    val lineNum: Int = 0,
    val constant: String,
): ASTNode

data class IdentifierNode(
    val lineNum: Int = 0,
    val identifier: String,
): ASTNode
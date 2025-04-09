package ast

data class OperatorNode(
    override val lineNum: Int = 0,
    val operator: String,
): ASTNode, ASTNodeWithLine

data class ConstantNode(
    override val lineNum: Int = 0,
    val constant: String,
): ASTNode, ASTNodeWithLine

data class IdentifierNode(
    override val lineNum: Int = 0,
    val identifier: String,
): ASTNode, ASTNodeWithLine
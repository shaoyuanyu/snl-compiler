package ast

data class IfNode(
    override val lineNum: Int = 0,
): ASTNode, ASTNodeWithLine

data class WhileNode(
    override val lineNum: Int = 0,
): ASTNode, ASTNodeWithLine

data class AssignNode(
    override val lineNum: Int = 0,
): ASTNode, ASTNodeWithLine

data class ReadNode(
    override val lineNum: Int = 0,
): ASTNode, ASTNodeWithLine

data class WriteNode(
    override val lineNum: Int = 0,
): ASTNode, ASTNodeWithLine

data class CallNode(
    override val lineNum: Int = 0,
): ASTNode, ASTNodeWithLine

data class ReturnNode(
    override val lineNum: Int = 0,
): ASTNode, ASTNodeWithLine
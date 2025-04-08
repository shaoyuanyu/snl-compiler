package ast

data class IfNode(
    val lineNum: Int = 0,
): ASTNode

data class WhileNode(
    val lineNum: Int = 0,
): ASTNode

data class AssignNode(
    val lineNum: Int = 0,
): ASTNode

data class ReadNode(
    val lineNum: Int = 0,
): ASTNode

data class WriteNode(
    val lineNum: Int = 0,
): ASTNode

data class CallNode(
    val lineNum: Int = 0,
): ASTNode

data class ReturnNode(
    val lineNum: Int = 0,
): ASTNode
package ast

data class ArrayDecNode(
    val lineNum: Int = 0,
): ASTNode

data class CharDecNode(
    val lineNum: Int = 0,
): ASTNode

data class IntegerDecNode(
    val lineNum: Int = 0,
): ASTNode

data class RecordDecNode(
    val lineNum: Int = 0,
): ASTNode

data class IdentifierDecNode(
    val lineNum: Int = 0,
): ASTNode
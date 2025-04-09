package ast

data class ArrayDecNode(
    override val lineNum: Int = 0,
): ASTNode, ASTNodeWithLine

data class CharDecNode(
    override val lineNum: Int = 0,
): ASTNode, ASTNodeWithLine

data class IntegerDecNode(
    override val lineNum: Int = 0,
): ASTNode, ASTNodeWithLine

data class RecordDecNode(
    override val lineNum: Int = 0,
): ASTNode, ASTNodeWithLine

data class IdentifierDecNode(
    override val lineNum: Int = 0,
): ASTNode, ASTNodeWithLine
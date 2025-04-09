package ast

sealed interface ASTNode

interface ASTNodeWithLine {
    val lineNum: Int
}
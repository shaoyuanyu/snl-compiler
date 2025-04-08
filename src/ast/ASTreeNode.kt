package ast

class ASTreeNode(private val data: ASTNode) {
    var children: List<ASTreeNode> = emptyList()

    fun toTreeString(): String {
        val sb = StringBuilder().append("${data}\n") // 根节点
        children.forEach { child ->
            child.buildTreeString(sb, depth = 1)
        }
        return sb.toString().trimEnd()
    }

    private fun buildTreeString(
        sb: StringBuilder,
        depth: Int
    ) {
        // 生成前缀：每层缩进4空格 + 固定符号
        val prefix = " ".repeat((depth - 1) * 4) + "\\__ "
        sb.append("${prefix}${data}\n")
        // 递归子节点，深度递增
        children.forEach { child ->
            child.buildTreeString(sb, depth + 1)
        }
    }
}
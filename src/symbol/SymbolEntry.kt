package symbol

data class SymbolEntry(
    val name: String,
    val kind: SymbolKind,
    val type: Type? = null,
    val isVar: Boolean = false,
    val parameters: List<SymbolEntry> = emptyList()
)
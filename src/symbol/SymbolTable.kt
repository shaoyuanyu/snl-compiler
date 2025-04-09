package symbol

import SemanticError

class SymbolTable(private var parent: SymbolTable? = null) {
    val symbols = mutableMapOf<String, SymbolEntry>()

    fun add(symbol: SymbolEntry) {
        if (symbols.containsKey(symbol.name)) {
            throw SemanticError("Duplicate declaration: ${symbol.name}")
        }
        symbols[symbol.name] = symbol
    }

    fun lookup(name: String): SymbolEntry? {
        return symbols[name] ?: parent?.lookup(name)
    }

    fun lookupCurrent(name: String): SymbolEntry? {
        return symbols[name]
    }

    override fun toString(): String {
        return symbols.entries.joinToString("\n")
    }
}
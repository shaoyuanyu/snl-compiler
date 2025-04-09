package symbol

sealed class Type {
    data object ErrorType : Type()
    data object IntegerType : Type()
    data object CharType : Type()
    data class ArrayType(val elementType: Type, val low: Int, val high: Int) : Type()
    data class RecordType(val fields: SymbolTable) : Type()
    data class AliasType(val original: Type) : Type()
}
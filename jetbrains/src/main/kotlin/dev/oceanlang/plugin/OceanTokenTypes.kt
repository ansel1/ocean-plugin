package dev.oceanlang.plugin

import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType

class OceanTokenType(debugName: String) : IElementType(debugName, OceanLanguage) {
    override fun toString(): String = "OceanTokenType.${super.toString()}"
}

object OceanTokenTypes {
    @JvmField val WHITESPACE: IElementType = TokenType.WHITE_SPACE
    @JvmField val BAD_CHARACTER: IElementType = TokenType.BAD_CHARACTER

    @JvmField val LINE_COMMENT: IElementType = OceanTokenType("LINE_COMMENT")
    @JvmField val BLOCK_COMMENT: IElementType = OceanTokenType("BLOCK_COMMENT")
    @JvmField val STRING: IElementType = OceanTokenType("STRING")
    @JvmField val RAW_STRING: IElementType = OceanTokenType("RAW_STRING")
    @JvmField val CHARACTER: IElementType = OceanTokenType("CHARACTER")
    @JvmField val NUMBER: IElementType = OceanTokenType("NUMBER")

    @JvmField val KEYWORD: IElementType = OceanTokenType("KEYWORD")
    @JvmField val BUILTIN_TYPE: IElementType = OceanTokenType("BUILTIN_TYPE")
    @JvmField val BUILTIN_FUNCTION: IElementType = OceanTokenType("BUILTIN_FUNCTION")
    @JvmField val BUILTIN_CONSTANT: IElementType = OceanTokenType("BUILTIN_CONSTANT")

    @JvmField val TYPE: IElementType = OceanTokenType("TYPE")
    @JvmField val TYPE_PARAMETER: IElementType = OceanTokenType("TYPE_PARAMETER")
    @JvmField val FUNCTION_DECLARATION: IElementType = OceanTokenType("FUNCTION_DECLARATION")
    @JvmField val FUNCTION_CALL: IElementType = OceanTokenType("FUNCTION_CALL")
    @JvmField val NAMESPACE: IElementType = OceanTokenType("NAMESPACE")
    @JvmField val MEMBER: IElementType = OceanTokenType("MEMBER")
    @JvmField val ENUM_VARIANT: IElementType = OceanTokenType("ENUM_VARIANT")
    @JvmField val LABEL: IElementType = OceanTokenType("LABEL")
    @JvmField val IDENTIFIER: IElementType = OceanTokenType("IDENTIFIER")

    @JvmField val OPERATOR: IElementType = OceanTokenType("OPERATOR")
    @JvmField val LBRACE: IElementType = OceanTokenType("LBRACE")
    @JvmField val RBRACE: IElementType = OceanTokenType("RBRACE")
    @JvmField val LBRACK: IElementType = OceanTokenType("LBRACK")
    @JvmField val RBRACK: IElementType = OceanTokenType("RBRACK")
    @JvmField val LPAREN: IElementType = OceanTokenType("LPAREN")
    @JvmField val RPAREN: IElementType = OceanTokenType("RPAREN")
    @JvmField val COMMA: IElementType = OceanTokenType("COMMA")
    @JvmField val DOT: IElementType = OceanTokenType("DOT")
    @JvmField val SEMICOLON: IElementType = OceanTokenType("SEMICOLON")
    @JvmField val COLON: IElementType = OceanTokenType("COLON")
}

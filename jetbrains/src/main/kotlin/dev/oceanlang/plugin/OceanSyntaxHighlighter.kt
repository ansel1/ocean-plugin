package dev.oceanlang.plugin

import com.intellij.lexer.Lexer
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.HighlighterColors
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.editor.colors.TextAttributesKey.createTextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase
import com.intellij.psi.tree.IElementType

object OceanSyntaxHighlighter : SyntaxHighlighterBase() {
    val LINE_COMMENT: TextAttributesKey =
        createTextAttributesKey("OCEAN_LINE_COMMENT", DefaultLanguageHighlighterColors.LINE_COMMENT)
    val BLOCK_COMMENT: TextAttributesKey =
        createTextAttributesKey("OCEAN_BLOCK_COMMENT", DefaultLanguageHighlighterColors.BLOCK_COMMENT)
    val STRING: TextAttributesKey =
        createTextAttributesKey("OCEAN_STRING", DefaultLanguageHighlighterColors.STRING)
    val NUMBER: TextAttributesKey =
        createTextAttributesKey("OCEAN_NUMBER", DefaultLanguageHighlighterColors.NUMBER)
    val KEYWORD: TextAttributesKey =
        createTextAttributesKey("OCEAN_KEYWORD", DefaultLanguageHighlighterColors.KEYWORD)
    val BUILTIN_TYPE: TextAttributesKey =
        createTextAttributesKey("OCEAN_BUILTIN_TYPE", DefaultLanguageHighlighterColors.KEYWORD)
    val BUILTIN_FUNCTION: TextAttributesKey =
        createTextAttributesKey("OCEAN_BUILTIN_FUNCTION", DefaultLanguageHighlighterColors.PREDEFINED_SYMBOL)
    val BUILTIN_CONSTANT: TextAttributesKey =
        createTextAttributesKey("OCEAN_BUILTIN_CONSTANT", DefaultLanguageHighlighterColors.KEYWORD)
    val TYPE: TextAttributesKey =
        createTextAttributesKey("OCEAN_TYPE", DefaultLanguageHighlighterColors.CLASS_NAME)
    val TYPE_PARAMETER: TextAttributesKey =
        createTextAttributesKey("OCEAN_TYPE_PARAMETER", DefaultLanguageHighlighterColors.INTERFACE_NAME)
    val FUNCTION_DECLARATION: TextAttributesKey =
        createTextAttributesKey("OCEAN_FUNCTION_DECLARATION", DefaultLanguageHighlighterColors.FUNCTION_DECLARATION)
    val FUNCTION_CALL: TextAttributesKey =
        createTextAttributesKey("OCEAN_FUNCTION_CALL", DefaultLanguageHighlighterColors.FUNCTION_CALL)
    val NAMESPACE: TextAttributesKey =
        createTextAttributesKey("OCEAN_NAMESPACE", DefaultLanguageHighlighterColors.METADATA)
    val MEMBER: TextAttributesKey =
        createTextAttributesKey("OCEAN_MEMBER", DefaultLanguageHighlighterColors.INSTANCE_FIELD)
    val ENUM_VARIANT: TextAttributesKey =
        createTextAttributesKey("OCEAN_ENUM_VARIANT", DefaultLanguageHighlighterColors.CONSTANT)
    val LABEL: TextAttributesKey =
        createTextAttributesKey("OCEAN_LABEL", DefaultLanguageHighlighterColors.LABEL)
    val IDENTIFIER: TextAttributesKey =
        createTextAttributesKey("OCEAN_IDENTIFIER", DefaultLanguageHighlighterColors.IDENTIFIER)
    val OPERATOR: TextAttributesKey =
        createTextAttributesKey("OCEAN_OPERATOR", DefaultLanguageHighlighterColors.OPERATION_SIGN)
    val BRACES: TextAttributesKey =
        createTextAttributesKey("OCEAN_BRACES", DefaultLanguageHighlighterColors.BRACES)
    val BRACKETS: TextAttributesKey =
        createTextAttributesKey("OCEAN_BRACKETS", DefaultLanguageHighlighterColors.BRACKETS)
    val PARENTHESES: TextAttributesKey =
        createTextAttributesKey("OCEAN_PARENTHESES", DefaultLanguageHighlighterColors.PARENTHESES)
    val COMMA: TextAttributesKey =
        createTextAttributesKey("OCEAN_COMMA", DefaultLanguageHighlighterColors.COMMA)
    val DOT: TextAttributesKey =
        createTextAttributesKey("OCEAN_DOT", DefaultLanguageHighlighterColors.DOT)
    val SEMICOLON: TextAttributesKey =
        createTextAttributesKey("OCEAN_SEMICOLON", DefaultLanguageHighlighterColors.SEMICOLON)
    val BAD_CHARACTER: TextAttributesKey =
        createTextAttributesKey("OCEAN_BAD_CHARACTER", HighlighterColors.BAD_CHARACTER)

    override fun getHighlightingLexer(): Lexer = OceanLexer()

    override fun getTokenHighlights(tokenType: IElementType): Array<TextAttributesKey> = when (tokenType) {
        OceanTokenTypes.LINE_COMMENT -> pack(LINE_COMMENT)
        OceanTokenTypes.BLOCK_COMMENT -> pack(BLOCK_COMMENT)
        OceanTokenTypes.STRING, OceanTokenTypes.RAW_STRING, OceanTokenTypes.CHARACTER -> pack(STRING)
        OceanTokenTypes.NUMBER -> pack(NUMBER)
        OceanTokenTypes.KEYWORD -> pack(KEYWORD)
        OceanTokenTypes.BUILTIN_TYPE -> pack(BUILTIN_TYPE)
        OceanTokenTypes.BUILTIN_FUNCTION -> pack(BUILTIN_FUNCTION)
        OceanTokenTypes.BUILTIN_CONSTANT -> pack(BUILTIN_CONSTANT)
        OceanTokenTypes.TYPE -> pack(TYPE)
        OceanTokenTypes.TYPE_PARAMETER -> pack(TYPE_PARAMETER)
        OceanTokenTypes.FUNCTION_DECLARATION -> pack(FUNCTION_DECLARATION)
        OceanTokenTypes.FUNCTION_CALL -> pack(FUNCTION_CALL)
        OceanTokenTypes.NAMESPACE -> pack(NAMESPACE)
        OceanTokenTypes.MEMBER -> pack(MEMBER)
        OceanTokenTypes.ENUM_VARIANT -> pack(ENUM_VARIANT)
        OceanTokenTypes.LABEL -> pack(LABEL)
        OceanTokenTypes.IDENTIFIER -> pack(IDENTIFIER)
        OceanTokenTypes.OPERATOR, OceanTokenTypes.COLON -> pack(OPERATOR)
        OceanTokenTypes.LBRACE, OceanTokenTypes.RBRACE -> pack(BRACES)
        OceanTokenTypes.LBRACK, OceanTokenTypes.RBRACK -> pack(BRACKETS)
        OceanTokenTypes.LPAREN, OceanTokenTypes.RPAREN -> pack(PARENTHESES)
        OceanTokenTypes.COMMA -> pack(COMMA)
        OceanTokenTypes.DOT -> pack(DOT)
        OceanTokenTypes.SEMICOLON -> pack(SEMICOLON)
        OceanTokenTypes.BAD_CHARACTER -> pack(BAD_CHARACTER)
        else -> EMPTY
    }
}

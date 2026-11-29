package dev.oceanlang.plugin

import com.intellij.lexer.LexerBase
import com.intellij.psi.tree.IElementType

class OceanLexer : LexerBase() {
    private var buffer: CharSequence = ""
    private var endOffset: Int = 0
    private var tokenStart: Int = 0
    private var tokenEnd: Int = 0
    private var tokenType: IElementType? = null
    private var ctx: Int = CTX_NORMAL
    private var parenDepth: Int = 0

    override fun start(buffer: CharSequence, startOffset: Int, endOffset: Int, initialState: Int) {
        this.buffer = buffer
        this.endOffset = endOffset
        this.tokenStart = startOffset
        this.tokenEnd = startOffset
        this.tokenType = null
        this.ctx = initialState and 0x0F
        this.parenDepth = (initialState ushr 4) and 0x0FFF
        advance()
    }

    override fun getState(): Int = (ctx and 0x0F) or ((parenDepth and 0x0FFF) shl 4)

    override fun getTokenType(): IElementType? = tokenType

    override fun getTokenStart(): Int = tokenStart

    override fun getTokenEnd(): Int = tokenEnd

    override fun getBufferSequence(): CharSequence = buffer

    override fun getBufferEnd(): Int = endOffset

    override fun advance() {
        tokenStart = tokenEnd
        if (tokenStart >= endOffset) {
            tokenType = null
            return
        }

        val ch = buffer[tokenStart]
        if (ch == ' ' || ch == '\t' || ch == '\r' || ch == '\n') {
            var p = tokenStart + 1
            while (p < endOffset && (buffer[p] == ' ' || buffer[p] == '\t' || buffer[p] == '\r' || buffer[p] == '\n')) {
                p++
            }
            tokenEnd = p
            tokenType = OceanTokenTypes.WHITESPACE
            return
        }

        if (ch == '/' && tokenStart + 1 < endOffset) {
            val next = buffer[tokenStart + 1]
            if (next == '/') {
                var p = tokenStart + 2
                while (p < endOffset && buffer[p] != '\n') {
                    p++
                }
                tokenEnd = p
                tokenType = OceanTokenTypes.LINE_COMMENT
                return
            }
            if (next == '*') {
                tokenEnd = scanBlockComment(tokenStart + 2)
                tokenType = OceanTokenTypes.BLOCK_COMMENT
                return
            }
        }

        if (ch == '"') {
            tokenEnd = scanInterpretedString(tokenStart + 1)
            tokenType = OceanTokenTypes.STRING
            resetTransientCtx()
            return
        }

        if (ch == '`') {
            var p = tokenStart + 1
            while (p < endOffset && buffer[p] != '`') {
                p++
            }
            if (p < endOffset && buffer[p] == '`') {
                p++
            }
            tokenEnd = p
            tokenType = OceanTokenTypes.RAW_STRING
            resetTransientCtx()
            return
        }

        if (ch == '\'') {
            tokenEnd = scanCharLiteral(tokenStart + 1)
            tokenType = OceanTokenTypes.CHARACTER
            resetTransientCtx()
            return
        }

        if (ch in '0'..'9') {
            tokenEnd = scanNumber(tokenStart)
            tokenType = OceanTokenTypes.NUMBER
            resetTransientCtx()
            return
        }

        val cp = Character.codePointAt(buffer, tokenStart)
        if (isIdentStart(cp)) {
            var p = tokenStart + Character.charCount(cp)
            while (p < endOffset) {
                val c2 = Character.codePointAt(buffer, p)
                if (!isIdentContinue(c2)) break
                p += Character.charCount(c2)
            }
            tokenEnd = p
            val text = buffer.subSequence(tokenStart, tokenEnd).toString()
            tokenType = classifyWord(text)
            return
        }

        // Three-character operators / ellipsis
        if (tokenStart + 2 < endOffset) {
            val c1 = buffer[tokenStart + 1]
            val c2 = buffer[tokenStart + 2]
            if ((ch == '<' && c1 == '<' && c2 == '=') ||
                (ch == '>' && c1 == '>' && c2 == '=') ||
                (ch == '.' && c1 == '.' && c2 == '.')
            ) {
                tokenEnd = tokenStart + 3
                tokenType = OceanTokenTypes.OPERATOR
                resetTransientCtx()
                return
            }
        }

        // Two-character operators
        if (tokenStart + 1 < endOffset) {
            val c1 = buffer[tokenStart + 1]
            val isTwoCharOp = when (ch) {
                '-' -> c1 == '>' || c1 == '=' || c1 == '-'
                '=' -> c1 == '>' || c1 == '='
                '+' -> c1 == '=' || c1 == '+'
                '<' -> c1 == '=' || c1 == '<'
                '>' -> c1 == '=' || c1 == '>'
                '&' -> c1 == '=' || c1 == '&'
                '|' -> c1 == '=' || c1 == '|'
                '!', '*', '/', '%', '^', ':' -> c1 == '='
                else -> false
            }
            if (isTwoCharOp) {
                tokenEnd = tokenStart + 2
                tokenType = OceanTokenTypes.OPERATOR
                resetTransientCtx()
                return
            }
        }

        tokenEnd = tokenStart + 1
        tokenType = when (ch) {
            '{' -> {
                resetTransientCtx()
                OceanTokenTypes.LBRACE
            }
            '}' -> {
                resetTransientCtx()
                OceanTokenTypes.RBRACE
            }
            '[' -> {
                resetTransientCtx()
                OceanTokenTypes.LBRACK
            }
            ']' -> {
                resetTransientCtx()
                OceanTokenTypes.RBRACK
            }
            '(' -> {
                if (ctx == CTX_AFTER_FUNC) {
                    ctx = CTX_IN_FUNC_RECEIVER
                    parenDepth = 1
                } else if (ctx == CTX_IN_FUNC_RECEIVER) {
                    parenDepth++
                } else {
                    resetTransientCtx()
                }
                OceanTokenTypes.LPAREN
            }
            ')' -> {
                if (ctx == CTX_IN_FUNC_RECEIVER) {
                    parenDepth--
                    if (parenDepth <= 0) {
                        parenDepth = 0
                        ctx = CTX_AFTER_FUNC_RECEIVER
                    }
                } else {
                    resetTransientCtx()
                }
                OceanTokenTypes.RPAREN
            }
            ',' -> {
                resetTransientCtx()
                OceanTokenTypes.COMMA
            }
            ';' -> {
                resetTransientCtx()
                OceanTokenTypes.SEMICOLON
            }
            ':' -> {
                resetTransientCtx()
                OceanTokenTypes.COLON
            }
            '.' -> {
                if (ctx != CTX_IN_FUNC_RECEIVER) {
                    ctx = if (ctx == CTX_AFTER_CAP) CTX_AFTER_CAP_DOT else CTX_AFTER_DOT
                }
                OceanTokenTypes.DOT
            }
            '+', '-', '*', '/', '%', '^', '&', '|', '~', '!', '<', '>', '=', '?' -> {
                resetTransientCtx()
                OceanTokenTypes.OPERATOR
            }
            else -> {
                tokenEnd = tokenStart + Character.charCount(cp)
                resetTransientCtx()
                OceanTokenTypes.BAD_CHARACTER
            }
        }
    }

    private fun resetTransientCtx() {
        if (ctx != CTX_IN_FUNC_RECEIVER) {
            ctx = CTX_NORMAL
        }
    }

    private fun classifyWord(text: String): IElementType {
        val currentCtx = ctx
        if (currentCtx != CTX_IN_FUNC_RECEIVER) {
            ctx = CTX_NORMAL
        }

        if (text == "true" || text == "false" || text == "null") {
            return OceanTokenTypes.BUILTIN_CONSTANT
        }

        if (text == "any" || text == "mixed" || text == "varint" || text == "varuint") {
            return OceanTokenTypes.BUILTIN_TYPE
        }

        if (text in KEYWORDS) {
            if (currentCtx != CTX_IN_FUNC_RECEIVER) {
                when (text) {
                    "package" -> ctx = CTX_AFTER_PACKAGE
                    "struct", "enum", "interface", "type" -> ctx = CTX_AFTER_TYPE_DECL
                    "func" -> ctx = CTX_AFTER_FUNC
                    "break", "continue", "goto" -> ctx = CTX_AFTER_JUMP
                }
            }
            return OceanTokenTypes.KEYWORD
        }

        if (text == "forward" && nextSignificantWord() == "panic") {
            return OceanTokenTypes.KEYWORD
        }

        if (currentCtx == CTX_AFTER_PACKAGE) {
            return OceanTokenTypes.NAMESPACE
        }
        if (currentCtx == CTX_AFTER_TYPE_DECL) {
            return OceanTokenTypes.TYPE
        }
        if (currentCtx == CTX_AFTER_JUMP) {
            return OceanTokenTypes.LABEL
        }
        if ((currentCtx == CTX_AFTER_FUNC || currentCtx == CTX_AFTER_FUNC_RECEIVER) &&
            nextSignificantChar().let { it == '(' || it == '<' }
        ) {
            return OceanTokenTypes.FUNCTION_DECLARATION
        }

        val nextCh = nextSignificantChar()
        val firstCp = Character.codePointAt(text, 0)
        val isCapital = Character.isUpperCase(firstCp)

        if (currentCtx == CTX_AFTER_CAP_DOT) {
            if (isCapital) {
                return OceanTokenTypes.ENUM_VARIANT
            }
        }

        if (currentCtx == CTX_AFTER_DOT || currentCtx == CTX_AFTER_CAP_DOT) {
            if (looksLikeCall()) {
                return OceanTokenTypes.FUNCTION_CALL
            }
            if (!isCapital) {
                return OceanTokenTypes.MEMBER
            }
        }

        if (text in BUILTIN_TYPES) {
            return OceanTokenTypes.BUILTIN_TYPE
        }

        if (text in BUILTIN_FUNCTIONS && nextCh == '(') {
            return OceanTokenTypes.BUILTIN_FUNCTION
        }

        if (nextCh == '.' && text in STDLIB_PACKAGES) {
            return OceanTokenTypes.NAMESPACE
        }

        if (looksLikeCall()) {
            return if (isCapital) OceanTokenTypes.TYPE else OceanTokenTypes.FUNCTION_CALL
        }

        if (isCapital) {
            if (currentCtx != CTX_IN_FUNC_RECEIVER && nextCh == '.') {
                ctx = CTX_AFTER_CAP
            }
            if (text.length == 1) {
                return OceanTokenTypes.TYPE_PARAMETER
            }
            return OceanTokenTypes.TYPE
        }

        return OceanTokenTypes.IDENTIFIER
    }

    private fun skipWsAndComments(start: Int): Int {
        var p = start
        while (p < endOffset) {
            val c = buffer[p]
            if (c == ' ' || c == '\t' || c == '\r' || c == '\n') {
                p++
            } else if (c == '/' && p + 1 < endOffset && buffer[p + 1] == '/') {
                p += 2
                while (p < endOffset && buffer[p] != '\n') p++
            } else if (c == '/' && p + 1 < endOffset && buffer[p + 1] == '*') {
                p = scanBlockComment(p + 2)
            } else {
                break
            }
        }
        return p
    }

    private fun nextSignificantChar(): Char? {
        val p = skipWsAndComments(tokenEnd)
        return if (p < endOffset) buffer[p] else null
    }

    private fun nextSignificantWord(): String? {
        val p = skipWsAndComments(tokenEnd)
        if (p >= endOffset) return null
        val cp = Character.codePointAt(buffer, p)
        if (!isIdentStart(cp)) return null
        var q = p + Character.charCount(cp)
        while (q < endOffset) {
            val c2 = Character.codePointAt(buffer, q)
            if (!isIdentContinue(c2)) break
            q += Character.charCount(c2)
        }
        return buffer.subSequence(p, q).toString()
    }

    private fun looksLikeCall(): Boolean {
        var p = skipWsAndComments(tokenEnd)
        if (p >= endOffset) return false
        if (buffer[p] == '(') return true
        if (buffer[p] != '<') return false
        // Check balanced `<...>` without crossing `;`, `{`, `}`, `(`, `)`, `\n`, `&`, `|`
        var depth = 1
        p++
        while (p < endOffset && depth > 0) {
            val c = buffer[p]
            when (c) {
                '<' -> depth++
                '>' -> depth--
                ';', '{', '}', '(', ')', '\n', '&', '|' -> return false
            }
            p++
        }
        if (depth != 0) return false
        p = skipWsAndComments(p)
        return p < endOffset && buffer[p] == '('
    }

    private fun scanBlockComment(start: Int): Int {
        var p = start
        var depth = 1
        while (p < endOffset && depth > 0) {
            if (p + 1 < endOffset && buffer[p] == '/' && buffer[p + 1] == '*') {
                depth++
                p += 2
            } else if (p + 1 < endOffset && buffer[p] == '*' && buffer[p + 1] == '/') {
                depth--
                p += 2
            } else {
                p++
            }
        }
        return p
    }

    private fun scanInterpretedString(start: Int): Int {
        var p = start
        while (p < endOffset) {
            val c = buffer[p]
            if (c == '\\') {
                p++
                if (p < endOffset) {
                    if (buffer[p] == '\r' && p + 1 < endOffset && buffer[p + 1] == '\n') {
                        p += 2
                    } else {
                        p++
                    }
                }
            } else if (c == '\n') {
                break
            } else if (c == '"') {
                p++
                break
            } else {
                p++
            }
        }
        return p
    }

    private fun scanCharLiteral(start: Int): Int {
        var p = start
        while (p < endOffset) {
            val c = buffer[p]
            if (c == '\\') {
                p = minOf(p + 2, endOffset)
            } else if (c == '\n') {
                break
            } else if (c == '\'') {
                p++
                break
            } else {
                p++
            }
        }
        return p
    }

    private fun scanNumber(start: Int): Int {
        var p = start
        var base = 10
        if (buffer[p] == '0' && p + 1 < endOffset) {
            when (buffer[p + 1]) {
                'x', 'X' -> { base = 16; p += 2 }
                'b', 'B' -> { base = 2; p += 2 }
                'o', 'O' -> { base = 8; p += 2 }
            }
        }
        while (p < endOffset && isDigitInBase(buffer[p], base)) {
            p++
        }
        if (p + 1 < endOffset && buffer[p] == '.' && isDigitInBase(buffer[p + 1], base)) {
            p++
            while (p < endOffset && isDigitInBase(buffer[p], base)) {
                p++
            }
        }
        if (base == 10 && p < endOffset && (buffer[p] == 'e' || buffer[p] == 'E')) {
            var expPos = p + 1
            if (expPos < endOffset && (buffer[expPos] == '+' || buffer[expPos] == '-')) {
                expPos++
            }
            if (expPos < endOffset && buffer[expPos] in '0'..'9') {
                p = expPos + 1
                while (p < endOffset && buffer[p] in '0'..'9') {
                    p++
                }
            }
        }
        return p
    }

    private fun isDigitInBase(c: Char, base: Int): Boolean = when (base) {
        2 -> c == '0' || c == '1'
        8 -> c in '0'..'7'
        16 -> c in '0'..'9' || c in 'a'..'f' || c in 'A'..'F'
        else -> c in '0'..'9'
    }

    private fun isIdentStart(cp: Int): Boolean =
        cp == '_'.code || (cp in 'A'.code..'Z'.code) || (cp in 'a'.code..'z'.code) ||
            (cp >= 128 && Character.isUnicodeIdentifierStart(cp))

    private fun isIdentContinue(cp: Int): Boolean =
        isIdentStart(cp) || (cp in '0'.code..'9'.code) ||
            (cp >= 128 && Character.isUnicodeIdentifierPart(cp))

    companion object {
        private const val CTX_NORMAL = 0
        private const val CTX_AFTER_PACKAGE = 1
        private const val CTX_AFTER_TYPE_DECL = 2
        private const val CTX_AFTER_FUNC = 3
        private const val CTX_IN_FUNC_RECEIVER = 4
        private const val CTX_AFTER_FUNC_RECEIVER = 5
        private const val CTX_AFTER_DOT = 6
        private const val CTX_AFTER_CAP = 7
        private const val CTX_AFTER_CAP_DOT = 8
        private const val CTX_AFTER_JUMP = 9

        private val KEYWORDS = setOf(
            "any", "as", "asm", "break", "case", "continue", "default", "defer",
            "else", "enum", "extern", "fallthrough", "for", "func", "goto", "if",
            "import", "interface", "match", "mixed", "null", "package", "panic",
            "range", "return", "struct", "switch", "type", "varint", "varuint"
        )

        private val BUILTIN_TYPES = setOf(
            "int", "i8", "i16", "i32", "i64",
            "uint", "u8", "u16", "u32", "u64",
            "float", "f32", "f64", "bool", "string", "void",
            "varint", "varuint", "any", "mixed", "array", "buffer", "map"
        )

        private val BUILTIN_FUNCTIONS = setOf(
            "len", "sizeof", "zero", "make", "new", "free", "delete", "recover"
        )

        private val STDLIB_PACKAGES = setOf(
            "encoding", "exec", "http", "io", "json", "math", "mem", "net",
            "os", "path", "reflect", "signal", "sort", "strconv", "strings",
            "sync", "term", "testing", "threads", "time", "tui", "unicode", "utf8"
        )
    }
}

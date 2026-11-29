package dev.oceanlang.plugin

import com.intellij.lang.BracePair
import com.intellij.lang.PairedBraceMatcher
import com.intellij.psi.PsiFile
import com.intellij.psi.tree.IElementType

class OceanBraceMatcher : PairedBraceMatcher {
    override fun getPairs(): Array<BracePair> = PAIRS

    override fun isPairedBracesAllowedBeforeType(lbraceType: IElementType, contextType: IElementType?): Boolean = true

    override fun getCodeConstructStart(file: PsiFile, openingBraceOffset: Int): Int = openingBraceOffset

    companion object {
        private val PAIRS = arrayOf(
            BracePair(OceanTokenTypes.LBRACE, OceanTokenTypes.RBRACE, true),
            BracePair(OceanTokenTypes.LBRACK, OceanTokenTypes.RBRACK, false),
            BracePair(OceanTokenTypes.LPAREN, OceanTokenTypes.RPAREN, false),
        )
    }
}

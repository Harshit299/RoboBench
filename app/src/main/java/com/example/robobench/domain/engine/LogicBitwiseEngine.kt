package com.example.robobench.domain.engine

import kotlin.math.min

enum class LogicGateType(
    val title: String,
    val shortName: String,
    val booleanFormula: String,
    val deMorganAlt: String,
    val isUnary: Boolean,
    val description: String
) {
    AND(
        title = "AND Gate",
        shortName = "AND",
        booleanFormula = "Y = A · B",
        deMorganAlt = "Y = ¬(¬A + ¬B)",
        isUnary = false,
        description = "Outputs HIGH (1) only when both inputs A and B are HIGH."
    ),
    OR(
        title = "OR Gate",
        shortName = "OR",
        booleanFormula = "Y = A + B",
        deMorganAlt = "Y = ¬(¬A · ¬B)",
        isUnary = false,
        description = "Outputs HIGH (1) when at least one input is HIGH."
    ),
    NOT(
        title = "NOT (Inverter)",
        shortName = "NOT",
        booleanFormula = "Y = ¬A",
        deMorganAlt = "Y = A ⊕ 1",
        isUnary = true,
        description = "Inverts the input logic state: 0 becomes 1 and 1 becomes 0."
    ),
    NAND(
        title = "NAND Gate",
        shortName = "NAND",
        booleanFormula = "Y = ¬(A · B)",
        deMorganAlt = "Y = ¬A + ¬B",
        isUnary = false,
        description = "Universal gate: outputs LOW (0) only when both inputs are HIGH."
    ),
    NOR(
        title = "NOR Gate",
        shortName = "NOR",
        booleanFormula = "Y = ¬(A + B)",
        deMorganAlt = "Y = ¬A · ¬B",
        isUnary = false,
        description = "Universal gate: outputs HIGH (1) only when both inputs are LOW."
    ),
    XOR(
        title = "XOR Gate",
        shortName = "XOR",
        booleanFormula = "Y = A ⊕ B",
        deMorganAlt = "Y = (A · ¬B) + (¬A · B)",
        isUnary = false,
        description = "Exclusive OR: outputs HIGH (1) when inputs A and B differ."
    ),
    XNOR(
        title = "XNOR Gate",
        shortName = "XNOR",
        booleanFormula = "Y = ¬(A ⊕ B)",
        deMorganAlt = "Y = (A · B) + (¬A · ¬B)",
        isUnary = false,
        description = "Equivalence gate: outputs HIGH (1) when inputs A and B are equal."
    ),
    BUFFER(
        title = "Buffer Gate",
        shortName = "BUF",
        booleanFormula = "Y = A",
        deMorganAlt = "Y = ¬(¬A)",
        isUnary = true,
        description = "Passes input directly to output with restored drive strength."
    )
}

enum class BitwiseOpType(
    val label: String,
    val symbol: String,
    val isUnary: Boolean,
    val isShift: Boolean,
    val description: String
) {
    AND("Bitwise AND", "&", false, false, "Keeps 1 only where both bits are 1 (used for bit masking)."),
    OR("Bitwise OR", "|", false, false, "Sets bit to 1 if either bit is 1 (used for setting flags)."),
    XOR("Bitwise XOR", "^", false, false, "Sets bit to 1 where bits differ (used for toggling & parity)."),
    NOT("Bitwise NOT", "~", true, false, "Flips every bit (one's complement) within the active bit width."),
    NAND("Bitwise NAND", "~&", false, false, "Inverted AND on every bit position."),
    NOR("Bitwise NOR", "~|", false, false, "Inverted OR on every bit position."),
    XNOR("Bitwise XNOR", "~^", false, false, "Sets bit to 1 where bits match (bitwise equality)."),
    SHL("Shift Left", "<<", false, true, "Shifts bits left by N places, shifting 0s into LSB (× 2^N)."),
    SHR_LOGICAL("Logical Right", ">>>", false, true, "Shifts bits right by N places, filling MSB with 0s (unsigned ÷ 2^N)."),
    SHR_ARITH("Arith Right", ">>", false, true, "Shifts bits right by N places while preserving the sign bit (MSB)."),
    ROL("Rotate Left", "ROL", false, true, "Circularly rotates MSB bits around into LSB positions."),
    ROR("Rotate Right", "ROR", false, true, "Circularly rotates LSB bits around into MSB positions.")
}

data class TruthRow(
    val a: Boolean,
    val b: Boolean?,
    val output: Boolean
)

data class BitwiseResult(
    val operandAMasked: Int,
    val operandBMasked: Int,
    val shiftAmount: Int,
    val resultMasked: Int,
    val signedResult: Int,
    val bitWidth: Int,
    val binaryStr: String,
    val hexStr: String,
    val octStr: String,
    val popCount: Int,
    val carryBit: Int,
    val zeroFlag: Boolean,
    val signFlag: Boolean,
    val cExpression: String
)

data class FullAdderResult(
    val sum: Boolean,
    val carryOut: Boolean
)

data class BooleanEvalTable(
    val variables: List<Char>,
    val rows: List<Pair<List<Boolean>, Boolean>>
)

object LogicBitwiseEngine {

    fun evalGate(gate: LogicGateType, a: Boolean, b: Boolean = false): Boolean = when (gate) {
        LogicGateType.AND -> a && b
        LogicGateType.OR -> a || b
        LogicGateType.NOT -> !a
        LogicGateType.NAND -> !(a && b)
        LogicGateType.NOR -> !(a || b)
        LogicGateType.XOR -> a != b
        LogicGateType.XNOR -> a == b
        LogicGateType.BUFFER -> a
    }

    fun truthTable(gate: LogicGateType): List<TruthRow> {
        return if (gate.isUnary) {
            listOf(false, true).map { a -> TruthRow(a, null, evalGate(gate, a)) }
        } else {
            listOf(
                false to false,
                false to true,
                true to false,
                true to true
            ).map { (a, b) -> TruthRow(a, b, evalGate(gate, a, b)) }
        }
    }

    fun maskForWidth(bitWidth: Int): Int = if (bitWidth >= 16) 0xFFFF else 0xFF

    fun toSigned(unsignedVal: Int, bitWidth: Int): Int {
        val mask = maskForWidth(bitWidth)
        val v = unsignedVal and mask
        val signBit = 1 shl (bitWidth - 1)
        return if ((v and signBit) != 0) v - (1 shl bitWidth) else v
    }

    fun formatBinary(value: Int, bitWidth: Int): String {
        val raw = (value and maskForWidth(bitWidth)).toString(2).padStart(bitWidth, '0')
        return raw.chunked(4).joinToString(" ")
    }

    fun formatHex(value: Int, bitWidth: Int): String {
        val digits = if (bitWidth >= 16) 4 else 2
        return "0x" + (value and maskForWidth(bitWidth)).toString(16).uppercase().padStart(digits, '0')
    }

    fun evalBitwise(
        a: Int,
        bOrShift: Int,
        op: BitwiseOpType,
        bitWidth: Int = 8
    ): BitwiseResult {
        val width = if (bitWidth >= 16) 16 else 8
        val mask = maskForWidth(width)
        val ua = a and mask
        val ub = bOrShift and mask
        val shift = bOrShift.coerceIn(0, width - 1)
        val signBitMask = 1 shl (width - 1)

        var carry = 0
        val res = when (op) {
            BitwiseOpType.AND -> ua and ub
            BitwiseOpType.OR -> ua or ub
            BitwiseOpType.XOR -> ua xor ub
            BitwiseOpType.NOT -> ua.inv() and mask
            BitwiseOpType.NAND -> (ua and ub).inv() and mask
            BitwiseOpType.NOR -> (ua or ub).inv() and mask
            BitwiseOpType.XNOR -> (ua xor ub).inv() and mask
            BitwiseOpType.SHL -> {
                if (shift > 0) {
                    carry = (ua ushr (width - shift)) and 1
                }
                (ua shl shift) and mask
            }
            BitwiseOpType.SHR_LOGICAL -> {
                if (shift > 0) {
                    carry = (ua ushr (shift - 1)) and 1
                }
                (ua ushr shift) and mask
            }
            BitwiseOpType.SHR_ARITH -> {
                if (shift > 0) {
                    carry = (ua ushr (shift - 1)) and 1
                }
                val signedA = toSigned(ua, width)
                (signedA shr shift) and mask
            }
            BitwiseOpType.ROL -> {
                val rot = shift % width
                if (rot == 0) {
                    ua
                } else {
                    val out = ((ua shl rot) or (ua ushr (width - rot))) and mask
                    carry = out and 1
                    out
                }
            }
            BitwiseOpType.ROR -> {
                val rot = shift % width
                if (rot == 0) {
                    ua
                } else {
                    val out = ((ua ushr rot) or (ua shl (width - rot))) and mask
                    carry = if ((out and signBitMask) != 0) 1 else 0
                    out
                }
            }
        } and mask

        val hexA = formatHex(ua, width)
        val hexB = formatHex(ub, width)
        val hexRes = formatHex(res, width)
        val cExpr = when (op) {
            BitwiseOpType.NOT -> "~($hexA) & ${formatHex(mask, width)} == $hexRes"
            BitwiseOpType.NAND -> "~($hexA & $hexB) == $hexRes"
            BitwiseOpType.NOR -> "~($hexA | $hexB) == $hexRes"
            BitwiseOpType.XNOR -> "~($hexA ^ $hexB) == $hexRes"
            BitwiseOpType.SHL -> "($hexA << $shift) == $hexRes"
            BitwiseOpType.SHR_LOGICAL -> "((uint${width}_t)$hexA >> $shift) == $hexRes"
            BitwiseOpType.SHR_ARITH -> "((int${width}_t)$hexA >> $shift) == $hexRes"
            BitwiseOpType.ROL -> "rotl$width($hexA, $shift) == $hexRes"
            BitwiseOpType.ROR -> "rotr$width($hexA, $shift) == $hexRes"
            else -> "($hexA ${op.symbol} $hexB) == $hexRes"
        }

        return BitwiseResult(
            operandAMasked = ua,
            operandBMasked = ub,
            shiftAmount = shift,
            resultMasked = res,
            signedResult = toSigned(res, width),
            bitWidth = width,
            binaryStr = formatBinary(res, width),
            hexStr = hexRes,
            octStr = "0o" + res.toString(8),
            popCount = Integer.bitCount(res),
            carryBit = carry,
            zeroFlag = res == 0,
            signFlag = (res and signBitMask) != 0,
            cExpression = cExpr
        )
    }

    fun evalFullAdder(a: Boolean, b: Boolean, cin: Boolean): FullAdderResult {
        val axB = a != b
        val sum = axB != cin
        val cout = (a && b) || (cin && axB)
        return FullAdderResult(sum = sum, carryOut = cout)
    }

    fun evalMux2To1(d0: Boolean, d1: Boolean, select: Boolean): Boolean = if (select) d1 else d0

    fun evalDecoder2To4(a1: Boolean, a0: Boolean, enable: Boolean): List<Boolean> {
        if (!enable) return listOf(false, false, false, false)
        val idx = (if (a1) 2 else 0) + (if (a0) 1 else 0)
        return List(4) { it == idx }
    }

    /**
     * Parses and evaluates a Boolean expression supporting:
     * Operators: ! / ~ / NOT (prefix), ' (postfix NOT), & / * / AND, ^ / XOR, | / + / OR, parentheses ()
     * Variables: A..D (case-insensitive), constants 0 / 1.
     */
    fun evalBooleanExpression(expression: String, vars: Map<Char, Boolean>): Boolean? {
        val tokens = tokenizeBoolean(expression) ?: return null
        if (tokens.isEmpty()) return null
        val parser = BooleanParser(tokens, vars)
        val result = parser.parseOr() ?: return null
        if (!parser.isAtEnd()) return null
        return result
    }

    fun generateExpressionTruthTable(expression: String): BooleanEvalTable? {
        val tokens = tokenizeBoolean(expression) ?: return null
        if (tokens.isEmpty()) return null
        val discoveredVars = tokens.filterIsInstance<BoolToken.Var>()
            .map { it.name }
            .distinct()
            .sorted()
        val vars = if (discoveredVars.isEmpty()) listOf('A') else discoveredVars.take(4)
        // Quick syntax check
        val testMap = vars.associateWith { false }
        if (evalBooleanExpression(expression, testMap) == null) return null

        val rowCount = 1 shl min(vars.size, 4)
        val rows = (0 until rowCount).map { mask ->
            val values = vars.indices.map { idx ->
                val shift = vars.size - 1 - idx
                ((mask ushr shift) and 1) == 1
            }
            val map = vars.zip(values).toMap()
            val out = evalBooleanExpression(expression, map) ?: false
            values to out
        }
        return BooleanEvalTable(vars, rows)
    }

    private sealed interface BoolToken {
        data class Var(val name: Char) : BoolToken
        data class Const(val value: Boolean) : BoolToken
        data object Not : BoolToken
        data object PostNot : BoolToken
        data object And : BoolToken
        data object Or : BoolToken
        data object Xor : BoolToken
        data object LParen : BoolToken
        data object RParen : BoolToken
    }

    private fun tokenizeBoolean(expr: String): List<BoolToken>? {
        val out = mutableListOf<BoolToken>()
        val s = expr.uppercase()
        var i = 0
        while (i < s.length) {
            val c = s[i]
            when {
                c.isWhitespace() -> i++
                c == '(' -> { out.add(BoolToken.LParen); i++ }
                c == ')' -> { out.add(BoolToken.RParen); i++ }
                c == '!' || c == '~' || c == '¬' -> { out.add(BoolToken.Not); i++ }
                c == '\'' -> { out.add(BoolToken.PostNot); i++ }
                c == '&' || c == '*' || c == '·' -> { out.add(BoolToken.And); i++ }
                c == '|' || c == '+' -> { out.add(BoolToken.Or); i++ }
                c == '^' || c == '⊕' -> { out.add(BoolToken.Xor); i++ }
                c == '0' -> { out.add(BoolToken.Const(false)); i++ }
                c == '1' -> { out.add(BoolToken.Const(true)); i++ }
                c.isLetter() -> {
                    val start = i
                    while (i < s.length && s[i].isLetter()) i++
                    val word = s.substring(start, i)
                    when (word) {
                        "AND" -> out.add(BoolToken.And)
                        "OR" -> out.add(BoolToken.Or)
                        "XOR" -> out.add(BoolToken.Xor)
                        "NOT" -> out.add(BoolToken.Not)
                        else -> {
                            if (word.length == 1 && word[0] in 'A'..'D') {
                                out.add(BoolToken.Var(word[0]))
                            } else {
                                return null
                            }
                        }
                    }
                }
                else -> return null
            }
        }
        return out
    }

    private class BooleanParser(
        private val tokens: List<BoolToken>,
        private val vars: Map<Char, Boolean>
    ) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= tokens.size
        private fun peek(): BoolToken? = tokens.getOrNull(pos)

        fun parseOr(): Boolean? {
            var left = parseXor() ?: return null
            while (peek() == BoolToken.Or) {
                pos++
                val right = parseXor() ?: return null
                left = left || right
            }
            return left
        }

        private fun parseXor(): Boolean? {
            var left = parseAnd() ?: return null
            while (peek() == BoolToken.Xor) {
                pos++
                val right = parseAnd() ?: return null
                left = left != right
            }
            return left
        }

        private fun parseAnd(): Boolean? {
            var left = parseUnary() ?: return null
            while (peek() == BoolToken.And) {
                pos++
                val right = parseUnary() ?: return null
                left = left && right
            }
            return left
        }

        private fun parseUnary(): Boolean? {
            if (peek() == BoolToken.Not) {
                pos++
                val inner = parseUnary() ?: return null
                return !inner
            }
            var primary = parsePrimary() ?: return null
            while (peek() == BoolToken.PostNot) {
                pos++
                primary = !primary
            }
            return primary
        }

        private fun parsePrimary(): Boolean? {
            return when (val tok = peek()) {
                is BoolToken.Var -> {
                    pos++
                    vars[tok.name] ?: false
                }
                is BoolToken.Const -> {
                    pos++
                    tok.value
                }
                BoolToken.LParen -> {
                    pos++
                    val inner = parseOr() ?: return null
                    if (peek() != BoolToken.RParen) return null
                    pos++
                    inner
                }
                else -> null
            }
        }
    }
}

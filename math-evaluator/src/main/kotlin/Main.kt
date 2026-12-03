sealed interface Token {
    data class Num(val value: Double) : Token
    data object Plus : Token
    data object Minus : Token
    data object Multiply : Token
    data object Divide : Token
    data object LeftParen : Token
    data object RightParen : Token
}

sealed interface Expr {
    data class Num(val value: Double) : Expr
    data class Binary(val op: Token, val left: Expr, val right: Expr) : Expr
}

// Recursive descent parser. Grammar (one function per precedence level):
//   expression = term   (('+' | '-') term)*
//   term       = factor (('*' | '/') factor)*
//   factor     = NUMBER | '(' expression ')'
class Parser(private val tokens: List<Token>) {
    private var pos = 0

    private fun peek(): Token? = tokens.getOrNull(pos)

    private fun next(): Token =
        tokens.getOrNull(pos++) ?: throw IllegalArgumentException("Unexpected end of expression")

    private fun expression(): Expr {
        var left = term()
        // A loop (not recursion) makes 10 - 4 - 3 lean left: (10 - 4) - 3
        while (peek() == Token.Plus || peek() == Token.Minus) {
            val op = next()
            left = Expr.Binary(op, left, term())
        }
        return left
    }

    private fun term(): Expr {
        var left = factor()
        while (peek() == Token.Multiply || peek() == Token.Divide) {
            val op = next()
            left = Expr.Binary(op, left, factor())
        }
        return left
    }

    private fun factor(): Expr = when (val token = next()) {
        is Token.Num -> Expr.Num(token.value)
        Token.LeftParen -> {
            val inner = expression()
            if (peek() != Token.RightParen) throw IllegalArgumentException("Expected ')'")
            next()
            inner
        }
        else -> throw IllegalArgumentException("Unexpected token $token")
    }

    fun parse(): Expr {
        val result = expression()
        peek()?.let { throw IllegalArgumentException("Unexpected token $it") }
        return result
    }
}

// Splits text into tokens: "12+3" -> [Num(12.0), Plus, Num(3.0)]
// Throws IllegalArgumentException for characters or numbers it cannot read.
fun tokenize(input: String): List<Token> {
    val tokens = mutableListOf<Token>()
    var i = 0
    while (i < input.length) {
        val ch = input[i]
        when (ch) {
            in '0'..'9', '.' -> {
                // Inner loop: consume the whole number at once
                var j = i
                while (j < input.length && (input[j] in '0'..'9' || input[j] == '.')) {
                    j++
                }
                val text = input.substring(i, j)
                val value = text.toDoubleOrNull()
                    ?: throw IllegalArgumentException("Invalid number '$text' at position $i")
                tokens.add(Token.Num(value))
                i = j
            }
            ' ', '\t' -> i++
            '+' -> { tokens.add(Token.Plus); i++ }
            '-' -> { tokens.add(Token.Minus); i++ }
            '*' -> { tokens.add(Token.Multiply); i++ }
            '/' -> { tokens.add(Token.Divide); i++ }
            '(' -> { tokens.add(Token.LeftParen); i++ }
            ')' -> { tokens.add(Token.RightParen); i++ }
            else -> throw IllegalArgumentException("Unexpected character '$ch' at position $i")
        }
    }
    return tokens
}

fun main() {
    println("Enter an expression:")
    val input = readLine() ?: return
    try {
        println(Parser(tokenize(input)).parse())
    } catch (e: IllegalArgumentException) {
        println("Error: ${e.message}")
    }
}

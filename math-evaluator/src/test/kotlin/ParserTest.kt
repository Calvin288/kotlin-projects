import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ParserTest {
    private fun parse(input: String) = Parser(tokenize(input)).parse()

    private fun num(value: Double) = Expr.Num(value)

    @Test
    fun `parses a single number`() {
        assertEquals(num(42.0), parse("42"))
    }

    @Test
    fun `parses addition`() {
        assertEquals(Expr.Binary(Token.Plus, num(2.0), num(3.0)), parse("2 + 3"))
    }

    @Test
    fun `multiplication binds tighter than addition`() {
        assertEquals(
            Expr.Binary(Token.Plus, num(2.0), Expr.Binary(Token.Multiply, num(3.0), num(4.0))),
            parse("2 + 3 * 4"),
        )
    }

    @Test
    fun `parentheses override precedence`() {
        assertEquals(
            Expr.Binary(Token.Multiply, Expr.Binary(Token.Plus, num(2.0), num(3.0)), num(4.0)),
            parse("(2 + 3) * 4"),
        )
    }

    @Test
    fun `subtraction is left associative`() {
        assertEquals(
            Expr.Binary(Token.Minus, Expr.Binary(Token.Minus, num(10.0), num(4.0)), num(3.0)),
            parse("10 - 4 - 3"),
        )
    }

    @Test
    fun `division is left associative`() {
        assertEquals(
            Expr.Binary(Token.Divide, Expr.Binary(Token.Divide, num(8.0), num(4.0)), num(2.0)),
            parse("8 / 4 / 2"),
        )
    }

    @Test
    fun `nested parentheses`() {
        assertEquals(num(1.0), parse("((1))"))
    }

    @Test
    fun `missing closing parenthesis is rejected`() {
        assertFailsWith<IllegalArgumentException> { parse("(2 + 3") }
    }

    @Test
    fun `trailing operator is rejected`() {
        assertFailsWith<IllegalArgumentException> { parse("2 +") }
    }

    @Test
    fun `two numbers in a row are rejected`() {
        assertFailsWith<IllegalArgumentException> { parse("2 3") }
    }

    @Test
    fun `empty input is rejected`() {
        assertFailsWith<IllegalArgumentException> { parse("") }
    }

    @Test
    fun `unmatched closing parenthesis is rejected`() {
        assertFailsWith<IllegalArgumentException> { parse("2 + 3)") }
    }
}

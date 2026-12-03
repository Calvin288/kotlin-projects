import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class TokenizerTest {
    @Test
    fun `tokenizes a single number`() {
        assertEquals(listOf(Token.Num(42.0)), tokenize("42"))
    }

    @Test
    fun `tokenizes a decimal number`() {
        assertEquals(listOf(Token.Num(3.14)), tokenize("3.14"))
    }

    @Test
    fun `tokenizes an expression with spaces`() {
        assertEquals(
            listOf(Token.Num(2.0), Token.Plus, Token.Num(3.0)),
            tokenize("2 + 3"),
        )
    }

    @Test
    fun `tokenizes parentheses and operators without spaces`() {
        assertEquals(
            listOf(
                Token.LeftParen, Token.Num(1.0), Token.Plus, Token.Num(2.0), Token.RightParen,
                Token.Multiply, Token.Num(3.0),
            ),
            tokenize("(1+2)*3"),
        )
    }

    @Test
    fun `tokenizes all four operators`() {
        assertEquals(
            listOf(Token.Plus, Token.Minus, Token.Multiply, Token.Divide),
            tokenize("+-*/"),
        )
    }

    @Test
    fun `empty and blank input give no tokens`() {
        assertTrue(tokenize("").isEmpty())
        assertTrue(tokenize("   ").isEmpty())
    }

    @Test
    fun `an unexpected character is rejected with its position`() {
        val error = assertFailsWith<IllegalArgumentException> { tokenize("2 \$ 3") }
        assertTrue(error.message!!.contains("position 2"))
    }

    @Test
    fun `a malformed number is rejected`() {
        assertFailsWith<IllegalArgumentException> { tokenize("1.2.3") }
    }
}

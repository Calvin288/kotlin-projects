import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MainTest {

  // --- Category.fromInput ---

  @Test
  fun `fromInput is case insensitive`() {
    assertEquals(Category.FOOD, Category.fromInput("food"))
    assertEquals(Category.UTILITIES, Category.fromInput("  Utilities "))
  }

  @Test
  fun `fromInput falls back to OTHER for unknown or null`() {
    assertEquals(Category.OTHER, Category.fromInput("pizza"))
    assertEquals(Category.OTHER, Category.fromInput(null))
  }

  // --- Command.parseCommand ---

  @Test
  fun `parseCommand maps menu numbers to commands`() {
    assertEquals(Command.Add, Command.parseCommand("1"))
    assertEquals(Command.TotalsByCategory, Command.parseCommand("7"))
    assertEquals(Command.Quit, Command.parseCommand(" 4 "))
  }

  @Test
  fun `parseCommand returns Invalid for unknown input`() {
    assertEquals(Command.Invalid, Command.parseCommand("x"))
    assertEquals(Command.Invalid, Command.parseCommand(null))
  }

  // --- total ---

  @Test
  fun `total of an empty list is zero`() {
    assertEquals(0.0, emptyList<Expense>().total())
  }

  @Test
  fun `repository total adds all amounts`() {
    val repository = ExpenseRepository()
    repository.add(Expense("Lunch", 10.0, Category.FOOD))
    repository.add(Expense("Coffee", 5.0, Category.FOOD))
    repository.add(Expense("Movie", 15.0, Category.ENTERTAINMENT))
    assertEquals(30.0, repository.total())
  }

  // --- totalsByCategory ---

  @Test
  fun `totalsByCategory groups and sums`() {
    val repository = ExpenseRepository()
    repository.add(Expense("Coffee", 3.5, Category.FOOD))
    repository.add(Expense("Lunch", 12.0, Category.FOOD))
    repository.add(Expense("Rent", 900.0, Category.UTILITIES))

    assertEquals(
      mapOf(Category.FOOD to 15.5, Category.UTILITIES to 900.0),
      repository.totalsByCategory(),
    )
  }

  @Test
  fun `totalsByCategory is empty for an empty repository`() {
    assertEquals(emptyMap(), ExpenseRepository().totalsByCategory())
  }

  // --- Expense.toLine / fromLine ---

  @Test
  fun `a line survives a round trip`() {
    val expense = Expense("Coffee", 3.5, Category.FOOD)
    assertEquals(expense, Expense.fromLine(expense.toLine()))
  }

  @Test
  fun `a comma in the name is preserved`() {
    val expense = Expense("Dinner, with friends", 20.0, Category.FOOD)
    assertEquals(expense, Expense.fromLine(expense.toLine()))
  }

  @Test
  fun `malformed lines are rejected`() {
    assertNull(Expense.fromLine(""))
    assertNull(Expense.fromLine("hello"))
    assertNull(Expense.fromLine("bad,abc,FOOD"))
    assertNull(Expense.fromLine(",5.0,FOOD"))
  }
}

import java.io.File

private const val FILE_NAME = "expenses.txt"

enum class Category {
  FOOD, TRANSPORTATION, ENTERTAINMENT, UTILITIES, OTHER;

  // companion object: lets you call Category.fromInput(...) without an instance
  companion object {
    // Safe lookup: never throws, unknown or null input becomes OTHER
    fun fromInput(text: String?): Category =
      entries.firstOrNull { it.name.equals(text?.trim(), ignoreCase = true) } ?: OTHER
  }
}

data class Expense(val name: String, val amount: Double, val category: Category = Category.OTHER) {

  // The file format lives next to the class that owns it: <name>,<amount>,<category>
  fun toLine(): String = "$name,$amount,$category"

  companion object {
    // Parses from the RIGHT: only the name can contain commas,
    // so the last two commas separate amount and category.
    fun fromLine(line: String): Expense? {
      val lastComma = line.lastIndexOf(',')
      val secondLastComma = line.lastIndexOf(',', startIndex = lastComma - 1)
      if (lastComma < 0 || secondLastComma < 0) return null

      val name = line.substring(0, secondLastComma)
      if (name.isBlank()) return null
      val amount = line.substring(secondLastComma + 1, lastComma).toDoubleOrNull() ?: return null
      val category = Category.fromInput(line.substring(lastComma + 1))

      return Expense(name, amount, category)
    }
  }
}

// Extension function: adds total() to every List<Expense>
fun List<Expense>.total(): Double = sumOf { it.amount }

fun printMenu() {
  println("1. Add  2. List  3. Total  4. Quit  5. Save  6. Load  7. Summary")
}

fun printExpense(expense: Expense) {
  println("%-15s %8.2f  %s".format(expense.name, expense.amount, expense.category))
}

fun printExpenses(expenses: List<Expense>) {
  if (expenses.isEmpty()) {
    println("No expenses yet.")
    return
  }
  expenses.forEach(::printExpense) // ::printExpense is a function reference
}

fun printSummary(totals: Map<Category, Double>) {
  if (totals.isEmpty()) {
    println("No expenses yet.")
    return
  }
  println("Totals by category:")
  totals.forEach { (category, total) ->
    println("%-15s %8.2f".format(category, total))
  }
}

// Returns null when the input is invalid, so the caller decides what to do
fun readExpense(): Expense? {
  println("Enter expense name:")
  val name = readLine()
  if (name.isNullOrBlank()) {
    println("Name cannot be blank.")
    return null // after this check, Kotlin smart-casts name to String
  }

  println("Enter expense amount:")
  val amount = readLine()?.toDoubleOrNull()
  if (amount == null || amount <= 0) {
    println("Invalid amount. Please enter a positive number.")
    return null
  }

  println("Enter category (${Category.entries.joinToString()}):")
  val category = Category.fromInput(readLine())

  return Expense(name, amount, category)
}

class ExpenseRepository {
  private val items = mutableListOf<Expense>()

  // Read-only view: outside code can read the list but cannot modify it
  val all: List<Expense> get() = items

  fun add(expense: Expense) {
    items.add(expense)
  }

  fun total(): Double = items.total()

  fun totalsByCategory(): Map<Category, Double> =
    items.groupBy { it.category }.mapValues { (_, expenses) -> expenses.total() }

  fun save() {
    File(FILE_NAME).writeText(items.joinToString("\n") { it.toLine() })
  }

  // Replaces the current items with whatever is in the file.
  // Malformed lines are skipped. Returns false when there is no file.
  fun load(): Boolean {
    val file = File(FILE_NAME)
    if (!file.exists()) return false

    val loaded = file.readLines().mapNotNull { Expense.fromLine(it) }
    items.clear()
    items.addAll(loaded)
    return true
  }
}

sealed interface Command {
  data object Add : Command
  data object Show : Command
  data object Total : Command
  data object TotalsByCategory : Command
  data object Save : Command
  data object Load : Command
  data object Quit : Command
  data object Invalid : Command

  companion object {
    fun parseCommand(input: String?): Command = when (input?.trim()) {
      "1" -> Add
      "2" -> Show
      "3" -> Total
      "4" -> Quit
      "5" -> Save
      "6" -> Load
      "7" -> TotalsByCategory
      else -> Invalid
    }
  }
}

fun main() {
  val repository = ExpenseRepository()

  while (true) {
    printMenu()
    when (Command.parseCommand(readLine())) {
      Command.Add -> readExpense()?.let { // let runs only when the value is not null
        repository.add(it)
        println("Added!")
      }
      Command.Show -> printExpenses(repository.all)
      Command.Total -> println("Total: %.2f".format(repository.total()))
      Command.TotalsByCategory -> printSummary(repository.totalsByCategory())
      Command.Save -> {
        repository.save()
        println("Expenses saved to file.")
      }
      Command.Load -> {
        if (repository.load()) println("Expenses loaded from file.")
        else println("No saved file found.")
      }
      Command.Quit -> {
        println("Goodbye")
        break
      }
      Command.Invalid -> println("Invalid option. Please try again.")
    }
  }
}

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

data class Expense(val name: String, val amount: Double, val category: Category = Category.OTHER)

// Extension function: adds total() to every List<Expense>
fun List<Expense>.total(): Double = sumOf { it.amount }

fun printMenu() {
  println("1. Add  2. List  3. Total  4. Quit  5. Save  6. Load")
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

fun saveExpenses(expenses: List<Expense>) {
  val file = File(FILE_NAME)
  expenses.joinToString("\n") { "${it.name},${it.amount},${it.category}" }.let { file.writeText(it) }
}

fun loadExpenses(): List<Expense> {
  val file = File(FILE_NAME)
  if (!file.exists()) return emptyList()

  return file.readLines().mapNotNull { line ->
    val parts = line.split(",")
    if (parts.size != 3) return@mapNotNull null

    val name = parts[0]
    val amount = parts[1].toDoubleOrNull() ?: return@mapNotNull null
    val category = Category.fromInput(parts[2])

    Expense(name, amount, category)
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

fun main() {
  val expenses = mutableListOf<Expense>()

  while (true) {
    printMenu()
    when (readLine()) {
      "1" -> readExpense()?.let { // let runs only when the value is not null
        expenses.add(it)
        println("Added!")
      }
      "2" -> printExpenses(expenses)
      "3" -> println("Total: %.2f".format(expenses.total()))
      "4" -> {
        println("Goodbye")
        break
      }
      "5" -> {
        saveExpenses(expenses)
        println("Expenses saved to file.")
      }
      "6" -> {
        val loadedExpenses = loadExpenses()
        expenses.clear()
        expenses.addAll(loadedExpenses)
        println("Expenses loaded from file.")
      }
      else -> println("Invalid option. Please try again.")
    }
  }
}

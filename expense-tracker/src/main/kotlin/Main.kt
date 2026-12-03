import java.io.File

data class Expense(val amount: Double, val category: Category, val description: String? = null)

enum class Category {
  FOOD, TRANSPORTATION, ENTERTAINMENT, OTHER
}

fun printMenu() {
  println("1. Add, 2. List, 3. Total, 4. Quit, 5. Save, 6. Load")
}

fun save(expenses: List<Expense>) {
  val text = expenses.joinToString("\n") { "${it.amount},${it.category},${it.description ?: ""}" }
  File("expenses.txt").writeText(text)
}

fun load(): List<Expense> {
  val file = File("expenses.txt")
  return file.readLines().mapNotNull { line ->
    val parts = line.split(",")
    if (parts.size >= 2) {
      val amount = parts[0].toDoubleOrNull() ?: return@mapNotNull null
      val category = runCatching { Category.valueOf(parts[1].uppercase()) }.getOrDefault(Category.OTHER)
      val description = if (parts.size > 2 && parts[2].isNotEmpty()) parts[2] else null
      Expense(amount, category, description)
    } else {
      null
    }
  }
}

fun readExpense(): Expense {
  println("Enter amount:")
  val amount = readLine()?.toDoubleOrNull() ?: 0.0
  println("Enter category:")
  val category: Category = runCatching { Category.valueOf(readLine().orEmpty().uppercase()) }.getOrDefault(Category.OTHER)
  return Expense(amount, category)
}

fun List<Expense>.total(): Double {
  return this.sumOf { it.amount }
}

fun main() {
  println("Welcome to Expense Tracker!")
  val year = 2026
  println("Tracking expenses for $year")

  val menu = mutableListOf<Expense>()
  var userInput: String?
  do {
    printMenu()
    userInput = readLine()

    when (userInput) {
      "1" -> {
        menu.add(readExpense())
        println("Added!")
      }
      "2" -> {
        menu.forEach {
          println(it)
        }
      }
      "3" -> {
        println(menu.total())
      }
      "4" -> {
        println("Goodbye.")
      }
      "5" -> {
        save(menu)
        println("Saved!")
      }
      "6" -> {
        val loadedExpenses = load()
        menu.clear()
        menu.addAll(loadedExpenses)
        println("Loaded!")
      }
      else -> {
        println("Unknown option")
      }
    }
  } while (userInput != null && userInput != "4")

  
}
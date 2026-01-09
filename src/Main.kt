interface Borrowable {
    fun borrow(book: Book)
    fun returnBorrowedBook(bookId: Int)
}

interface Manageable {
    fun addNewBook(book: Book)
    fun removeBook(bookId: Int)
}

interface Assistable {
    fun updateBookAvailability(book: Book, amount: Int)
}

data class Book(
    val id: Int,
    val name: String,
    val author: String,
    var availableCopies: Int,
    val category: String
)

abstract class Member(
    protected val name: String,
    protected val id: Int
) {
    abstract fun introduce()
}

abstract class BorrowingMember(
    name: String,
    id: Int
) : Member(name, id), Borrowable {

    protected val borrowedBooks = mutableListOf<Book>()

    override fun borrow(book: Book) {
        if (borrowedBooks.any { it.id == book.id }) return
        if (book.availableCopies <= 0) return
        book.availableCopies--
        borrowedBooks.add(book)
    }

    override fun returnBorrowedBook(bookId: Int) {
        val book = borrowedBooks.find { it.id == bookId } ?: return
        borrowedBooks.remove(book)
        book.availableCopies++
    }

    override fun introduce() {
        println("my name is $name my id is $id borrowed books ${borrowedBooks.size}")
    }
}

class Student(name: String, id: Int) : BorrowingMember(name, id)
class Doctor(name: String, id: Int) : BorrowingMember(name, id)

abstract class Staff(
    protected val name: String,
    protected val id: Int
) {
    abstract fun introduce()
}

class Librarian(name: String, id: Int) : Staff(name, id), Manageable {

    private val books = mutableListOf<Book>()

    override fun addNewBook(book: Book) {
        if (books.any { it.id == book.id }) return
        books.add(book)
    }

    override fun removeBook(bookId: Int) {
        books.removeIf { it.id == bookId }
    }

    fun listBooks() {
        books.forEach {
            println("${it.name} ${it.availableCopies}")
        }
    }

    override fun introduce() {
        println("librarian $name books ${books.size}")
    }
}

class Assistant(name: String, id: Int) : Staff(name, id), Assistable {
    override fun updateBookAvailability(book: Book, amount: Int) {
        book.availableCopies += amount
    }

    override fun introduce() {
        println("assistant $name $id")
    }
}

fun main() {
    val book1 = Book(1, "Clean Code", "Robert Martin", 2, "Programming")
    val book2 = Book(2, "Kotlin in Action", "JetBrains", 1, "Programming")

    val librarian = Librarian("Ahmed", 101)
    librarian.addNewBook(book1)
    librarian.addNewBook(book2)

    val student = Student("Omar", 201)
    val doctor = Doctor("Samir", 301)

    student.borrow(book1)
    doctor.borrow(book1)
    student.returnBorrowedBook(1)
    doctor.borrow(book1)

    librarian.listBooks()
}

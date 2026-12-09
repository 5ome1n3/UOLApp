import org.jetbrains.exposed.v1.core.* // provides building blocks for SQL in functions
import org.jetbrains.exposed.v1.jdbc.* // Provides the connections between the actual connection and the sql features
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

val db = Database.connect("jdbc:sqlite:database.db", "org.sqlite.JDBC")

/**
 * I chose to use objects over classes because it doesnt require me to instantiante containers everytime i need to use it as they are acessible from everywhere
 */

/**
- How i define the users properties to map to what already is stored in the created database

 */
object UsersTable : Table("Users") {
    val forename = text("Forename")
    val surname = text("Surname")
    val password = text("password")
    val studentId = integer("Student_ID")
    val timetableId = integer("Timetable_ID")

    override val primaryKey = PrimaryKey(studentId)
} //

/**
- How i define the timetable to the timetable info stored in the database
 */
object TimetableTable : Table("Timetable") {
    val timetableId = integer("Timetable_ID")
    val day = text("Day")
    val hour9 = integer("Hour_9")
    val hour10 = integer("Hour_10")
    val hour11 = integer("Hour_11")
    val hour12 = integer("Hour_12")
    val hour13 = integer("Hour_13")
    val hour14 = integer("Hour_14")
    val hour15 = integer("Hour_15")
    val hour16 = integer("Hour_16")
    val hour17 = integer("Hour_17")

    val hourColumns = mapOf(
        "Hour_9" to hour9,
        "Hour_10" to hour10,
        "Hour_11" to hour11,
        "Hour_12" to hour12,
        "Hour_13" to hour13,
        "Hour_14" to hour14,
        "Hour_15" to hour15,
        "Hour_16" to hour16,
        "Hour_17" to hour17
    )
}

/**
When everyone is free
1=Busy 0=Free
 */
fun findTimesWhenEveryoneIsFree(): Map<String, List<String>> {
    val freeTimes = mutableMapOf<String, List<String>>()

    transaction(db) {
        val rows = UsersTable
            .join(TimetableTable, JoinType.INNER, UsersTable.timetableId, TimetableTable.timetableId)
            .selectAll()
            .toList()

        val days = mutableListOf<String>()
        for (row in rows) {
            val day = row[TimetableTable.day]
            if (!days.contains(day)) {
                days.add(day)
            }
        }

        for (day in days) {
            val freeHours = mutableListOf<String>()

            for (entry in TimetableTable.hourColumns) {
                val hourName = entry.key
                val col = entry.value
                var everyoneFree = true

                for (row in rows) {
                    if (row[TimetableTable.day] == day && row[col] != 0) {
                        everyoneFree = false
                    }
                }

                if (everyoneFree) {
                    freeHours.add(hourName)
                }
            }

            if (freeHours.isNotEmpty()) {
                freeTimes[day] = freeHours
            }
        }
    }

    return freeTimes
}

/**
Find all times when a person is free
 */
fun findFreeTimesForPerson(forename: String, surname: String): Map<String, List<String>> {
    val freeTimes = mutableMapOf<String, List<String>>()

    transaction(db) {
        UsersTable
            .join(TimetableTable, JoinType.INNER, UsersTable.timetableId, TimetableTable.timetableId)
            .selectAll()
            .where {
                (UsersTable.forename eq forename) and (UsersTable.surname eq surname)
            }
            .forEach { row ->
                val day = row[TimetableTable.day]
                val freeHours = mutableListOf<String>()

                for (entry in TimetableTable.hourColumns) {
                    if (row[entry.value] == 0) {
                        freeHours.add(entry.key)
                    }
                }

                if (freeHours.isNotEmpty()) {
                    freeTimes[day] = freeHours
                }
            }
    }

    return freeTimes
}

fun findFreePeopleAt(day: String, hourName: String): List<String> {
    val names = mutableListOf<String>()
    val hourCol = TimetableTable.hourColumns[hourName]!!

    transaction(db) {
        UsersTable
            .join(TimetableTable, JoinType.INNER, UsersTable.timetableId, TimetableTable.timetableId)
            .select(UsersTable.forename, UsersTable.surname)
            .where {
                (TimetableTable.day eq day) and (hourCol eq 0)
            }
            .forEach {
                val forename = it[UsersTable.forename]
                val surname = it[UsersTable.surname]
                names.add("$forename,$surname")
            }
    }

    return names
}

fun main() {
    println("find the times when everyone is free")
    val everyoneFree = findTimesWhenEveryoneIsFree()
    if (everyoneFree.isEmpty()) {
        println("no one shares the same time")
    } else {
        println(everyoneFree)
    }

    println("free times for Owen Davies")
    val owenFree = findFreeTimesForPerson("Owen", "Davies")
    println(owenFree)

    println("people free on Monday at Hour_10")
    val mondayFree = findFreePeopleAt("Monday", "Hour_10")
    println(mondayFree)


}
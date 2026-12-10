package com.example
import org.jetbrains.exposed.v1.core.* // provides building blocks for SQL in functions
import org.jetbrains.exposed.v1.jdbc.* // Provides the connections between the actual connection and the sql features
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import java.io.File
import java.security.MessageDigest

val dbFile = File("database.db") // Adjust to match your subfolder



var db = Database.connect("jdbc:sqlite:${dbFile.canonicalPath}", "org.sqlite.JDBC")
/**
 * I chose to use objects over classes because it doesnt require me to instantiante containers everytime i need to use it as they are acessible from everywhere
 */

/**
- How i define the users properties to map to what already is stored in the created database

 */
object UsersTable : Table("Users") {
    val forename = text("Forename")
    val surname = text("Surname")
    val passwordHash = text("password")
    val email = text("email")
    val studentId = integer("Student_ID").autoIncrement()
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

fun hashFunc(input: String): String {
    val bytes = MessageDigest
        .getInstance("SHA-256")
        .digest(input.toByteArray(Charsets.UTF_8))

    return bytes.joinToString("") { "%02x".format(it) }
}


fun emailExists(email: String): Boolean {
    var isInTable: Boolean = false
    transaction(db) {
        UsersTable
            .select(UsersTable.email)
            .where {
                UsersTable.email eq email
            }
            .forEach {
                isInTable = true
            }
    }
    return isInTable
}
// adds a randomised timetables for 7 days for a specified user
fun addRandomisedTimetable(email: String): MutableList<MutableList<String>> {
    val table: MutableList<MutableList<String>> = mutableListOf()
    val timetableId = getUserByEmail(email)[5]

    (1..7).forEach {
        transaction(db) {
            TimetableTable
                .insert { row->
                    row[TimetableTable.timetableId] = timetableId.toInt()
                    row[TimetableTable.day] = it.toString()
                    row[TimetableTable.hour9] = (0..1).random()
                    row[TimetableTable.hour10] = (0..1).random()
                    row[TimetableTable.hour11] = (0..1).random()
                    row[TimetableTable.hour12] = (0..1).random()
                    row[TimetableTable.hour13] = (0..1).random()
                    row[TimetableTable.hour14] = (0..1).random()
                    row[TimetableTable.hour15] = (0..1).random()
                    row[TimetableTable.hour16] = (0..1).random()
                    row[TimetableTable.hour17] = (0..1).random()
                }
        }
    }
    return table


}

fun addUser(forename: String, surname: String, password: String, email: String): Boolean {
    if (emailExists(email)) {
        return false
    }
    transaction(db) {
        UsersTable
            .insert { row ->
                row[UsersTable.forename] = forename
                row[UsersTable.surname] = surname
                row[UsersTable.passwordHash] = hashFunc(password)
                row[UsersTable.email] = email
                row[UsersTable.timetableId] = (1..100000).random()
            }
    }
    addRandomisedTimetable(email)
    return true;
}

fun removeUser(email: String) {
    val timetableId = getUserByEmail(email)[5]
    transaction(db) {
        TimetableTable
            .deleteWhere {
                TimetableTable.timetableId eq timetableId.toInt()
            }
    }
    transaction(db) {
        UsersTable
            .deleteWhere {
                UsersTable.email eq email
        }
    }
}

fun getUserByEmail(email: String): MutableList<String> {
    val userRow: MutableList<String> = mutableListOf()
    transaction(db) {
        UsersTable
            .selectAll()
            .where {
                UsersTable.email eq email
            }
            .forEach { row ->
                userRow.add(row[UsersTable.forename])
                userRow.add(row[UsersTable.surname])
                userRow.add(row[UsersTable.passwordHash])
                userRow.add(row[UsersTable.email])
                userRow.add(row[UsersTable.studentId].toString())
                userRow.add(row[UsersTable.timetableId].toString())
            }
    }
    return userRow
}

// returns array of timetables for each recorded day for a specified user
fun getTimeTableById(id: String): MutableList<MutableList<String>> {
    val table: MutableList<MutableList<String>> = mutableListOf()
    transaction(db) {
        TimetableTable
            .selectAll()
            .where {
                TimetableTable.timetableId eq id.toInt()
            }
            .forEach { dayTable ->
                val dayTableArr: MutableList<String> = mutableListOf()
                dayTableArr.add(dayTable[TimetableTable.day])
                dayTableArr.add(dayTable[TimetableTable.hour9].toString())
                dayTableArr.add(dayTable[TimetableTable.hour10].toString())
                dayTableArr.add(dayTable[TimetableTable.hour11].toString())
                dayTableArr.add(dayTable[TimetableTable.hour12].toString())
                dayTableArr.add(dayTable[TimetableTable.hour13].toString())
                dayTableArr.add(dayTable[TimetableTable.hour14].toString())
                dayTableArr.add(dayTable[TimetableTable.hour15].toString())
                dayTableArr.add(dayTable[TimetableTable.hour16].toString())
                dayTableArr.add(dayTable[TimetableTable.hour17].toString())
                table.add(dayTableArr)
            }
    }
    return table
}

fun checkCredentials(email: String, password: String): Boolean {
    var valid: Boolean = false
    transaction(db) {
        UsersTable
            .selectAll()
            .where {
                (UsersTable.email eq email) and (UsersTable.passwordHash eq hashFunc(password))
            }
            .forEach {
                valid = true
            }
    }
    return valid
}

fun main() {

}
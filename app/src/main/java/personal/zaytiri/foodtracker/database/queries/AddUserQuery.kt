package personal.zaytiri.foodtracker.database.queries

import android.content.ContentValues
import personal.zaytiri.foodtracker.database.tables.UsersTable

class AddUserQuery(
    private var usersTable: UsersTable,
) {
    fun addUser(userName: String) {
        val usersTableValues = ContentValues().apply {
            put(UsersTable.COL_ID, usersTable.generateNewId())
            put(UsersTable.COL_NAME, userName)
        }

        usersTable.insert(usersTableValues)
    }
}
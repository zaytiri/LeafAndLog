package personal.zaytiri.foodtracker.database.queries

import android.content.ContentValues
import personal.zaytiri.foodtracker.database.tables.UsersTable

class EditUserQuery(
    private var usersTable: UsersTable,
) {
    fun editUser(id: String, userName: String) {
        val values = ContentValues().apply {
            put(UsersTable.COL_NAME, userName)
        }

        usersTable.update(
            values,
            "${UsersTable.COL_ID} == ?",
            arrayOf(id)
        )
    }
}
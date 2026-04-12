package personal.zaytiri.foodtracker.database.queries

import personal.zaytiri.foodtracker.database.tables.UsersTable

class GetUserQuery(
    private var usersTable: UsersTable,
) {
    fun getUser(): UserRow? {
        val mealsCursor = usersTable.rawQuery(
            "SELECT * FROM ${usersTable.tableName()} LIMIT 1",
            arrayOf()
        )

        var user: UserRow? = null

        mealsCursor.use { cursor ->
            val userId = cursor.getColumnIndexOrThrow(UsersTable.COL_ID)
            val userName = cursor.getColumnIndexOrThrow(UsersTable.COL_NAME)

            if (cursor.moveToNext()) {
                user = UserRow(
                    userId = cursor.getString(userId),
                    userName = cursor.getString(userName),
                )
            }
        }

        return user
    }
}

data class UserRow(
    var userId: String,
    var userName: String,
)
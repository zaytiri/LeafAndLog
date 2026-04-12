package personal.zaytiri.foodtracker.database.queries

import personal.zaytiri.foodtracker.database.tables.UsersTable

class EditUserQuery(
    private var usersTable: UsersTable,
) {
    fun editUser(id: String, userName: String) {
        usersTable.rawQuery(
            "UPDATE ${usersTable.tableName()} " +
                    "SET ${UsersTable.COL_NAME} = $userName" +
                    "WHERE ${UsersTable.COL_ID} == $id",
            arrayOf(userName)
        )
    }
}
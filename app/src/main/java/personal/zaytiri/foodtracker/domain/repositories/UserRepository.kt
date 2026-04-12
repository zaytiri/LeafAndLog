package personal.zaytiri.foodtracker.domain.repositories

import android.content.Context
import personal.zaytiri.foodtracker.database.queries.AddUserQuery
import personal.zaytiri.foodtracker.database.queries.EditUserQuery
import personal.zaytiri.foodtracker.database.queries.GetUserQuery
import personal.zaytiri.foodtracker.database.tables.UsersTable
import personal.zaytiri.foodtracker.domain.mappers.toUserModel
import personal.zaytiri.foodtracker.domain.models.UserModel

class UserRepository(context: Context) {
    private val usersTable: UsersTable = UsersTable(context)

    fun getUser(): UserModel? {
        val query = GetUserQuery(
            usersTable,
        )

        val result = query.getUser()

        if (result == null) {
            return result
        }

        return result.toUserModel()
    }

    fun addUser(name: String) {
        val query = AddUserQuery(
            usersTable,
        )

        query.addUser(name)
    }

    fun editUser(id: String, name: String) {
        val query = EditUserQuery(
            usersTable,
        )

        query.editUser(id, name)
    }
}
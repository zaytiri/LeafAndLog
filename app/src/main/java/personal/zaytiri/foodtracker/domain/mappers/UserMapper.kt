package personal.zaytiri.foodtracker.domain.mappers

import personal.zaytiri.foodtracker.database.queries.UserRow
import personal.zaytiri.foodtracker.domain.models.UserModel

fun UserRow.toUserModel(): UserModel {
    return UserModel(
        this.userId,
        this.userName
    )
}
package personal.zaytiri.foodtracker.domain.models

class UserModel(
    val userId: String = "",
    val userName: String = DEFAULT_USER_NAME,
) {
    companion object {
        const val DEFAULT_USER_NAME = "Unknown User :("
    }
}
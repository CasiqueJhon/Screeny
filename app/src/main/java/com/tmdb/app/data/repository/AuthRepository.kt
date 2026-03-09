package com.tmdb.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.tmdb.app.data.local.AppDatabase
import com.tmdb.app.data.local.UserEntity
import com.tmdb.app.domain.model.Genre
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: AppDatabase,
    private val firebaseAuth: FirebaseAuth
) {
    private val userDao = db.userDao()
    private val prefs: SharedPreferences = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    private val CURRENT_USER_ID_KEY = "current_user_id"
    private val IS_GUEST_KEY = "is_guest"

    fun getCurrentUserId(): Long? {
        val userId = prefs.getLong(CURRENT_USER_ID_KEY, -1L)
        return if (userId == -1L) null else userId
    }

    fun getCurrentUserIdFlow(): Flow<Long?> {
        return kotlinx.coroutines.flow.flow {
            while (true) {
                val userId = prefs.getLong(CURRENT_USER_ID_KEY, -1L)
                emit(if (userId == -1L) null else userId)
                kotlinx.coroutines.delay(100)
            }
        }.distinctUntilChanged()
    }

    fun isGuest(): Boolean = prefs.getBoolean(IS_GUEST_KEY, true)

    fun getCurrentUser(): Flow<UserEntity?> {
        return getCurrentUserIdFlow()
            .flatMapLatest { userId ->
                if (userId != null) {
                    userDao.getUserById(userId)
                } else {
                    kotlinx.coroutines.flow.flowOf(null)
                }
            }
    }

    suspend fun login(email: String, password: String): Result<UserEntity> {
        val user = userDao.getUserByEmail(email)
        return if (user != null && user.passwordHash == hashPassword(password)) {
            prefs.edit {
                putLong(CURRENT_USER_ID_KEY, user.id)
                putBoolean(IS_GUEST_KEY, false)
            }
            com.tmdb.app.util.OneSignalHelper.setUserId(user.id.toString())
            syncFavoriteGenresToOneSignal(user.id, user.favoriteGenres)
            Result.success(user)
        } else {
            Result.failure(Exception("Email o contraseña incorrectos"))
        }
    }

    suspend fun register(name: String, email: String, password: String, favoriteGenres: List<Genre>): Result<UserEntity> {
        val existingUser = userDao.getUserByEmail(email)
        if (existingUser != null) {
            return Result.failure(Exception("El email ya está registrado"))
        }

        val genreIds = favoriteGenres.joinToString(",") { it.id.toString() }
        val user = UserEntity(
            email = email,
            name = name,
            passwordHash = hashPassword(password),
            favoriteGenres = genreIds
        )

        val userId = userDao.insertUser(user)
        val newUser = user.copy(id = userId)

        prefs.edit {
            putLong(CURRENT_USER_ID_KEY, userId)
            putBoolean(IS_GUEST_KEY, false)
        }

        com.tmdb.app.util.OneSignalHelper.setUserId(userId.toString())
        val genreTags = favoriteGenres.associate { "genre_${it.id}" to "true" }
        com.tmdb.app.util.OneSignalHelper.setTags(genreTags)

        return Result.success(newUser)
    }

    suspend fun getUserByIdSync(userId: Long): UserEntity? {
        return userDao.getUserById(userId).firstOrNull()
    }

    suspend fun updatePassword(userId: Long, newPassword: String): Result<Unit> {
        val user = getUserByIdSync(userId)
        return if (user != null) {
            val updatedUser = user.copy(passwordHash = hashPassword(newPassword))
            userDao.updateUser(updatedUser)
            Result.success(Unit)
        } else {
            Result.failure(Exception("Usuario no encontrado"))
        }
    }

    suspend fun updateFavoriteGenres(userId: Long, genres: List<Genre>): Result<Unit> {
        val user = getUserByIdSync(userId)
        return if (user != null) {
            val genreIds = genres.joinToString(",") { it.id.toString() }
            val updatedUser = user.copy(favoriteGenres = genreIds)
            userDao.updateUser(updatedUser)
            syncFavoriteGenresToOneSignal(userId, genreIds)
            Result.success(Unit)
        } else {
            Result.failure(Exception("Usuario no encontrado"))
        }
    }
    
    private fun syncFavoriteGenresToOneSignal(userId: Long, genreIdsString: String) {
        val genreIds = if (genreIdsString.isNotBlank()) {
            genreIdsString.split(",").mapNotNull { it.toIntOrNull() }
        } else {
            emptyList()
        }
        val genreTags = genreIds.associate { "genre_$it" to "true" }
        com.tmdb.app.util.OneSignalHelper.setTags(genreTags)
    }

    fun logout() {
        firebaseAuth.signOut()
        prefs.edit {
            remove(CURRENT_USER_ID_KEY)
            putBoolean(IS_GUEST_KEY, true)
        }
        com.tmdb.app.util.OneSignalHelper.logout()
    }

    fun logoutGoogle(context: Context) {
        logout()
        com.tmdb.app.util.GoogleSignInHelper.signOut(context)
    }

    fun continueAsGuest() {
        prefs.edit {
            remove(CURRENT_USER_ID_KEY)
            putBoolean(IS_GUEST_KEY, true)
        }
    }

    suspend fun signInWithGoogle(account: GoogleSignInAccount): Result<UserEntity> {
        return try {
            firebaseAuth.signOut()
            val credential = GoogleAuthProvider.getCredential(account.idToken, null)
            val firebaseUser = firebaseAuth.signInWithCredential(credential).await().user

            if (firebaseUser != null) {
                val email = firebaseUser.email ?: return Result.failure(Exception("Email no disponible"))
                val name = firebaseUser.displayName ?: "Usuario"
                
                var user = userDao.getUserByEmail(email)
                if (user == null) {
                    val newUser = UserEntity(
                        email = email,
                        name = name,
                        passwordHash = "",
                        favoriteGenres = ""
                    )
                    val userId = userDao.insertUser(newUser)
                    user = newUser.copy(id = userId)
                } else {
                    val updatedUser = user.copy(
                        name = name,
                        passwordHash = ""
                    )
                    userDao.updateUser(updatedUser)
                    user = updatedUser
                }

                prefs.edit {
                    putLong(CURRENT_USER_ID_KEY, user.id)
                    putBoolean(IS_GUEST_KEY, false)
                }

                com.tmdb.app.util.OneSignalHelper.setUserId(user.id.toString())
                syncFavoriteGenresToOneSignal(user.id, user.favoriteGenres)

                Result.success(user)
            } else {
                Result.failure(Exception("Error en autenticación con Google"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(password.toByteArray())
        return hash.joinToString("") { "%02x".format(it) }
    }
}

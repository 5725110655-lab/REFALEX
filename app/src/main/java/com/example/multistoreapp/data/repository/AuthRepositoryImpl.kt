package com.example.multistoreapp.data.repository

import com.example.multistoreapp.core.model.AppUser
import com.example.multistoreapp.core.model.UserRole
import com.example.multistoreapp.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepositoryImpl (
    private val auth : FirebaseAuth,
    private val firestore : FirebaseFirestore
) : AuthRepository {
    private val collectionUsers: String = "users"

    private fun usersRef() = firestore.collection(collectionUsers)

    override suspend fun registerUser(
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        phone: String,
        role: UserRole
    ): Result<AppUser> =
        runCatching {
            val firstNameTrimmed: String = firstName.trim()
            val lastNameTrimmed: String = lastName.trim()
            val emailTrimmed: String = email.trim()
            val phoneTrimmed: String = phone.trim()

            if (firstNameTrimmed.isBlank()) {
                throw IllegalArgumentException("El nombre del usuario esta vacio!!!")
            }

            if (lastNameTrimmed.isBlank()) {
                throw IllegalArgumentException("El apellido del usuario esta vacio!!!")
            }

            if (emailTrimmed.isBlank()) {
                throw IllegalArgumentException("El email del usuario esta vacio!!!")
            }

            if (password.isBlank()) {
                throw IllegalArgumentException("La contraseña del usuario esta vacio!!!")
            }

            if (password.length < 6) {
                throw IllegalArgumentException("La contraseña debe tener al menos 6 caracteres")
            }

            val createdAt: Long = System.currentTimeMillis()

            val authResult =
                auth.createUserWithEmailAndPassword(emailTrimmed, password)
                    .await()

            val firebaseUser = authResult.user
                ?: throw IllegalArgumentException("No se pudo obtener el usuario registrado desde Firebase!!!")

            val finalUser = AppUser(
                uid = firebaseUser.uid,
                firstName = firstNameTrimmed,
                lastName = lastNameTrimmed,
                email = emailTrimmed,
                phone = phoneTrimmed,
                role = role.name,
                createAt = createdAt
            )

            val data = mapOf(
                "uid" to finalUser.uid,
                "firstName" to finalUser.firstName,
                "lastName" to finalUser.lastName,
                "email" to finalUser.email,
                "phone" to finalUser.phone,
                "role" to finalUser.role,
                "createAt" to finalUser.createAt
            )

            try {
                usersRef()
                    .document(finalUser.uid)
                    .set(data)
                    .await()
            } catch (e: Exception) {
                // Evita cuentas huérfanas: si el perfil no se pudo guardar,
                // se elimina el usuario de Authentication para poder reintentar.
                runCatching { firebaseUser.delete().await() }
                auth.signOut()
                throw e
            }
            finalUser
        }

    override suspend fun login(
        email: String,
        password: String
    ): Result<AppUser> =
        runCatching {
            val emailTrimmed: String = email.trim()

            if (emailTrimmed.isBlank()) {
                throw IllegalArgumentException("El correo esta vacio!!!")
            }

            if (password.isBlank()) {
                throw IllegalArgumentException("La contraseña esta vacia!!!")
            }

            auth.signInWithEmailAndPassword(emailTrimmed, password)
                .await()

            val currentUser = auth.currentUser
                ?: throw IllegalArgumentException("No se pudo obtener el usuario autenticado!!!")

            val snapshot =
                usersRef()
                    .document(currentUser.uid)
                    .get()
                    .await()
            val appUser : AppUser =
                snapshot.toObject(AppUser::class.java)
                    ?: throw IllegalArgumentException("No se encontro la informacion del usuario en firestore!!!")
            appUser
        }

    override suspend fun getCurrentUser(): AppUser? =
        runCatching {
            val currentUser = auth.currentUser ?: return null

            val snapshot = usersRef()
                .document(currentUser.uid)
                .get()
                .await()

            snapshot.toObject(AppUser::class.java)
    }.getOrNull()

    override fun logout() {
        auth.signOut()
    }
}
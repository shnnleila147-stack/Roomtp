package com.example.room.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Delete
import androidx.room.Query

@Dao
interface UtilisateurDao {

    @Query("SELECT * FROM utilisateurs")
    suspend fun getAllUtilisateurs(): List<Utilisateur>

    @Insert
    suspend fun insererUtilisateur(utilisateur: Utilisateur)

    @Delete
    suspend fun supprimerUtilisateur(utilisateur: Utilisateur)

    @Query("SELECT COUNT(*) FROM utilisateurs")
    suspend fun compterUtilisateurs(): Int
}
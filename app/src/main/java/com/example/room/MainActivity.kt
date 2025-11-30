package com.example.room

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.room.data.AppDatabase
import com.example.room.data.Utilisateur
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {


    private lateinit var etNom: EditText
    private lateinit var etEmail: EditText
    private lateinit var btnAjouterManuel: Button
    private lateinit var btnAfficher: Button
    private lateinit var btnSupprimer: Button
    private lateinit var tvInfo: TextView
    private lateinit var tvUtilisateurs: TextView
    private lateinit var tvStatut: TextView

    private lateinit var utilisateurDao: com.example.room.data.UtilisateurDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        initializeComponents()


        initializeDatabase()

        setupButtonListeners()

        updateStatus("App is ready to use")
    }

    private fun initializeComponents() {
        etNom = findViewById(R.id.etNom)
        etEmail = findViewById(R.id.etEmail)
        btnAjouterManuel = findViewById(R.id.btnAjouterManuel)
        btnAfficher = findViewById(R.id.btnAfficher)
        btnSupprimer = findViewById(R.id.btnSupprimer)
        tvInfo = findViewById(R.id.tvInfo)
        tvUtilisateurs = findViewById(R.id.tvUtilisateurs)
        tvStatut = findViewById(R.id.tvStatut)
    }

    private fun initializeDatabase() {
        try {
            val db = AppDatabase.getInstance(this)
            utilisateurDao = db.utilisateurDao()
            updateStatus("Database initialized successfully")
        } catch (e: Exception) {
            updateStatus("Database initialization failed")
            Toast.makeText(this, "Database error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupButtonListeners() {
        //
        btnAjouterManuel.setOnClickListener {
            addUserManually()
        }

        //
        btnAfficher.setOnClickListener {
            showAllUsers()
        }

        //
        btnSupprimer.setOnClickListener {
            deleteAllUsers()
        }
    }

    private fun addUserManually() {
        val name = etNom.text.toString().trim()
        val email = etEmail.text.toString().trim()


        if (name.isEmpty()) {
            etNom.error = "Please enter name"
            etNom.requestFocus()
            return
        }

        if (email.isEmpty()) {
            etEmail.error = "Please enter email"
            etEmail.requestFocus()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Please enter a valid email address"
            etEmail.requestFocus()
            return
        }

        lifecycleScope.launch {
            try {
                updateStatus("Adding user...")


                val newUser = Utilisateur(
                    nom = name,
                    email = email
                )


                withContext(Dispatchers.IO) {
                    utilisateurDao.insererUtilisateur(newUser)
                }


                etNom.text.clear()
                etEmail.text.clear()


                tvInfo.text = "User added: $name"
                updateStatus("User added successfully")
                Toast.makeText(this@MainActivity, " User added successfully!", Toast.LENGTH_SHORT).show()


                showAllUsers()

            } catch (e: Exception) {
                tvInfo.text = "Error adding user: ${e.message}"
                updateStatus("Failed to add user")
                Toast.makeText(this@MainActivity, " Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showAllUsers() {
        lifecycleScope.launch {
            try {
                updateStatus("Loading users...")

                val usersList = withContext(Dispatchers.IO) {
                    utilisateurDao.getAllUtilisateurs()
                }

                displayUsersInList(usersList)

            } catch (e: Exception) {
                tvUtilisateurs.text = " Error loading users: ${e.message}"
                tvInfo.text = "Failed to load data"
                updateStatus("Error loading data")
                Toast.makeText(this@MainActivity, " Error loading users", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun displayUsersInList(usersList: List<Utilisateur>) {
        if (usersList.isEmpty()) {
            tvUtilisateurs.text = " No users found in database\n\nUse the form above to add a new user"
            tvInfo.text = "No users to display"
            updateStatus("No data available")
        } else {
            val usersText = StringBuilder()
            usersText.append(" Total Users: ${usersList.size}\n\n")

            usersList.forEachIndexed { index, user ->
                usersText.append("${index + 1}.  ${user.nom}\n")
                usersText.append("    ${user.email}\n")
                usersText.append("    ID: ${user.id}\n")
                usersText.append("   ──────────────────────\n")
            }

            tvUtilisateurs.text = usersText.toString()
            tvInfo.text = "Displaying ${usersList.size} users"
            updateStatus("Loaded ${usersList.size} users")
        }
    }

    private fun deleteAllUsers() {
        lifecycleScope.launch {
            try {
                updateStatus("Deleting users...")

                val usersList = withContext(Dispatchers.IO) {
                    utilisateurDao.getAllUtilisateurs()
                }

                if (usersList.isEmpty()) {
                    tvInfo.text = "No users to delete"
                    Toast.makeText(this@MainActivity, "No users to delete", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                withContext(Dispatchers.IO) {
                    usersList.forEach { utilisateurDao.supprimerUtilisateur(it) }
                }

                tvUtilisateurs.text = " All users deleted successfully\n\nUse the form above to add a new user"
                tvInfo.text = "Deleted ${usersList.size} users"
                updateStatus("Deleted successfully")
                Toast.makeText(this@MainActivity, " Deleted ${usersList.size} users", Toast.LENGTH_SHORT).show()

            } catch (e: Exception) {
                tvInfo.text = "Error deleting users: ${e.message}"
                updateStatus("Failed to delete")
                Toast.makeText(this@MainActivity, " Error deleting users", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun updateStatus(status: String) {
        tvStatut.text = "Status: $status"
    }
}
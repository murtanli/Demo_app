package com.example.test_application_app.FireBase_activity

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.test_application_app.Api_activity.Api_act
import com.example.test_application_app.R
import com.example.test_application_app.FireBase_activity.User
import com.example.test_application_app.Local_activity.Local_storage_act
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private lateinit var database: DatabaseReference
    private lateinit var edName: EditText
    private lateinit var edSecName: EditText
    private lateinit var edEmail: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Инициализация Firebase Realtime Database
        database = FirebaseDatabase.getInstance().reference

        // Инициализация EditText полей
        edName = findViewById(R.id.edName)
        edSecName = findViewById(R.id.edSecName)
        edEmail = findViewById(R.id.edEmail)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Опционально: запускаем real-time слушатель
        setupRealTimeListener()
    }

    // Функция для кнопки Save
    fun onClickSave(view: View) {
        saveUserToDatabase()
    }

    // Функция для кнопки Read
    fun onClickRead(view: View) {
        readUsersFromDatabase()
    }

    private fun saveUserToDatabase() {
        val name = edName.text.toString().trim()
        val secondName = edSecName.text.toString().trim()
        val email = edEmail.text.toString().trim()

        // Проверка на пустые поля
        if (name.isEmpty() || secondName.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Заполните все поля!", Toast.LENGTH_SHORT).show()
            return
        }

        // Проверка email
        if (!isValidEmail(email)) {
            Toast.makeText(this, "Введите корректный email!", Toast.LENGTH_SHORT).show()
            return
        }

        // Создаем уникальный ID для пользователя
        val userId = database.child("users").push().key

        if (userId != null) {
            val user = User(
                id = userId,
                name = name,
                secondName = secondName,
                email = email
            )

            // Сохраняем в базу данных
            database.child("users").child(userId).setValue(user)
                .addOnSuccessListener {
                    // Очищаем поля после успешного сохранения
                    edName.text.clear()
                    edSecName.text.clear()
                    edEmail.text.clear()

                    Toast.makeText(this, "Данные сохранены успешно!", Toast.LENGTH_SHORT).show()
                    println("Пользователь сохранен: $user")
                }
                .addOnFailureListener { exception ->
                    Toast.makeText(this, "Ошибка сохранения: ${exception.message}", Toast.LENGTH_LONG).show()
                    println("Ошибка сохранения: ${exception.message}")
                }
        }
    }

    private fun readUsersFromDatabase() {
        // Показываем загрузку
        Toast.makeText(this, "Загружаем данные...", Toast.LENGTH_SHORT).show()

        // Читаем данные из базы
        database.child("users").get()
            .addOnSuccessListener { dataSnapshot ->
                val users = mutableListOf<User>()

                // Преобразуем данные в объекты User
                for (snapshot in dataSnapshot.children) {
                    val user = snapshot.getValue(User::class.java)
                    user?.let { users.add(it) }
                }

                // Показываем данные в диалоге
                showUsersDialog(users)
                println("Загружено пользователей: ${users.size}")
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Ошибка чтения: ${exception.message}", Toast.LENGTH_LONG).show()
                println("Ошибка чтения: ${exception.message}")
            }
    }

    private fun showUsersDialog(users: List<User>) {
        val userListText = StringBuilder()

        if (users.isEmpty()) {
            userListText.append("Нет сохраненных пользователей")
        } else {
            userListText.append("Сохраненные пользователи:\n\n")
            users.forEachIndexed { index, user ->
                userListText.append("${index + 1}. Пользователь:\n")
                userListText.append("   Имя: ${user.name}\n")
                userListText.append("   Фамилия: ${user.secondName}\n")
                userListText.append("   Email: ${user.email}\n")
                userListText.append("   ID: ${user.id}\n")
                userListText.append("   --------------------\n")
            }
        }

        AlertDialog.Builder(this)
            .setTitle("Данные из Firebase")
            .setMessage(userListText.toString())
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .setNeutralButton("Очистить базу") { dialog, _ ->
                clearDatabase()
                dialog.dismiss()
            }
            .show()
    }

    // Real-time слушатель - автоматически обновляет данные при изменениях
    private fun setupRealTimeListener() {
        database.child("users").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                val usersCount = dataSnapshot.childrenCount
                println("Real-time обновление: сейчас $usersCount пользователей в базе")

                // Можно обновить UI или показать уведомление
                if (usersCount > 0) {
                    // Например, обновить счетчик в заголовке
                    // supportActionBar?.title = "Пользователей: $usersCount"
                }
            }

            override fun onCancelled(databaseError: DatabaseError) {
                println("Real-time ошибка: ${databaseError.message}")
            }
        })
    }

    // Дополнительные функции

    private fun clearDatabase() {
        database.child("users").removeValue()
            .addOnSuccessListener {
                Toast.makeText(this, "База данных очищена!", Toast.LENGTH_SHORT).show()
                println("База данных очищена")
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Ошибка очистки: ${exception.message}", Toast.LENGTH_LONG).show()
                println("Ошибка очистки: ${exception.message}")
            }
    }

    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    // Функция для обновления пользователя
    private fun updateUser(userId: String, newName: String, newSecondName: String, newEmail: String) {
        val updates = mapOf(
            "name" to newName,
            "secondName" to newSecondName,
            "email" to newEmail
        )

        database.child("users").child(userId).updateChildren(updates)
            .addOnSuccessListener {
                Toast.makeText(this, "Данные обновлены!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Ошибка обновления: ${exception.message}", Toast.LENGTH_LONG).show()
            }
    }

    // Функция для удаления пользователя
    private fun deleteUser(userId: String) {
        database.child("users").child(userId).removeValue()
            .addOnSuccessListener {
                Toast.makeText(this, "Пользователь удален!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Ошибка удаления: ${exception.message}", Toast.LENGTH_LONG).show()
            }
    }

    // Функция для поиска пользователя по email
    private fun searchUserByEmail(email: String) {
        database.child("users")
            .orderByChild("email")
            .equalTo(email)
            .get()
            .addOnSuccessListener { dataSnapshot ->
                val users = mutableListOf<User>()
                for (snapshot in dataSnapshot.children) {
                    val user = snapshot.getValue(User::class.java)
                    user?.let { users.add(it) }
                }

                if (users.isNotEmpty()) {
                    showUsersDialog(users)
                } else {
                    Toast.makeText(this, "Пользователь с email $email не найден", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Ошибка поиска: ${exception.message}", Toast.LENGTH_LONG).show()
            }
    }

    fun onPreviousClick(view: View) {
        // Переход на предыдущую страницу (локальная БД)
        val intent = Intent(this, Local_storage_act::class.java)
        startActivity(intent)
        finish() // закрыть текущую активити
    }

    fun onNextClick(view: View) {
        // Переход на следующую страницу (API)
        val intent = Intent(this, Api_act::class.java)
        startActivity(intent)
        finish() // закрыть текущую активити
    }

    override fun onDestroy() {
        super.onDestroy()
        // Здесь можно отписаться от слушателей если нужно
    }
}
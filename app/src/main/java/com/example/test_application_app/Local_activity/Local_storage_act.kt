package com.example.test_application_app.Local_activity

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.test_application_app.Api_activity.Api_act
import com.example.test_application_app.FireBase_activity.MainActivity
import com.example.test_application_app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class Local_storage_act : AppCompatActivity() {

    private lateinit var database: AppDatabase
    private lateinit var prefsManager: PrefsManager
    private lateinit var fileManager: FileStorageManager

    // UI элементы
    private lateinit var edName: EditText
    private lateinit var edEmail: EditText
    private lateinit var btnSaveRoom: Button
    private lateinit var btnSavePrefs: Button
    private lateinit var btnSaveFile: Button
    private lateinit var btnLoadData: Button
    private lateinit var rvUsers: RecyclerView
    private lateinit var tvPrefsData: TextView
    private lateinit var tvFilesList: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_local_storage)

        // Инициализация
        database = AppDatabase.getDatabase(this)
        prefsManager = PrefsManager(this)
        fileManager = FileStorageManager(this)

        initViews()
        setupClickListeners()
        loadStoredData()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
    fun onPreviousClick(view: View) {
        // Переход на предыдущую страницу (локальная БД)
        val intent = Intent(this, Api_act::class.java)
        startActivity(intent)
        finish() // закрыть текущую активити
    }

    fun onNextClick(view: View) {
        // Переход на следующую страницу (API)
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish() // закрыть текущую активити
    }
    private fun initViews() {
        edName = findViewById(R.id.edName)
        edEmail = findViewById(R.id.edEmail)
        btnSaveRoom = findViewById(R.id.btnSaveRoom)
        btnSavePrefs = findViewById(R.id.btnSavePrefs)
        btnSaveFile = findViewById(R.id.btnSaveFile)
        btnLoadData = findViewById(R.id.btnLoadData)
        rvUsers = findViewById(R.id.rvUsers)
        tvPrefsData = findViewById(R.id.tvPrefsData)
        tvFilesList = findViewById(R.id.tvFilesList)

        rvUsers.layoutManager = LinearLayoutManager(this)
    }



    private fun setupClickListeners() {
        btnSaveRoom.setOnClickListener { saveToRoom() }
        btnSavePrefs.setOnClickListener { saveToPrefs() }
        btnSaveFile.setOnClickListener { saveToFile() }
        btnLoadData.setOnClickListener { loadAllData() }
    }

    // ДОБАВЛЕННАЯ ФУНКЦИЯ - загружает данные при запуске
    private fun loadStoredData() {
        loadPrefsData()
        loadFilesList()
    }



    private fun saveToRoom() {
        val name = edName.text.toString()
        val email = edEmail.text.toString()

        if (name.isBlank() || email.isBlank()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            val user = User(
                id = System.currentTimeMillis().toString(),
                name = name,
                email = email
            )
            database.userDao().insertUser(user)

            runOnUiThread {
                Toast.makeText(this@Local_storage_act, "Сохранено в Room", Toast.LENGTH_SHORT).show()
                clearFields()
                loadRoomData() // Обновляем список после сохранения
            }
        }
    }

    private fun saveToPrefs() {
        val name = edName.text.toString()
        val email = edEmail.text.toString()

        prefsManager.saveString("user_name", name)
        prefsManager.saveString("user_email", email)
        prefsManager.saveBoolean("data_saved", true)

        Toast.makeText(this, "Сохранено в SharedPreferences", Toast.LENGTH_SHORT).show()
        clearFields()
        loadPrefsData() // Обновляем данные Prefs
    }

    private fun saveToFile() {
        val name = edName.text.toString()
        val email = edEmail.text.toString()

        if (name.isBlank()) {
            Toast.makeText(this, "Введите имя для файла", Toast.LENGTH_SHORT).show()
            return
        }

        val content = "Имя: $name\nEmail: $email\nВремя: ${System.currentTimeMillis()}"
        val filename = "user_${System.currentTimeMillis()}.txt"

        val success = fileManager.saveTextFile(filename, content)

        if (success) {
            Toast.makeText(this, "Сохранено в файл: $filename", Toast.LENGTH_SHORT).show()
            clearFields()
            loadFilesList() // Обновляем список файлов
        } else {
            Toast.makeText(this, "Ошибка сохранения файла", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadAllData() {
        loadRoomData()
        loadPrefsData()
        loadFilesList()
    }

    private fun loadRoomData() {
        CoroutineScope(Dispatchers.IO).launch {
            val users = database.userDao().getAllUsers()

            runOnUiThread {
                if (users.isNotEmpty()) {
                    val adapter = UserAdapter(users)
                    rvUsers.adapter = adapter
                } else {
                    // Если данных нет, показываем заглушку
                    val emptyList = listOf(User("1", "Нет данных", "Добавьте пользователей"))
                    val adapter = UserAdapter(emptyList)
                    rvUsers.adapter = adapter
                }
            }
        }
    }

    private fun loadPrefsData() {
        val name = prefsManager.getString("user_name")
        val email = prefsManager.getString("user_email")
        val saved = prefsManager.getBoolean("data_saved")

        val prefsText = if (name.isNotEmpty() || email.isNotEmpty()) {
            """
            SharedPreferences данные:
            Имя: $name
            Email: $email
            Данные сохранены: $saved
            """.trimIndent()
        } else {
            "SharedPreferences: данные не сохранены"
        }

        tvPrefsData.text = prefsText
    }

    private fun loadFilesList() {
        val files = fileManager.getFileList()
        val filesText = if (files.isNotEmpty()) {
            "Сохраненные файлы:\n${files.joinToString("\n")}"
        } else {
            "Файлы не найдены"
        }

        tvFilesList.text = filesText
    }

    private fun clearFields() {
        edName.text.clear()
        edEmail.text.clear()
    }
}

// Адаптер для RecyclerView
class UserAdapter(private val users: List<User>) :
    RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvUserName)
        val tvEmail: TextView = itemView.findViewById(R.id.tvUserEmail)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]
        holder.tvName.text = user.name
        holder.tvEmail.text = user.email
    }

    override fun getItemCount() = users.size
}





















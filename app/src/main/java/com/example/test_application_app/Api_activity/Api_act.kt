package com.example.test_application_app.Api_activity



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
import com.example.test_application_app.R
import com.example.test_application_app.Api_activity.RetrofitClient
import com.example.test_application_app.Api_activity.Post
import com.example.test_application_app.Api_activity.User
import com.example.test_application_app.FireBase_activity.MainActivity
import com.example.test_application_app.Local_activity.Local_storage_act
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class Api_act : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnLoadPosts: Button
    private lateinit var btnLoadUsers: Button
    private lateinit var btnCreatePost: Button
    private lateinit var tvStatus: TextView
    private lateinit var etTitle: EditText
    private lateinit var etBody: EditText

    private val apiRepository = ApiRepository()
    private lateinit var adapter: ApiAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_api)

        initViews()
        setupRecyclerView()
        setupClickListeners()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
    fun onPreviousClick(view: View) {
        // Переход на предыдущую страницу (локальная БД)
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish() // закрыть текущую активити
    }

    fun onNextClick(view: View) {
        // Переход на следующую страницу (API)
        val intent = Intent(this, Local_storage_act::class.java)
        startActivity(intent)
        finish() // закрыть текущую активити
    }
    private fun initViews() {
        recyclerView = findViewById(R.id.rvApiData)
        progressBar = findViewById(R.id.progressBar)
        btnLoadPosts = findViewById(R.id.btnLoadPosts)
        btnLoadUsers = findViewById(R.id.btnLoadUsers)
        btnCreatePost = findViewById(R.id.btnCreatePost)
        tvStatus = findViewById(R.id.tvStatus)
        etTitle = findViewById(R.id.etTitle)
        etBody = findViewById(R.id.etBody)
    }

    private fun setupRecyclerView() {
        adapter = ApiAdapter(emptyList())
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun setupClickListeners() {
        btnLoadPosts.setOnClickListener { loadPosts() }
        btnLoadUsers.setOnClickListener { loadUsers() }
        btnCreatePost.setOnClickListener { createPost() }
    }

    private fun loadPosts() {
        showLoading(true)
        tvStatus.text = "Загрузка постов..."

        CoroutineScope(Dispatchers.IO).launch {
            when (val result = apiRepository.getPosts()) {
                is ApiRepository.Result.Success -> {
                    withContext(Dispatchers.Main) {
                        showLoading(false)
                        adapter.updateData(result.data)
                        tvStatus.text = "Загружено ${result.data.size} постов"
                    }
                }
                is ApiRepository.Result.Error -> {
                    withContext(Dispatchers.Main) {
                        showLoading(false)
                        tvStatus.text = "Ошибка: ${result.exception.message}"
                        Toast.makeText(this@Api_act, "Ошибка загрузки", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun loadUsers() {
        showLoading(true)
        tvStatus.text = "Загрузка пользователей..."

        CoroutineScope(Dispatchers.IO).launch {
            when (val result = apiRepository.getUsers()) {
                is ApiRepository.Result.Success -> {
                    withContext(Dispatchers.Main) {
                        showLoading(false)
                        adapter.updateData(result.data)
                        tvStatus.text = "Загружено ${result.data.size} пользователей"
                    }
                }
                is ApiRepository.Result.Error -> {
                    withContext(Dispatchers.Main) {
                        showLoading(false)
                        tvStatus.text = "Ошибка: ${result.exception.message}"
                        Toast.makeText(this@Api_act, "Ошибка загрузки", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun createPost() {
        val title = etTitle.text.toString().trim()
        val body = etBody.text.toString().trim()

        if (title.isEmpty() || body.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
            return
        }

        showLoading(true)
        tvStatus.text = "Создание поста..."

        val newPost = Post(
            userId = 1, // Пример ID пользователя
            id = 0, // ID будет присвоен сервером
            title = title,
            body = body
        )

        CoroutineScope(Dispatchers.IO).launch {
            when (val result = apiRepository.createPost(newPost)) {
                is ApiRepository.Result.Success -> {
                    withContext(Dispatchers.Main) {
                        showLoading(false)
                        etTitle.text.clear()
                        etBody.text.clear()
                        tvStatus.text = "Пост создан! ID: ${result.data.id}"
                        Toast.makeText(this@Api_act, "Пост успешно создан", Toast.LENGTH_SHORT).show()
                    }
                }
                is ApiRepository.Result.Error -> {
                    withContext(Dispatchers.Main) {
                        showLoading(false)
                        tvStatus.text = "Ошибка создания: ${result.exception.message}"
                        Toast.makeText(this@Api_act, "Ошибка создания поста", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }
}

// Универсальный адаптер для отображения данных
class ApiAdapter(private var items: List<Any>) :
    RecyclerView.Adapter<ApiAdapter.ApiViewHolder>() {

    class ApiViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvItemTitle)
        val tvBody: TextView = itemView.findViewById(R.id.tvItemBody)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ApiViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_api_data, parent, false)
        return ApiViewHolder(view)
    }

    override fun onBindViewHolder(holder: ApiViewHolder, position: Int) {
        val item = items[position]

        when (item) {
            is Post -> {
                holder.tvTitle.text = item.title
                holder.tvBody.text = item.body
            }
            is User -> {
                holder.tvTitle.text = item.name
                holder.tvBody.text = "Email: ${item.email}\nPhone: ${item.phone}"
            }
            else -> {
                holder.tvTitle.text = "Неизвестный тип данных"
                holder.tvBody.text = ""
            }
        }
    }

    override fun getItemCount() = items.size

    fun updateData(newItems: List<Any>) {
        items = newItems
        notifyDataSetChanged()
    }
}
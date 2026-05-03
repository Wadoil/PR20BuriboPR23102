package com.example.pr20greshnaykovpr_23102

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var edName: EditText
    private lateinit var edSName: EditText
    private lateinit var edMail: EditText
    private lateinit var edAge: EditText
    private lateinit var edPhone: EditText
    private lateinit var edCity: EditText
    private lateinit var btnSave: Button
    private lateinit var btnRead: Button
    private lateinit var tvResult: TextView

    private lateinit var myDataBase: DatabaseReference
    private val USER_KEY = "Users"   // Название узла в базе данных

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()

        // Подключение к Firebase Realtime Database
        myDataBase = FirebaseDatabase.getInstance().getReference(USER_KEY)
    }

    private fun initViews() {
        edName = findViewById(R.id.edName)
        edSName = findViewById(R.id.edSName)
        edMail = findViewById(R.id.edMail)
        edAge = findViewById(R.id.edAge)
        edPhone = findViewById(R.id.edPhone)
        edCity = findViewById(R.id.edCity)

        btnSave = findViewById(R.id.btnSave)
        btnRead = findViewById(R.id.btnRead)
        tvResult = findViewById(R.id.tvResult)

        btnSave.setOnClickListener { saveUser() }
        btnRead.setOnClickListener { readUsers() }
    }

    // Сохранение пользователя в Firebase
    private fun saveUser() {
        val name = edName.text.toString().trim()
        val sname = edSName.text.toString().trim()
        val email = edMail.text.toString().trim()
        val ageStr = edAge.text.toString().trim()
        val phone = edPhone.text.toString().trim()
        val city = edCity.text.toString().trim()

        if (name.isEmpty() || sname.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Пожалуйста, заполните имя, фамилию и email!", Toast.LENGTH_SHORT).show()
            return
        }

        val age = if (ageStr.isEmpty()) 0 else ageStr.toInt()

        val newUser = User(name, sname, email, age, phone, city)

        // push() создаёт уникальный ключ для каждой записи
        myDataBase.push().setValue(newUser)
            .addOnSuccessListener {
                Toast.makeText(this, "Данные успешно сохранены в Firebase!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Ошибка сохранения: ${e.message}", Toast.LENGTH_LONG).show()
            }

        clearFields()
    }

    private fun clearFields() {
        edName.text.clear()
        edSName.text.clear()
        edMail.text.clear()
        edAge.text.clear()
        edPhone.text.clear()
        edCity.text.clear()
    }

    // Чтение всех пользователей в реальном времени
    private fun readUsers() {
        tvResult.text = "Загрузка данных из Firebase...\n\n"

        myDataBase.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                val result = StringBuilder()
                var count = 0

                for (ds in dataSnapshot.children) {
                    val user = ds.getValue(User::class.java)
                    if (user != null) {
                        count++
                        result.append("Запись #$count\n")
                            .append("Имя: ${user.name} ${user.sname}\n")
                            .append("Email: ${user.email}\n")
                            .append("Возраст: ${user.age}\n")
                            .append("Телефон: ${user.phone}\n")
                            .append("Город: ${user.city}\n")
                            .append("────────────────────\n\n")
                    }
                }

                if (count == 0) {
                    tvResult.text = "База данных пока пуста."
                } else {
                    tvResult.text = "Найдено записей: $count\n\n$result"
                }
            }

            override fun onCancelled(databaseError: DatabaseError) {
                Toast.makeText(this@MainActivity,
                    "Ошибка чтения базы: ${databaseError.message}",
                    Toast.LENGTH_LONG).show()
            }
        })
    }
}
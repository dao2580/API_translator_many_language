package vn.edu.usth.api_translate

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch


class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val tv = findViewById<TextView>(R.id.tvResult)

        lifecycleScope.launch {
            try {
                val vi = listOf("đèn học", " con chuột  ", " con người ","cái bánh kem","tờ giấy ")
                val en = TranslatorClient.translateViToEn(vi)
                tv.text = en.joinToString(", ")
                Log.d("TranslateDemo", "EN = $en")
            } catch (e: Exception) {
                tv.text = "Lỗi: ${e.message}"
                Log.e("TranslateDemo", "Error", e)
                Toast.makeText(this@MainActivity, "Lỗi dịch: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}

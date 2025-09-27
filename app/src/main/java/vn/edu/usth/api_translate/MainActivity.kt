package vn.edu.usth.api_translate

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class MainActivity : AppCompatActivity() {

    private lateinit var etInput: EditText
    private lateinit var spTarget: Spinner
    private lateinit var btnTranslate: Button
    private lateinit var tvResult: TextView

    private lateinit var langNames: Array<String>
    private lateinit var langCodes: Array<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etInput = findViewById(R.id.etInput)
        spTarget = findViewById(R.id.spTarget)
        btnTranslate = findViewById(R.id.btnTranslate)
        tvResult = findViewById(R.id.tvResult)

        langNames = resources.getStringArray(R.array.lang_names)
        langCodes = resources.getStringArray(R.array.lang_codes)

        spTarget.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            langNames
        )

        btnTranslate.setOnClickListener {
            val textEn = etInput.text.toString().trim()
            if (textEn.isEmpty()) {
                Toast.makeText(this, "Enter English text", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val idx = spTarget.selectedItemPosition
            val targetCode = langCodes.getOrNull(idx) ?: "vi"

            tvResult.text = "Translating…"

            lifecycleScope.launch {
                try {
                    val translated = withContext(Dispatchers.IO) {
                        TranslatorClient.translateEnTo(textEn, targetCode)
                    }
                    tvResult.text = translated
                } catch (e: Exception) {
                    tvResult.text = "Error: ${e.message}"
                    android.util.Log.e("TranslateDemo", "Fail", e)
                    Toast.makeText(this@MainActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

    }
}


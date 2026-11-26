package es.uniovi.converter

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var euroToDollar: Double = 1.16
    private lateinit var editTextEuros: EditText
    private lateinit var editTextDollars: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editTextEuros = findViewById(R.id.editTextEuros)
        editTextDollars = findViewById(R.id.editTextDollars)
    }

    fun onClickToDollars(view: View) {
        Log.d("MainActivity", "Pulsado To Dollars")
        Toast.makeText(this, "¡Me han pulsado!", Toast.LENGTH_SHORT).show()
        convert(editTextEuros, editTextDollars, euroToDollar)
    }

    fun onClickToEuros(view: View) {
        Log.d("MainActivity", "Pulsado To Euros")
        Toast.makeText(this, "¡Me han pulsado!", Toast.LENGTH_SHORT).show()
        convert(editTextDollars, editTextEuros, 1.0 / euroToDollar)
    }

    private fun convert(source: EditText, destination: EditText, factor: Double) {
        val text = source.text.toString()
        val value = text.toDoubleOrNull()
        if (value == null) {
            destination.setText("")
            return
        }
        destination.setText((value * factor).toString())
    }
}
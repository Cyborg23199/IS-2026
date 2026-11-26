package es.uniovi.converter

import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var editTextEuros: EditText
    private lateinit var editTextDollars: EditText
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editTextEuros = findViewById(R.id.editTextEuros)
        editTextDollars = findViewById(R.id.editTextDollars)

        viewModel.fetchExchangeRate()
    }

    fun onClickToDollars(view: View) {
        val factor = viewModel.euroToDollar
        convert(editTextEuros, editTextDollars, factor)
    }

    fun onClickToEuros(view: View) {
        val factor = 1.0 / viewModel.euroToDollar
        convert(editTextDollars, editTextEuros, factor)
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
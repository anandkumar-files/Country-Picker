package com.acviss.app.utilities.countryCodeutils

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.asuni.countrypicker.R
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.imageview.ShapeableImageView

class CountryPicker @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    private lateinit var selectedCountry: Country
    private val textView: TextView
    private val countries: List<Country>


    var listener: (Country) -> Unit = {}
    fun setOnSelectListener(listenerCall: (Country) -> Unit) {
        listener = listenerCall
    }

    init {
        orientation = HORIZONTAL
        LayoutInflater.from(context).inflate(R.layout.country_picker_layout, this, true)
        textView = findViewById(R.id.tvSelectedCountry)
        countries = loadCountriesFromJson()

        val defaultCountry = countries.find { it.iso2.equals("IN", ignoreCase = true) }
        defaultCountry?.let {
            selectedCountry = it
            textView.text = "${it.flag} ${it.dial_code}"
        }

        // Force root clickable
        this.isClickable = true
        this.isFocusable = true
        textView.setOnClickListener {
            showCountryDialog()
        }
    }


    private fun loadCountriesFromJson(): List<Country> {
        val inputStream = resources.openRawResource(R.raw.country_list)
        val json = inputStream.bufferedReader().use { it.readText() }
        val countries = mutableListOf<Country>()
        val jsonArray = org.json.JSONArray(json)

        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val country = Country(
                country = obj.getString("country"),
                iso2 = obj.getString("iso2"),
                dial_code = obj.getString("dial_code"),
                flag = obj.getString("flag"),
                mobileLength = obj.getString("mobile_length")
            )
            countries.add(country)
        }
        return countries
    }

    private fun showCountryDialog() {
        val inflater = LayoutInflater.from(context)
        val view = inflater.inflate(R.layout.dialog_country_list, null)

        val searchEditText = view.findViewById<EditText>(R.id.etSearch)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerView)
        val btnBack = view.findViewById<ShapeableImageView>(R.id.btnBack)

        recyclerView.layoutManager = LinearLayoutManager(context)

        // ✅ Use BottomSheetDialog instead of MaterialAlertDialog
        val dialog = BottomSheetDialog(context, R.style.DialogStyleRounded)
        dialog.setContentView(view)

        btnBack.setOnClickListener {
            dialog.dismiss()
        }

        val adapter = CountryAdapter(countries) { country ->
            selectedCountry = country
            textView.text = "${country.flag} ${country.dial_code}"
            dialog.dismiss()
            listener.invoke(country)
        }
        recyclerView.adapter = adapter

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().trim().lowercase()

                val filtered = if (query.isEmpty()) {
                    countries
                } else {
                    countries.filter { country ->
                        val nameMatch = country.country.lowercase().contains(query)
                        val codeMatch = country.dial_code.replace("+", "").contains(query)
                        val codeMatch1 = country.dial_code.contains(query)
                        nameMatch || codeMatch || codeMatch1
                    }
                }

                adapter.updateList(filtered)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        dialog.show()
    }


    fun getSelectedCountry(): Country = selectedCountry
}


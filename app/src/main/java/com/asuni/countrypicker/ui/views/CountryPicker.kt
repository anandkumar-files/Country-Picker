package com.asuni.countrypicker.ui.views

import android.content.Context
import android.graphics.Color
import android.graphics.Matrix
import android.text.Editable
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.graphics.drawable.DrawableCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.asuni.countrypicker.ui.models.Country
import com.asuni.countrypicker.ui.adapters.CountryAdapter
import com.asuni.countrypicker.R
import com.asuni.countrypicker.extensions.textToDrawable
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.imageview.ShapeableImageView
import org.json.JSONArray

class CountryPicker @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    private lateinit var selectedCountry: Country
    private val textView = TextView(context)
    private val flagImageView = ShapeableImageView(context)
    private val arrowImageView = ShapeableImageView(context)
    private val countries: List<Country>

    var showFlag: Boolean = true
        set(value) {
            field = value
            flagImageView.visibility = if (value) VISIBLE else GONE
        }
    var textColor: Int = Color.BLACK
        set(value) {
            field = value
            textView.setTextColor(value)
        }
    var textSizeSp: Float = 16f
        set(value) {
            field = value
            textView.textSize = value
        }

    var listener: (Country) -> Unit = {}
    fun setOnSelectListener(listenerCall: (Country) -> Unit) {
        listener = listenerCall
    }

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        val padding = (8 * resources.displayMetrics.density).toInt()
        setPadding(padding, padding, padding, padding)

        // Read XML attributes if any
        attrs?.let {
            val typedArray = context.obtainStyledAttributes(it, R.styleable.CountryPicker)
            showFlag = typedArray.getBoolean(R.styleable.CountryPicker_showFlag, true)
            textColor = typedArray.getColor(R.styleable.CountryPicker_textColor, Color.BLACK)
            textSizeSp = typedArray.getDimension(R.styleable.CountryPicker_textSize, 16f)
            typedArray.recycle()
        }

        // Flag layout params
        val flagParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
        flagParams.setMargins(0, 0, (5 * resources.displayMetrics.density).toInt(), 0)
        flagImageView.layoutParams = flagParams
        addView(flagImageView)

        // Text layout params
        val textParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
        textParams.setMargins(0, 0, (5 * resources.displayMetrics.density).toInt(), 0)
        textView.layoutParams = textParams
        addView(textView)

        // Arrow layout params
        arrowImageView.layoutParams = LayoutParams(
            (20 * resources.displayMetrics.density).toInt(),
            (20 * resources.displayMetrics.density).toInt()
        )
        arrowImageView.setImageResource(R.drawable.ic_arrow_drop_down) // add arrow drawable
        tintArrow(color = textColor)
        addView(arrowImageView)

        countries = loadCountriesFromJson()

        // Set default country
        val defaultCountry = countries.find { it.iso2.equals("IN", ignoreCase = true) }
        defaultCountry?.let {
            selectedCountry = it
            updateView(it)
        }

        // Click listener
        this.isClickable = true
        this.isFocusable = true
        setOnClickListener { showCountryDialog() }
        textView.setOnClickListener { showCountryDialog() }
        flagImageView.setOnClickListener { showCountryDialog() }
        arrowImageView.setOnClickListener { showCountryDialog() }
    }

    private fun tintArrow(color: Int) {
        val drawable = DrawableCompat.wrap(arrowImageView.drawable)
        DrawableCompat.setTint(drawable, color)
        arrowImageView.setImageDrawable(drawable)
    }

    private fun loadCountriesFromJson(): List<Country> {
        val inputStream = resources.openRawResource(R.raw.country_list)
        val json = inputStream.bufferedReader().use { it.readText() }
        val countries = mutableListOf<Country>()
        val jsonArray = JSONArray(json)
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            countries.add(
                Country(
                    country = obj.getString("country"),
                    iso2 = obj.getString("iso2"),
                    dial_code = obj.getString("dial_code"),
                    flag = obj.getString("flag"),
                    mobileLength = obj.getString("mobile_length")
                )
            )
        }
        return countries
    }

    private var countryDialog: BottomSheetDialog? = null

    private fun showCountryDialog() {
        if (countryDialog?.isShowing == true) return

        val inflater = LayoutInflater.from(context)
        val view = inflater.inflate(R.layout.dialog_country_list, null)

        val searchEditText = view.findViewById<EditText>(R.id.etSearch)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerView)
        val btnBack = view.findViewById<ShapeableImageView>(R.id.btnBack)

        recyclerView.layoutManager = LinearLayoutManager(context)

        countryDialog = BottomSheetDialog(context, R.style.DialogStyleRounded).apply {
            setContentView(view)
        }

        btnBack.setOnClickListener { countryDialog?.dismiss() }

        val adapter = CountryAdapter(countries) { country ->
            selectedCountry = country
            updateView(country)
            countryDialog?.dismiss()
            listener.invoke(country)
        }
        recyclerView.adapter = adapter

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().trim().lowercase()
                val filtered = if (query.isEmpty()) countries else countries.filter {
                    it.country.lowercase().contains(query) || it.dial_code.contains(query)
                }
                adapter.updateList(filtered)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        countryDialog?.show()
    }

    private fun updateView(country: Country) {
        if (showFlag) {
            flagImageView.setImageDrawable(context.textToDrawable(country.flag, 35f))
        }
        textView.text = "${country.dial_code}"
        textView.setTextColor(textColor)
        textView.textSize = textSizeSp
    }

    fun getSelectedCountry(): Country = selectedCountry
}

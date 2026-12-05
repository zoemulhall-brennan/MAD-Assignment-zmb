package com.example.mad_assignment_zmb


import android.os.Bundle
import android.content.Intent
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import android.net.Uri
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import timber.log.Timber
import com.example.mad_assignment_zmb.models.YardModel
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult


class AddEditActivity : AppCompatActivity(), AddEditContract.View {

    private lateinit var titleInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var priceInput: EditText
    private lateinit var websitelinkInput: EditText
    private lateinit var phone_numInput: EditText
    private lateinit var age_limitInput: EditText
    private lateinit var select_imageInput: ImageView //sets the image to the selected image
    private lateinit var xInput: EditText
    private lateinit var yInput: EditText
    private var selectedLatitude: Double? = null
    private var selectedLongitude: Double? = null
    private var selectedImageUri: Uri? = null // stores the selected image URI
    private var editingId: Long? = null

    private lateinit var presenter: AddEditContract.Presenter

    // Register Photo Picker activity launcher in single-select mode
    private val pickMedia = registerForActivityResult(PickVisualMedia()) { uri ->
        // Callback is invoked after the user selects a media item or closes the
        // photo picker.
        if (uri != null) {
            Timber.d("Selected URI: $uri")
            selectedImageUri = uri // 1. Remembers the selected photo

            // Grant persistent read permission to your app
            val flag = Intent.FLAG_GRANT_READ_URI_PERMISSION
            try {
                contentResolver.takePersistableUriPermission(uri, flag)
            } catch (e: Exception) {
                Timber.e(e, "Could not take persistable permission") // Logs print out the error
            }
            select_imageInput.setImageURI(uri)   // 2. Displays the preview on screen
        } else {
            Timber.d("No media selected") // Logs the fact that no media was selected
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_add_edit)


        titleInput =
            findViewById(R.id.titleInput)

        descriptionInput =
            findViewById(R.id.descriptionInput)

        priceInput =
            findViewById(R.id.priceInput)

        websitelinkInput =
            findViewById(R.id.websiteLinkInput)

        phone_numInput =
            findViewById(R.id.phoneNumInput)

        age_limitInput =
            findViewById(R.id.ageLimitInput)

        xInput =
            findViewById(R.id.xInput)

        yInput =
            findViewById(R.id.yInput)

        select_imageInput =
            findViewById(R.id.select_imageInput) // ImageView to display the selected image

        val select_imageButton =
            findViewById<Button>(R.id.imageButton) // Button to launch the photo picker

        val saveButton =
            findViewById<Button>(R.id.saveButton)

        val cancelButton =
            findViewById<Button>(R.id.cancelButton)

        editingId =
            intent.getLongExtra("id", -1L)
                .takeIf { it != -1L }

        presenter = AddEditPresenter(this, AppData.yards, editingId)

        if (editingId != null) {

            findViewById<TextView>(R.id.editYardView)
                .text = "Edit Yard"
        }

        presenter.start()

        val mapPicker = registerForActivityResult(StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val data = result.data ?: return@registerForActivityResult
                selectedLatitude = data.getDoubleExtra("latitude", 0.0)
                selectedLongitude = data.getDoubleExtra("longitude", 0.0)

                selectedLatitude?.let { xInput.setText(it.toString()) }
                selectedLongitude?.let { yInput.setText(it.toString()) }
            }
        }
        findViewById<Button>(R.id.buttonLoc).setOnClickListener {
            val intent = Intent(this, MapPickerActivity::class.java)
            val currentLat = selectedLatitude ?: xInput.text.toString().toDoubleOrNull()
            val currentLon = selectedLongitude ?: yInput.text.toString().toDoubleOrNull()
            // Pass the current location to the MapPickerActivity
            if (currentLat != null && currentLon != null) {
                intent.putExtra("latitude", currentLat)
                intent.putExtra("longitude", currentLon)
            }
            mapPicker.launch(intent)
        }


        select_imageButton.setOnClickListener { // Launch the photo picker when the button is clicked
            // Launch the photo picker for images only
            pickMedia.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
        }

        saveButton.setOnClickListener {
            presenter.saveYard(
                title = titleInput.text.toString().trim(),
                description = descriptionInput.text.toString().trim(),
                price = priceInput.text.toString().trim(),
                websiteLink = websitelinkInput.text.toString().trim(),
                phoneNum = phone_numInput.text.toString().trim(),
                ageLimit = age_limitInput.text.toString().trim(),
                xText = xInput.text.toString(),
                yText = yInput.text.toString(),
                image = selectedImageUri?.toString() ?: ""
            )
        }

        cancelButton.setOnClickListener {
            finish()
        }
    }

    override fun showYard(yard: YardModel) {

        titleInput.setText(yard.title)
        descriptionInput.setText(yard.desc)
        priceInput.setText(yard.price.toString())
        websitelinkInput.setText(yard.websitelink)
        phone_numInput.setText(yard.phone_num)
        age_limitInput.setText(yard.age_limit)
        xInput.setText(yard.x.toString())
        yInput.setText(yard.y.toString())

        if (yard.select_image.isNotEmpty()) { // Check if there's an image URI
            selectedImageUri = Uri.parse(yard.select_image) // Set the selected image URI to the one from the yard
            select_imageInput.setImageURI(selectedImageUri) // Display the preview on screen
        }
    }

    override fun showTitleRequiredError() {
        titleInput.error = "Yard name is required"
    }

    override fun showInvalidPriceError() {
        priceInput.error = "Enter a valid number"
    }

    override fun showYardCreated() {
        Toast.makeText(this, "Yard created", Toast.LENGTH_SHORT).show()
    }

    override fun showYardUpdated() {
        Toast.makeText(this, "Yard updated", Toast.LENGTH_SHORT).show()
    }

    override fun showYardNotFound() {
        Toast.makeText(this, "Yard not found", Toast.LENGTH_SHORT).show()
        finish()
    }

    override fun close() {
        finish()
    }
}


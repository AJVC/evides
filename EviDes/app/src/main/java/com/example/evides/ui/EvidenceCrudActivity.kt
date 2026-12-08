package com.example.evides.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.evides.R
import com.example.evides.domain.model.Evidence
import com.example.evides.domain.model.EvidenceType
import com.example.evides.util.ImageUtils
import com.example.evides.viewmodel.EvidenceCrudViewModel
import java.io.File

const val EXTRA_EVIDENCE_ID = "com.example.evides.EVIDENCE_ID"

class EvidenceCrudActivity : AppCompatActivity(), OnEvidenceClickListener {

    private lateinit var txtSearch: EditText
    private lateinit var txtNote: EditText
    private lateinit var buttonDelete: ImageButton
    private lateinit var imagePreview: ImageView
    private lateinit var adapter: EvidenceCrudAdapter
    private var isEditMode: Boolean = false
    private var selectedId: Long = -1
    private var folderCi: String = ""
    private var newPhotoFile: File? = null

    private val takeNewPhoto = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val file = newPhotoFile
        if (success && file != null) {
            askReplacePhoto(file)
        } else {
            file?.delete()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_evidence_crud)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        txtSearch = findViewById<EditText>(R.id.txtSearch_Evidence)
        txtNote = findViewById<EditText>(R.id.txtNote_Evidence)
        buttonDelete = findViewById<ImageButton>(R.id.buttonDelete)
        imagePreview = findViewById<ImageView>(R.id.imagePreview)

        val textTitle = findViewById<TextView>(R.id.textCrudTitle)
        val btnSearch = findViewById<ImageButton>(R.id.btnSearch_Evidence)
        val buttonBack = findViewById<ImageButton>(R.id.buttonBack)
        val buttonSave = findViewById<ImageButton>(R.id.buttonSave)
        val buttonCancel = findViewById<ImageButton>(R.id.buttonCancel)
        val buttonPhoto = findViewById<ImageButton>(R.id.buttonPhoto)
        val recycler = findViewById<RecyclerView>(R.id.rvEvidences_Crud)

        EvidenceCrudViewModel.init(applicationContext)
        folderCi = intent.getStringExtra(EXTRA_CI_NUMBER) ?: ""
        textTitle.text = "CI-" + folderCi

        adapter = EvidenceCrudAdapter(emptyList(), this)
        recycler.layoutManager = LinearLayoutManager(applicationContext)
        recycler.adapter = adapter
        loadList()

        val startId = intent.getLongExtra(EXTRA_EVIDENCE_ID, -1)
        if (startId != -1L) {
            val startEvidence = EvidenceCrudViewModel.getEvidenceById(startId)
            if (startEvidence != null) {
                onEvidenceClick(startEvidence)
            }
        }

        btnSearch.setOnClickListener(View.OnClickListener { view ->
            searchByNote(true)
        })

        txtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchByNote(false)
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })

        imagePreview.setOnClickListener(View.OnClickListener { view ->
            playSelectedVideo()
        })

        buttonBack.setOnClickListener(View.OnClickListener { view ->
            finish()
        })

        buttonSave.setOnClickListener(View.OnClickListener { view ->
            saveEvidence()
        })

        buttonDelete.setOnClickListener(View.OnClickListener { view ->
            askDeleteEvidence()
        })

        buttonCancel.setOnClickListener(View.OnClickListener { view ->
            cleanScreen()
        })

        buttonPhoto.setOnClickListener(View.OnClickListener { view ->
            if (!isEditMode) {
                Toast.makeText(this, getString(R.string.crud_msg_select_first),
                    Toast.LENGTH_LONG).show()
            } else {
                val current = EvidenceCrudViewModel.getEvidenceById(selectedId)
                if (current != null && current.type == EvidenceType.VIDEO) {
                    Toast.makeText(this, getString(R.string.crud_msg_photo_only),
                        Toast.LENGTH_LONG).show()
                } else {
                    openCamera()
                }
            }
        })
    }

    override fun onEvidenceClick(evidence: Evidence) {
        isEditMode = true
        selectedId = evidence.id
        txtNote.setText(evidence.note)
        buttonDelete.visibility = View.VISIBLE
        showPreview(evidence)
    }

    private fun showPreview(evidence: Evidence) {
        val bitmap = ImageUtils.loadEvidenceImage(evidence, 1200)
        if (bitmap != null) {
            imagePreview.setImageBitmap(bitmap)
            imagePreview.visibility = View.VISIBLE
        } else {
            imagePreview.visibility = View.GONE
        }
    }

    private fun playSelectedVideo() {
        val current = EvidenceCrudViewModel.getEvidenceById(selectedId) ?: return
        if (current.type != EvidenceType.VIDEO || current.uri.isBlank()) return
        try {
            val uri = FileProvider.getUriForFile(
                this,
                packageName + ".fileprovider",
                File(current.uri)
            )
            val intent = Intent(Intent.ACTION_VIEW)
            intent.setDataAndType(uri, "video/mp4")
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.crud_msg_no_player),
                Toast.LENGTH_LONG).show()
        }
    }

    private fun loadList() {
        adapter.setData(EvidenceCrudViewModel.getEvidencesByCi(folderCi))
    }

    private fun searchByNote(showMessage: Boolean) {
        val query = txtSearch.text.toString().trim()
        val all = EvidenceCrudViewModel.getEvidencesByCi(folderCi)
        if (query.isBlank()) {
            adapter.setData(all)
            return
        }
        val filtered = all.filter { it.note.contains(query, ignoreCase = true) }
        adapter.setData(filtered)
        if (filtered.isEmpty() && showMessage) {
            Toast.makeText(this, getString(R.string.crud_msg_not_found),
                Toast.LENGTH_LONG).show()
        }
    }

    private fun cleanScreen() {
        isEditMode = false
        selectedId = -1
        txtSearch.setText("")
        txtNote.setText("")
        buttonDelete.visibility = View.GONE
        imagePreview.visibility = View.GONE
        loadList()
    }

    private fun isValidationData(): Boolean {
        return txtNote.text.toString().trim().isNotBlank()
    }

    private fun saveEvidence() {
        try {
            if (!isValidationData()) {
                Toast.makeText(this, getString(R.string.crud_msg_incomplete),
                    Toast.LENGTH_LONG).show()
                return
            }
            if (!isEditMode) {
                val evidence = Evidence(
                    0,
                    folderCi,
                    EvidenceType.PHOTO,
                    "",
                    null,
                    null,
                    System.currentTimeMillis(),
                    txtNote.text.toString().trim()
                )
                EvidenceCrudViewModel.saveEvidence(evidence)
                cleanScreen()
                Toast.makeText(this, getString(R.string.crud_msg_saved),
                    Toast.LENGTH_LONG).show()
            } else {
                askUpdateEvidence()
            }
        } catch (e: Exception) {
            Toast.makeText(this, e.message.toString(), Toast.LENGTH_LONG).show()
        }
    }

    private fun askUpdateEvidence() {
        AlertDialog.Builder(this)
            .setMessage(getString(R.string.crud_dialog_update_question))
            .setPositiveButton(getString(R.string.crud_yes)) { dialog, which ->
                updateEvidence()
            }
            .setNegativeButton(getString(R.string.crud_no), null)
            .show()
    }

    private fun updateEvidence() {
        try {
            val current = EvidenceCrudViewModel.getEvidenceById(selectedId)
            if (current != null) {
                val changed = current.copy(note = txtNote.text.toString().trim())
                EvidenceCrudViewModel.updateEvidence(changed)
                cleanScreen()
                Toast.makeText(this, getString(R.string.crud_msg_updated),
                    Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, getString(R.string.crud_msg_not_found),
                    Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, e.message.toString(), Toast.LENGTH_LONG).show()
        }
    }

    private fun askDeleteEvidence() {
        AlertDialog.Builder(this)
            .setMessage(getString(R.string.crud_dialog_delete_question))
            .setPositiveButton(getString(R.string.crud_yes)) { dialog, which ->
                deleteEvidence()
            }
            .setNegativeButton(getString(R.string.crud_no), null)
            .show()
    }

    private fun deleteEvidence() {
        try {
            val current = EvidenceCrudViewModel.getEvidenceById(selectedId)
            EvidenceCrudViewModel.removeEvidence(selectedId)
            if (current != null && current.uri.isNotBlank()) {
                File(current.uri).delete()
            }
            cleanScreen()
            Toast.makeText(this, getString(R.string.crud_msg_deleted),
                Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, e.message.toString(), Toast.LENGTH_LONG).show()
        }
    }

    private fun openCamera() {
        try {
            val folder = File(filesDir, "photos")
            folder.mkdirs()
            val file = File(folder, folderCi + "_" + System.currentTimeMillis() + ".jpg")
            newPhotoFile = file
            val uri = FileProvider.getUriForFile(
                this,
                packageName + ".fileprovider",
                file
            )
            takeNewPhoto.launch(uri)
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.folder_camera_error),
                Toast.LENGTH_LONG).show()
        }
    }

    private fun askReplacePhoto(file: File) {
        AlertDialog.Builder(this)
            .setMessage(getString(R.string.crud_dialog_replace_question))
            .setPositiveButton(getString(R.string.crud_yes)) { dialog, which ->
                replacePhoto(file)
            }
            .setNegativeButton(getString(R.string.crud_no)) { dialog, which ->
                file.delete()
            }
            .setOnCancelListener {
                file.delete()
            }
            .show()
    }

    private fun replacePhoto(file: File) {
        val current = EvidenceCrudViewModel.getEvidenceById(selectedId)
        if (current == null) {
            file.delete()
            return
        }
        val oldPath = current.uri
        val changed = current.copy(uri = file.absolutePath)
        EvidenceCrudViewModel.updateEvidence(changed)
        if (oldPath.isNotBlank()) {
            File(oldPath).delete()
        }
        showPreview(changed)
        loadList()
        Toast.makeText(this, getString(R.string.crud_msg_photo_replaced),
            Toast.LENGTH_LONG).show()
    }
}
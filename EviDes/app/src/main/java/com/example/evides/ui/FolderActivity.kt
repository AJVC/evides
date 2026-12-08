package com.example.evides.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.evides.R
import com.example.evides.domain.model.Evidence
import com.example.evides.domain.model.EvidenceType
import com.example.evides.viewmodel.EvidenceCrudViewModel
import com.google.android.material.chip.ChipGroup
import java.io.File

class FolderActivity : AppCompatActivity(), OnEvidenceClickListener {

    private var ci: String = ""
    private var photoFile: File? = null
    private var videoFile: File? = null
    private var currentFilter: EvidenceType? = null
    private lateinit var adapter: EvidenceGridAdapter
    private lateinit var textEvidenceCount: TextView

    private val takePhoto = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val file = photoFile
        if (success && file != null) {
            saveCaptured(file, EvidenceType.PHOTO, R.string.folder_photo_saved)
        } else {
            file?.delete()
        }
    }

    private val takeVideo = registerForActivityResult(
        ActivityResultContracts.CaptureVideo()
    ) { success ->
        val file = videoFile
        if (success && file != null) {
            saveCaptured(file, EvidenceType.VIDEO, R.string.folder_video_saved)
        } else {
            file?.delete()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_folder)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        EvidenceCrudViewModel.init(applicationContext)
        ci = intent.getStringExtra(EXTRA_CI_NUMBER) ?: ""

        val textFolderName = findViewById<TextView>(R.id.textFolderName)
        val buttonBack = findViewById<ImageButton>(R.id.buttonBack)
        val buttonManage = findViewById<ImageButton>(R.id.buttonManage)
        val buttonAdd = findViewById<View>(R.id.buttonAdd)
        val recycler = findViewById<RecyclerView>(R.id.recyclerEvidences)
        val chipGroup = findViewById<ChipGroup>(R.id.chipGroupFilter)
        textEvidenceCount = findViewById<TextView>(R.id.textEvidenceCount)

        textFolderName.text = "CI-" + ci

        adapter = EvidenceGridAdapter(emptyList(), this)
        recycler.adapter = adapter

        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.contains(R.id.chipPhotos)) {
                currentFilter = EvidenceType.PHOTO
            } else if (checkedIds.contains(R.id.chipVideos)) {
                currentFilter = EvidenceType.VIDEO
            } else {
                currentFilter = null
            }
            loadEvidences()
        }

        buttonBack.setOnClickListener(View.OnClickListener { view ->
            finish()
        })

        buttonManage.setOnClickListener(View.OnClickListener { view ->
            val intent = Intent(this, EvidenceCrudActivity::class.java)
            intent.putExtra(EXTRA_CI_NUMBER, ci)
            startActivity(intent)
        })

        buttonAdd.setOnClickListener(View.OnClickListener { view ->
            askCaptureType()
        })
    }

    override fun onResume() {
        super.onResume()
        loadEvidences()
    }

    override fun onEvidenceClick(evidence: Evidence) {
        val intent = Intent(this, EvidenceCrudActivity::class.java)
        intent.putExtra(EXTRA_CI_NUMBER, ci)
        intent.putExtra(EXTRA_EVIDENCE_ID, evidence.id)
        startActivity(intent)
    }

    private fun loadEvidences() {
        val list = EvidenceCrudViewModel.getEvidencesByCiAndType(ci, currentFilter)
        adapter.setData(list)
        textEvidenceCount.text = getString(R.string.folder_evidence_count, list.size)
    }

    private fun askCaptureType() {
        val options = arrayOf(
            getString(R.string.folder_option_photo),
            getString(R.string.folder_option_video)
        )
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.folder_add))
            .setItems(options) { dialog, which ->
                if (which == 0) {
                    openCamera()
                } else {
                    openVideo()
                }
            }
            .show()
    }

    private fun saveCaptured(file: File, type: EvidenceType, messageId: Int) {
        val evidence = Evidence(
            0,
            ci,
            type,
            file.absolutePath,
            null,
            null,
            System.currentTimeMillis(),
            ""
        )
        val saved = EvidenceCrudViewModel.saveEvidence(evidence)
        loadEvidences()
        Toast.makeText(this, getString(messageId), Toast.LENGTH_LONG).show()
        onEvidenceClick(saved)
    }

    private fun openCamera() {
        try {
            val folder = File(filesDir, "photos")
            folder.mkdirs()
            val file = File(folder, ci + "_" + System.currentTimeMillis() + ".jpg")
            photoFile = file
            val uri = FileProvider.getUriForFile(
                this,
                packageName + ".fileprovider",
                file
            )
            takePhoto.launch(uri)
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.folder_camera_error),
                Toast.LENGTH_LONG).show()
        }
    }

    private fun openVideo() {
        try {
            val folder = File(filesDir, "videos")
            folder.mkdirs()
            val file = File(folder, ci + "_" + System.currentTimeMillis() + ".mp4")
            videoFile = file
            val uri = FileProvider.getUriForFile(
                this,
                packageName + ".fileprovider",
                file
            )
            takeVideo.launch(uri)
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.folder_camera_error),
                Toast.LENGTH_LONG).show()
        }
    }
}
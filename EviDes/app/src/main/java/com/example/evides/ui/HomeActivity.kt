package com.example.evides.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.evides.R
import com.example.evides.viewmodel.EvidenceCrudViewModel

const val EXTRA_CI_NUMBER = "com.example.evides.CI_NUMBER"

class HomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        EvidenceCrudViewModel.init(applicationContext)

        val editCiNumber = findViewById<EditText>(R.id.editCiNumber)
        val buttonContinue = findViewById<Button>(R.id.buttonContinue)

        buttonContinue.setOnClickListener(View.OnClickListener { view ->
            val ci = editCiNumber.text.toString().trim()
            if (ci.isBlank()) {
                Toast.makeText(this, getString(R.string.toast_ci_required),
                    Toast.LENGTH_LONG).show()
            } else if (EvidenceCrudViewModel.getFolder(ci) != null) {
                askOpenFolder(ci)
            } else {
                askCreateFolder(ci)
            }
        })
    }

    private fun askOpenFolder(ci: String) {
        AlertDialog.Builder(this)
            .setMessage(getString(R.string.home_msg_exists, ci))
            .setPositiveButton(getString(R.string.crud_yes)) { dialog, which ->
                openFolder(ci)
            }
            .setNegativeButton(getString(R.string.crud_no), null)
            .show()
    }

    private fun askCreateFolder(ci: String) {
        AlertDialog.Builder(this)
            .setMessage(getString(R.string.home_dialog_create_question, ci))
            .setPositiveButton(getString(R.string.crud_yes)) { dialog, which ->
                EvidenceCrudViewModel.createFolder(ci)
                openFolder(ci)
            }
            .setNegativeButton(getString(R.string.crud_no), null)
            .show()
    }

    private fun openFolder(ci: String) {
        val intent = Intent(this, FolderActivity::class.java)
        intent.putExtra(EXTRA_CI_NUMBER, ci)
        startActivity(intent)
    }
}
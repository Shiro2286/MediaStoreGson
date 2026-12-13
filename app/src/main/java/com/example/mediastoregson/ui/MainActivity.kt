package com.example.mediastoregson.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mediastoregson.R
import com.example.mediastoregson.data.User
import com.example.mediastoregson.data.UserRepository
import com.example.mediastoregson.databinding.ActivityMainBinding
import com.example.mediastoregson.helper.Config
import com.example.mediastoregson.viewmodel.UserViewModel
import com.example.mediastoregson.viewmodel.UserViewModelFactory
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var userAdapter: UserAdapter

    private val viewModel: UserViewModel by viewModels {
        UserViewModelFactory(UserRepository(applicationContext))
    }

    private val createDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let {
            viewModel.exportToUri(it)
            Toast.makeText(this, "Data berhasil diexport", Toast.LENGTH_SHORT).show()
        }
    }

    private val openDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            viewModel.importFromUri(it)
            Toast.makeText(this, "Data berhasil diimport", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupListeners()

        viewModel.users.observe(this) { users ->
            userAdapter.submitList(users)
        }

        viewModel.loadUsers()
    }

    private fun setupRecyclerView() {
        userAdapter = UserAdapter(
            onEdit = { user ->
                binding.etId.setText(user.id)
                binding.etName.setText(user.name)
                binding.etEmail.setText(user.email)
                binding.btnAdd.text = getString(R.string.update)
            },
            onDelete = { user ->
                if (binding.etId.text.toString() == user.id) {
                    clearInputs()
                }
                viewModel.deleteUser(user)
                Snackbar.make(binding.root, "User dihapus", Snackbar.LENGTH_LONG)
                    .setAction("Undo") {
                        viewModel.undoDelete()
                    }
                    .show()
            }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = userAdapter
        }
    }

    private fun setupListeners() {
        binding.btnAdd.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val id = binding.etId.text.toString().trim()

            if (name.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Nama dan email tidak boleh kosong", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val user = if (id.isNotEmpty()) {
                User(id = id, name = name, email = email)
            } else {
                User(name = name, email = email)
            }

            viewModel.addOrUpdate(user)
            clearInputs()
        }

        binding.btnExport.setOnClickListener {
            createDocumentLauncher.launch(Config.FILE_NAME)
        }

        binding.btnImport.setOnClickListener {
            openDocumentLauncher.launch(arrayOf("application/json", "*/*"))
        }
    }

    private fun clearInputs() {
        binding.etId.setText("")
        binding.etName.setText("")
        binding.etEmail.setText("")
        binding.btnAdd.text = getString(R.string.add)
    }
}

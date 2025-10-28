package com.dadm.softwaredirectoryapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dadm.softwaredirectoryapp.R;
import com.dadm.softwaredirectoryapp.adapter.CompanyAdapter;
import com.dadm.softwaredirectoryapp.db.CompanyDatabaseHelper;
import com.dadm.softwaredirectoryapp.model.Company;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private CompanyDatabaseHelper db;
    private RecyclerView recycler;
    private CompanyAdapter adapter;
    private List<Company> companies = new ArrayList<>();
    private EditText etSearch;
    private Spinner spinnerClass;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // layout listado

        db = new CompanyDatabaseHelper(this);

        etSearch = findViewById(R.id.etSearch);
        spinnerClass = findViewById(R.id.spinnerClassification);
        Button btnAdd = findViewById(R.id.btnAdd);
        recycler = findViewById(R.id.recyclerCompanies);

        // Spinner classification
        String[] classes = new String[] {"", "Consultoría", "Desarrollo a la medida", "Fábrica de software"};
        ArrayAdapter<String> spinAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, classes);
        spinAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerClass.setAdapter(spinAdapter);

        // Recycler
        adapter = new CompanyAdapter(companies, new CompanyAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Company company) {
                // abrir editar
                Intent i = new Intent(MainActivity.this, AddEditCompanyActivity.class);
                i.putExtra("companyId", company.getId());
                startActivity(i);
            }

            @Override
            public void onItemLongClick(Company company) {
                // mostrar confirmación y borrar si se confirma
                confirmDelete(company);
            }
        });
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        // 🔍 Filtro dinámico por texto
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadCompanies();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // 🔽 Filtro por clasificación (spinner)
        spinnerClass.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                loadCompanies();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        // ➕ Botón añadir
        btnAdd.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, AddEditCompanyActivity.class);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCompanies();
    }

    // 🔄 Carga empresas con filtros
    private void loadCompanies() {
        String nameFilter = etSearch.getText().toString().trim();
        String classFilter = (String) spinnerClass.getSelectedItem();
        if (classFilter != null && classFilter.isEmpty()) classFilter = null;

        companies = db.getAllCompanies(nameFilter, classFilter);
        adapter.setCompanies(companies);
    }

    // 🗑️ Confirmación antes de eliminar
    private void confirmDelete(Company company) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Eliminar empresa")
                .setMessage("¿Seguro que deseas eliminar " + company.getName() + "?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    int rows = db.deleteCompany(company.getId());
                    if (rows > 0)
                        Toast.makeText(MainActivity.this, "Empresa eliminada", Toast.LENGTH_SHORT).show();
                    else
                        Toast.makeText(MainActivity.this, "Error al eliminar", Toast.LENGTH_SHORT).show();
                    loadCompanies();
                })
                .setNegativeButton("No", null)
                .show();
    }
}

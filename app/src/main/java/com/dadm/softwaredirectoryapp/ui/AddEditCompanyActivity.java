package com.dadm.softwaredirectoryapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.dadm.softwaredirectoryapp.R;
import com.dadm.softwaredirectoryapp.db.CompanyDatabaseHelper;
import com.dadm.softwaredirectoryapp.model.Company;

public class AddEditCompanyActivity extends AppCompatActivity {

    private EditText etName, etUrl, etPhone, etEmail, etProducts;
    private Spinner spinnerClass;
    private Button btnSave, btnDelete;
    private CompanyDatabaseHelper db;
    private int companyId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_company);

        etName = findViewById(R.id.etName);
        etUrl = findViewById(R.id.etUrl);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etProducts = findViewById(R.id.etProducts);
        spinnerClass = findViewById(R.id.spinnerClass);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);

        String[] classes = new String[] {"Consultoría", "Desarrollo a la medida", "Fábrica de software"};
        ArrayAdapter<String> spinAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, classes);
        spinAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerClass.setAdapter(spinAdapter);

        db = new CompanyDatabaseHelper(this);

        // Si vienen extras -> editar
        companyId = getIntent().getIntExtra("companyId", -1);
        if (companyId != -1) {
            Company c = db.getCompanyById(companyId);
            if (c != null) {
                etName.setText(c.getName());
                etUrl.setText(c.getUrl());
                etPhone.setText(c.getPhone());
                etEmail.setText(c.getEmail());
                etProducts.setText(c.getProducts());
                // seleccionar clasificación
                for (int i = 0; i < classes.length; i++) {
                    if (classes[i].equals(c.getClassification())) {
                        spinnerClass.setSelection(i);
                        break;
                    }
                }
                btnDelete.setVisibility(View.VISIBLE);
            }
        }

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            if (name.isEmpty()) {
                etName.setError("Nombre requerido");
                return;
            }
            String url = etUrl.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String products = etProducts.getText().toString().trim();
            String classification = (String) spinnerClass.getSelectedItem();

            if (companyId == -1) {
                long id = db.addCompany(new Company(name, url, phone, email, products, classification));
                Toast.makeText(this, "Empresa agregada", Toast.LENGTH_SHORT).show();
            } else {
                Company c = new Company(companyId, name, url, phone, email, products, classification);
                db.updateCompany(c);
                Toast.makeText(this, "Empresa actualizada", Toast.LENGTH_SHORT).show();
            }
            finish();
        });

        btnDelete.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Eliminar")
                    .setMessage("¿Desea eliminar esta empresa?")
                    .setPositiveButton("Sí", (dialog, which) -> {
                        db.deleteCompany(companyId);
                        Toast.makeText(AddEditCompanyActivity.this, "Eliminado", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }
}

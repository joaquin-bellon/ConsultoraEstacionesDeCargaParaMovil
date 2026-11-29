package com.example.e2_bellonborjajoaquin;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    private Toolbar toolbar;
    private Button btnEstaciones;
    private Button btnMiUbicacion;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        toolbar = findViewById(R.id.Toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        btnEstaciones = findViewById(R.id.btnEstaciones);
        btnEstaciones.setOnClickListener(this::btnConsultarPuntosClick);
        btnMiUbicacion = findViewById(R.id.btnMiUbicacion);
        btnMiUbicacion.setOnClickListener(this::btnMiUbicacionClick);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_principal, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.item_inicio) {
            Toast.makeText(this, "Inicio", Toast.LENGTH_SHORT).show();
            return true;
        }else if (item.getItemId() == R.id.item_acerca) {
            Toast.makeText(this, "Acerca de", Toast.LENGTH_SHORT).show();
            return true;
        }else if (item.getItemId() == R.id.item_contacto) {
            Toast.makeText(this, "Contacto", Toast.LENGTH_SHORT).show();
            return true;
        }else if (item.getItemId() == R.id.item_salir) {
            Toast.makeText(this, "Salir", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void btnConsultarPuntosClick(View view) {
        Intent intent = new Intent(this, EstacionesActivity.class);
        startActivity(intent);
    }

    public void btnMiUbicacionClick(View view) {
        Intent intent = new Intent(this, UbicacionActivity.class);
        startActivity(intent);
    }
}

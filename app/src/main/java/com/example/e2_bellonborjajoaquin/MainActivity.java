package com.example.e2_bellonborjajoaquin;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    private Toolbar toolbar;
    private Button btnEstaciones;
    private Button btnMiUbicacion;

    private Button btnContactar;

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

        btnContactar = findViewById(R.id.btnContactar);
        btnContactar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mostrarAlertContacto();
            }
        });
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
            mostrarAlertAcercaDe();
            return true;
        }else if (item.getItemId() == R.id.item_contacto) {
            mostrarAlertContacto();
            return true;
        }else if (item.getItemId() == R.id.item_salir) {
            mostrarAlertSalir();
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

    private void mostrarAlertAcercaDe() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setIcon(android.R.drawable.ic_dialog_info);
        builder.setTitle("Acerca de Cargadores Eléctricos");
        builder.setMessage("""
                    Aplicación v1.0
                    Permite localizar puntos de recarga, consultar sus datos y ver su ubicación en el mapa.
                    """);
        builder.setPositiveButton("Aceptar", null);
        builder.show();
    }

    private void mostrarAlertSalir() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Salir");
        builder.setIcon(android.R.drawable.ic_dialog_alert);
        builder.setMessage("¿Desea salir de la aplicación?");
        builder.setPositiveButton("Sí", (dialog, which) -> finishAffinity());
        builder.setNegativeButton("No", null);
        builder.show();
    }

    private void mostrarAlertContacto() {
        View vista = getLayoutInflater().inflate(R.layout.dialog_contactos, null);
        EditText editTextNombre = vista.findViewById(R.id.editTextNombre);
        EditText editTextEmail = vista.findViewById(R.id.editTextEmail);
        EditText editTextMensaje = vista.findViewById(R.id.editTextMensaje);
        Spinner spinner = vista.findViewById(R.id.spinner);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Contacto con soporte");
        builder.setIcon(android.R.drawable.ic_dialog_email);
        builder.setView(vista);
        builder.setPositiveButton("Enviar", null);
        builder.setNegativeButton("Cancelar", null);
        AlertDialog dialog = builder.create();
        dialog.show();

        Button botonEnviar = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        botonEnviar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean valido = true;
                String nombre = editTextNombre.getText().toString().trim();
                String email = editTextEmail.getText().toString().trim();
                String mensaje = editTextMensaje.getText().toString().trim();
                String motivo = spinner.getSelectedItem().toString();
                if (nombre.isEmpty() || email.isEmpty() || mensaje.isEmpty()) {
                    if (nombre.isEmpty()) {
                        editTextNombre.setError("Introduce tu nombre");
                        valido = false;
                    }
                    if (email.isEmpty()) {
                        editTextEmail.setError("Introduce tu E-mail");
                        valido = false;
                    }
                    if (mensaje.isEmpty()) {
                        editTextMensaje.setError("Rellene el mensaje");
                        valido = false;
                    }
                    Toast.makeText(MainActivity.this, "Por favor, rellene todos los campos", Toast.LENGTH_SHORT).show();
                }

                if (valido) {
                    Toast.makeText(MainActivity.this, String.format("Gracias %s. Tu mensaje sobre '%s' ha sido enviado", nombre, motivo), Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }

            }

        });
    }

}

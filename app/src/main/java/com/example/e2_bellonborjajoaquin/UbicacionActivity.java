package com.example.e2_bellonborjajoaquin;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;

public class UbicacionActivity extends AppCompatActivity {
    private Toolbar toolbar;

    private Button btnObtenerUbi;
    private Button btnMapa;

    private double latitudActual;
    private double longitudActual;

    private TextView tvLatitud;
    private TextView tvLongitud;

    private FusedLocationProviderClient clienteUbicacion;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ubicacion);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        toolbar = findViewById(R.id.Toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        btnObtenerUbi = findViewById(R.id.btnObtenerUbi);
        btnObtenerUbi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pedirPermisos();
            }
        });

        btnMapa = findViewById(R.id.btnMapa);
        btnMapa.setEnabled(false);
        btnMapa.setOnClickListener(listenerMapa);



        latitudActual = 0.0;
        longitudActual = 0.0;

        tvLatitud = findViewById(R.id.tvLatitud);
        tvLongitud = findViewById(R.id.tvLongitud);

        clienteUbicacion = LocationServices.getFusedLocationProviderClient(this);


    }

    private View.OnClickListener listenerMapa = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            String coordenadas = latitudActual + "," + longitudActual;
            Uri ubicacion = Uri.parse("geo:0,0?q=" + coordenadas);
            Intent intent = new Intent(Intent.ACTION_VIEW, ubicacion);

            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(UbicacionActivity.this, "No se puede abrir el mapa", Toast.LENGTH_SHORT).show();
            }
        }
    };

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_principal, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.item_inicio) {
            finish();
            return true;
        } else if (item.getItemId() == R.id.item_acerca) {
            mostrarAlertAcercaDe();
            return true;
        } else if (item.getItemId() == R.id.item_contacto) {
            mostrarAlertContacto();
            return true;
        } else if (item.getItemId() == R.id.item_salir) {
            mostrarAlertSalir();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }


    public void pedirPermisos() {
        if ((ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED)
                && (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED)) {
            obtenerUbicacion();
        } else {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, 1);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) {
            if ((ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED)
            && (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED)) {
                obtenerUbicacion();
            } else {
                Toast.makeText(this, "Permisos denegados", Toast.LENGTH_SHORT).show();
            }

        } else {
            if ((ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED)
                    && (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED)) {
                obtenerUbicacion();
            } else {
                Toast.makeText(this, "Permisos denegados", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void obtenerUbicacion() {
        Toast.makeText(this, "Obteniendo ubicación actual...", Toast.LENGTH_SHORT).show();
        try {
            clienteUbicacion.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnSuccessListener(new OnSuccessListener<Location>() {
                        @Override
                        public void onSuccess(Location location) {
                            if (location != null) {
                                mostrarUbicacion(location);
                                Toast.makeText(UbicacionActivity.this, "Ubicación obtenida", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(UbicacionActivity.this, "No se ha podido recuperar la ubicación", Toast.LENGTH_SHORT).show();

                            }
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Toast.makeText(UbicacionActivity.this, "Error al obtener la ubicación", Toast.LENGTH_SHORT).show();
                        }
                    });
        } catch (SecurityException e) {
            Toast.makeText(this, "No se ha podido obtener la ubicación", Toast.LENGTH_SHORT).show();
        }
    }

    private void mostrarUbicacion(Location location) {
        latitudActual = location.getLatitude();
        longitudActual = location.getLongitude();
        tvLatitud.setText(String.valueOf(latitudActual));
        tvLongitud.setText(String.valueOf(longitudActual));
        btnMapa.setEnabled(true);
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
                    Toast.makeText(UbicacionActivity.this, "Por favor, rellene todos los campos", Toast.LENGTH_SHORT).show();
                }

                if (valido) {
                    Toast.makeText(UbicacionActivity.this, String.format("Gracias %s. Tu mensaje sobre '%s' ha sido enviado", nombre, motivo), Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }

            }

        });
    }

}


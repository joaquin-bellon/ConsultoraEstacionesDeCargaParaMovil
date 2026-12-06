package com.example.e2_bellonborjajoaquin;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.TreeSet;

public class EstacionesActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private Button btnConsultarPuntos;
    private Spinner spinnerPotencias;
    private RequestQueue cola;
    private TextInputEditText TIOperador;

    private ArrayList<Cargador> cargadoresLista = new ArrayList<>();
    private ArrayList<Cargador> cargadoresTotales = new ArrayList<>();
    private CargadorAdaptador adaptadorLista;

    private ArrayList<String> opcionesPotencias = new ArrayList<>();
    private ArrayList<Double> potenciasOrdenadas = new ArrayList<>();
    private ArrayAdapter<String> adaptadorSpinner;
    private ListView lista;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_estaciones);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        toolbar = findViewById(R.id.Toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        TIOperador = findViewById(R.id.TIOperador);
        spinnerPotencias = findViewById(R.id.spinnerPotencia);

        opcionesPotencias.add("Todas las potencias");
        adaptadorSpinner = new ArrayAdapter<>(this, R.layout.item_spinner_bolt, R.id.tvPotencias, opcionesPotencias);
        adaptadorSpinner.setDropDownViewResource(R.layout.item_spinner_bolt);
        spinnerPotencias.setAdapter(adaptadorSpinner);

        adaptadorLista = new CargadorAdaptador(this, cargadoresLista);
        lista = findViewById(R.id.Lista);
        lista.setAdapter(adaptadorLista);

        lista.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                mostrarAlertCargador(cargadoresLista.get(position));
            }
        });

        spinnerPotencias.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                aplicarFiltros();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        TIOperador.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                aplicarFiltros();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        cola = Volley.newRequestQueue(this);

        btnConsultarPuntos = findViewById(R.id.btnConsultarPuntos);
        btnConsultarPuntos.setOnClickListener(v -> consultarEstaciones());
    }

    private void consultarEstaciones() {
        String url = "https://raw.githubusercontent.com/ymorenog/datos-cargadores/refs/heads/main/estaciones_recarga.json";

        JsonArrayRequest peticion = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray respuesta) {
                        cargadoresTotales.clear();

                        for (int i = 0; i < respuesta.length(); i++) {
                            try {
                                JSONObject objeto = respuesta.getJSONObject(i);

                                int id = objeto.getInt("id");
                                String nombre = objeto.isNull("nombre") ? "Sin nombre" : objeto.getString("nombre");
                                String operador = objeto.isNull("operador") ? "Operador desconocido" : objeto.getString("operador");
                                double latitud = objeto.getDouble("latitud");
                                double longitud = objeto.getDouble("longitud");
                                Double potencia = objeto.isNull("potencia_kw") ? null : objeto.getDouble("potencia_kw");

                                ArrayList<String> conectores = new ArrayList<>();
                                if (!objeto.isNull("conectores")) {
                                    JSONArray arrayConectores = objeto.getJSONArray("conectores");
                                    for (int j = 0; j < arrayConectores.length(); j++) {
                                        conectores.add(arrayConectores.getString(j));
                                    }
                                }

                                cargadoresTotales.add(new Cargador(id, nombre, operador, latitud, longitud, potencia, conectores));
                            } catch (JSONException e) {
                                Toast.makeText(EstacionesActivity.this, "Error al leer una estación", Toast.LENGTH_SHORT).show();
                            }
                        }

                        cargarPotencias();
                        TIOperador.setText("");
                        spinnerPotencias.setSelection(0);
                        aplicarFiltros();
                        Toast.makeText(EstacionesActivity.this, "Estaciones cargadas: " + cargadoresTotales.size(), Toast.LENGTH_SHORT).show();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(EstacionesActivity.this, "No se han podido obtener los datos. Comprueba tu conexión.", Toast.LENGTH_LONG).show();
                    }
                }
        );

        cola.add(peticion);
    }

    private void cargarPotencias() {
        TreeSet<Double> potencias = new TreeSet<>();
        for (Cargador cargador : cargadoresTotales) {
            if (cargador.getPotenciaKw() != null) {
                potencias.add(cargador.getPotenciaKw());
            }
        }

        opcionesPotencias.clear();
        potenciasOrdenadas.clear();
        opcionesPotencias.add("Todas las potencias");
        for (Double potencia : potencias) {
            potenciasOrdenadas.add(potencia);
            opcionesPotencias.add(String.format("%.0f kW", potencia));
        }
        adaptadorSpinner.notifyDataSetChanged();
    }

    private void aplicarFiltros() {
        String busqueda = "";
        if (TIOperador.getText() != null) {
            busqueda = TIOperador.getText().toString().trim().toLowerCase();
        }

        int posicion = spinnerPotencias.getSelectedItemPosition();
        Double potenciaElegida;
        if (posicion > 0) {
            potenciaElegida = potenciasOrdenadas.get(posicion - 1);
        } else {
            potenciaElegida = null;
        }

        cargadoresLista.clear();
        for (Cargador cargador : cargadoresTotales) {
            boolean cumpleOperador = busqueda.isEmpty() || cargador.getOperador().toLowerCase().contains(busqueda);
            boolean cumplePotencia = potenciaElegida == null
                    || (cargador.getPotenciaKw() != null && cargador.getPotenciaKw().equals(potenciaElegida));

            if (cumpleOperador && cumplePotencia) {
                cargadoresLista.add(cargador);
            }
        }
        adaptadorLista.notifyDataSetChanged();
    }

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
                    Toast.makeText(EstacionesActivity.this, "Por favor, rellene todos los campos", Toast.LENGTH_SHORT).show();
                }

                if (valido) {
                    Toast.makeText(EstacionesActivity.this, String.format("Gracias %s. Tu mensaje sobre '%s' ha sido enviado", nombre, motivo), Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }
            }
        });
    }


    public void mostrarAlertCargador(Cargador cargador) {
        View vista = getLayoutInflater().inflate(R.layout.dialog_cargador, null);
        TextView tvNombreCargador = vista.findViewById(R.id.tvNombreCargador);
        TextView tvOperador = vista.findViewById(R.id.tvOperador);
        TextView tvPotencia = vista.findViewById(R.id.tvPotencia);
        TextView tvConectores = vista.findViewById(R.id.tvConectores);

        tvNombreCargador.setText(cargador.getNombre());
        tvOperador.setText(cargador.getOperador());

        if (cargador.getPotenciaKw() != null) {
            tvPotencia.setText(String.format("%.0f kW", cargador.getPotenciaKw()));
        } else {
            tvPotencia.setText("Potencia no disponible");
        }

        if (cargador.getConectores() != null && !cargador.getConectores().isEmpty()) {
            tvConectores.setText(String.join(", ", cargador.getConectores()));
        } else {
            tvConectores.setText("No disponible");
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(vista);
        builder.setPositiveButton("Ver en el mapa", (dialog, which) -> {
            String coordenadas = cargador.getLatitud() + "," + cargador.getLongitud();
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + coordenadas));
            try {
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(EstacionesActivity.this, "No se puede abrir el mapa", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cerrar", null);
        builder.show();
    }
}
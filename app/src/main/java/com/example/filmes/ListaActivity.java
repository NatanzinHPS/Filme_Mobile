package com.example.filmes;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class ListaActivity extends AppCompatActivity {

    Spinner spinnerFiltro, spinnerOrdem;
    CheckBox checkFiltroCinema;
    ListView listViewFilmes;

    BancoHelper          bancoHelper;
    ArrayAdapter<String> adapter;
    ArrayList<String> listaFilmes;
    ArrayList<Integer>   listaIds;

    String[] filtros = {"Todos", "Ação", "Drama", "Comédia", "Ficção", "Terror", "Documentário"};
    String[] ordens  = {"Sem ordenação", "Nota", "Ano"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista);
        setTitle("Filmes Cadastrados");

        try {
            spinnerFiltro     = findViewById(R.id.spinnerFiltro);
            spinnerOrdem      = findViewById(R.id.spinnerOrdem);
            checkFiltroCinema = findViewById(R.id.checkFiltroCinema);
            listViewFilmes    = findViewById(R.id.listViewFilmes);

            bancoHelper = new BancoHelper(this);

            spinnerFiltro.setAdapter(new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_dropdown_item, filtros));

            spinnerOrdem.setAdapter(new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_dropdown_item, ordens));

            carregarFilmes();

            AdapterView.OnItemSelectedListener recarregar =
                    new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> p,
                                                   android.view.View v, int pos, long id) {
                            carregarFilmes();
                        }
                        @Override
                        public void onNothingSelected(AdapterView<?> p) { }
                    };

            spinnerFiltro.setOnItemSelectedListener(recarregar);
            spinnerOrdem.setOnItemSelectedListener(recarregar);
            checkFiltroCinema.setOnCheckedChangeListener(
                    (btn, checked) -> carregarFilmes());

            listViewFilmes.setOnItemClickListener((parent, view, position, id) -> {
                int idFilme = listaIds.get(position);
                Intent intent = new Intent(this, MainActivity.class);
                intent.putExtra("id", idFilme);
                startActivity(intent);
            });

            listViewFilmes.setOnItemLongClickListener((parent, view, position, id) -> {
                int idFilme = listaIds.get(position);
                new android.app.AlertDialog.Builder(this)
                        .setTitle("Excluir filme")
                        .setMessage("Deseja excluir \"" +
                                listaFilmes.get(position).split(" \\| ")[0] + "\"?")
                        .setPositiveButton("Excluir", (dialog, w) -> {
                            bancoHelper.excluirFilme(idFilme);
                            Toast.makeText(this, "Filme excluído!",
                                    Toast.LENGTH_SHORT).show();
                            carregarFilmes();
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
                return true;
            });

        } catch (Exception e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarFilmes();
    }

    private void carregarFilmes() {
        String  genero    = spinnerFiltro.getSelectedItem().toString();
        boolean soCinema  = checkFiltroCinema.isChecked();
        String  ordem     = spinnerOrdem.getSelectedItem().toString();

        Cursor cursor = bancoHelper.buscarFilmes(genero, soCinema, ordem);

        listaFilmes = new ArrayList<>();
        listaIds    = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                int    id     = cursor.getInt(0);
                String titulo = cursor.getString(1);
                int    ano    = cursor.getInt(3);
                float  nota   = cursor.getFloat(4);
                String gen    = cursor.getString(5);
                int    cinema = cursor.getInt(6);

                String tag = cinema == 1 ? " Visto no cinema" : "";
                listaFilmes.add(titulo + " | " + ano +
                        " | " + nota + " | " + gen + tag);
                listaIds.add(id);
            } while (cursor.moveToNext());
        }

        cursor.close();

        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, listaFilmes);
        listViewFilmes.setAdapter(adapter);
    }
}

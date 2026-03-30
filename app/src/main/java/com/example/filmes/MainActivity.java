package com.example.filmes;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    EditText  edtTitulo, edtDiretor, edtAno;
    RatingBar ratingBar;
    Spinner   spinnerGenero;
    CheckBox  checkCinema;
    Button    btnSalvar, btnIrParaLista;

    BancoHelper bancoHelper;

    int idEmEdicao = -1;

    String[] generos = {"Ação", "Drama", "Comédia", "Ficção", "Terror", "Documentário"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        try {
            edtTitulo     = findViewById(R.id.edtTitulo);
            edtDiretor    = findViewById(R.id.edtDiretor);
            edtAno        = findViewById(R.id.edtAno);
            ratingBar     = findViewById(R.id.ratingBar);
            spinnerGenero = findViewById(R.id.spinnerGenero);
            checkCinema   = findViewById(R.id.checkCinema);
            btnSalvar     = findViewById(R.id.btnSalvar);
            btnIrParaLista = findViewById(R.id.btnIrParaLista);

            bancoHelper = new BancoHelper(this);

            spinnerGenero.setAdapter(new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_dropdown_item, generos));
            Intent intent = getIntent();
            if (intent.hasExtra("id")) {
                idEmEdicao = intent.getIntExtra("id", -1);
                carregarDadosParaEdicao(idEmEdicao);
                btnSalvar.setText("Atualizar");
                setTitle("Editar Filme");
            } else {
                setTitle("Cadastrar Filme");
            }

            btnSalvar.setOnClickListener(v -> {
                String titulo  = edtTitulo.getText().toString();
                String diretor = edtDiretor.getText().toString();
                String anoStr  = edtAno.getText().toString();
                float  nota    = ratingBar.getRating();
                String genero  = spinnerGenero.getSelectedItem().toString();
                boolean cinema = checkCinema.isChecked();

                if (!titulo.isEmpty() && !anoStr.isEmpty()) {
                    int ano = Integer.parseInt(anoStr);

                    if (idEmEdicao == -1) {
                        long res = bancoHelper.inserirFilme(titulo, diretor,
                                ano, nota, genero, cinema);
                        if (res != -1) {
                            Toast.makeText(this, "Filme salvo!",
                                    Toast.LENGTH_SHORT).show();
                            limparCampos();
                        } else {
                            Toast.makeText(this, "Erro ao salvar!",
                                    Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        int res = bancoHelper.atualizarFilme(idEmEdicao, titulo,
                                diretor, ano, nota, genero, cinema);
                        if (res > 0) {
                            Toast.makeText(this, "Filme atualizado!",
                                    Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(this, "Erro ao atualizar!",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                } else {
                    Toast.makeText(this, "Preencha título e ano!",
                            Toast.LENGTH_SHORT).show();
                }
            });

            btnIrParaLista.setOnClickListener(v -> {
                Intent i = new Intent(this, ListaActivity.class);
                startActivity(i);
            });

        } catch (Exception e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void carregarDadosParaEdicao(int id) {
        Cursor cursor = bancoHelper.buscarPorId(id);
        if (cursor.moveToFirst()) {
            edtTitulo.setText(cursor.getString(1));
            edtDiretor.setText(cursor.getString(2));
            edtAno.setText(String.valueOf(cursor.getInt(3)));
            ratingBar.setRating(cursor.getFloat(4));
            checkCinema.setChecked(cursor.getInt(6) == 1);

            String genero = cursor.getString(5);
            ArrayAdapter<String> adapter =
                    (ArrayAdapter<String>) spinnerGenero.getAdapter();
            int pos = adapter.getPosition(genero);
            spinnerGenero.setSelection(pos);
        }
        cursor.close();
    }
    private void limparCampos() {
        edtTitulo.setText("");
        edtDiretor.setText("");
        edtAno.setText("");
        ratingBar.setRating(0);
        checkCinema.setChecked(false);
    }
}
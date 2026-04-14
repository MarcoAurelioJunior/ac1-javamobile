package com.example.filmesac1;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity2 extends AppCompatActivity {

    EditText edtTitulo, edtDisciplina, edtData, edtDescricao;
    Spinner spinnerPrioridade;
    CheckBox chkConcluida;
    Button btnSalvar;
    BancoHelper databaseHelper;

    int idEdicao = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        edtTitulo        = findViewById(R.id.txtTitulo);
        edtDisciplina    = findViewById(R.id.txtDisciplina);
        edtData          = findViewById(R.id.txtData);
        edtDescricao     = findViewById(R.id.txtDescricao);
        spinnerPrioridade = findViewById(R.id.spinnerPrioridade);
        chkConcluida     = findViewById(R.id.chkConcluida);
        btnSalvar        = findViewById(R.id.btnSalvar);

        databaseHelper = new BancoHelper(this);

        String[] prioridades = {"Baixa", "Média", "Alta"};
        ArrayAdapter<String> adapterSpinner = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, prioridades);
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPrioridade.setAdapter(adapterSpinner);

        if (getIntent().hasExtra("id")) {
            idEdicao = getIntent().getIntExtra("id", -1);
            carregarDadosParaEdicao();
            btnSalvar.setText("Atualizar");
        }

        btnSalvar.setOnClickListener(v -> {
            salvarOuAtualizar();
        });
    }

    public void carregarDadosParaEdicao() {
        Cursor cursor = databaseHelper.listarTarefas();

        if (cursor.moveToFirst()) {
            do {
                if (cursor.getInt(0) == idEdicao) {
                    edtTitulo.setText(cursor.getString(1));
                    edtDisciplina.setText(cursor.getString(2));
                    edtData.setText(cursor.getString(3));
                    edtDescricao.setText(cursor.getString(5));

                    String prioridade = cursor.getString(4);
                    String[] prioridades = {"Baixa", "Média", "Alta"};
                    for (int i = 0; i < prioridades.length; i++) {
                        if (prioridades[i].equals(prioridade)) {
                            spinnerPrioridade.setSelection(i);
                        }
                    }

                    if (cursor.getString(6).equals("Sim")) {
                        chkConcluida.setChecked(true);
                    }

                    break;
                }
            } while (cursor.moveToNext());
        }
    }

    public void salvarOuAtualizar() {
        String titulo     = edtTitulo.getText().toString();
        String disciplina = edtDisciplina.getText().toString();
        String data       = edtData.getText().toString();
        String prioridade = spinnerPrioridade.getSelectedItem().toString();
        String descricao  = edtDescricao.getText().toString();
        String concluida  = chkConcluida.isChecked() ? "Sim" : "Não";

        if (titulo.isEmpty()) {
            Toast.makeText(this, "O título não pode estar vazio!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (disciplina.isEmpty()) {
            Toast.makeText(this, "A disciplina não pode estar vazia!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (data.isEmpty()) {
            Toast.makeText(this, "A data de entrega não pode estar vazia!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (idEdicao == -1) {
            long resultado = databaseHelper.inserirTarefa(titulo, disciplina, data, prioridade, descricao, concluida);
            if (resultado != -1) {
                Toast.makeText(this, "Tarefa salva!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Erro ao salvar no banco!", Toast.LENGTH_SHORT).show();
                return;
            }
        } else {
            int resultado = databaseHelper.atualizarTarefa(idEdicao, titulo, disciplina, data, prioridade, descricao, concluida);
            if (resultado > 0) {
                Toast.makeText(this, "Tarefa atualizada!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Erro ao atualizar!", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        finish();
    }
}

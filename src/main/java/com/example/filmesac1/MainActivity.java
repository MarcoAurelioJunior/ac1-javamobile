package com.example.filmesac1;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    Button btnIncluir;
    ListView lstTarefas;
    BancoHelper dataBaseHelper;
    ArrayAdapter<String> adapter;
    ArrayList<String> listaTarefas;
    ArrayList<Integer> listaIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnIncluir = findViewById(R.id.btnIncluir);
        lstTarefas = findViewById(R.id.lstTarefas);
        dataBaseHelper = new BancoHelper(this);

        btnIncluir.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MainActivity2.class);
            startActivity(intent);
        });

        lstTarefas.setOnItemClickListener((parent, view, position, id) -> {
            int idTarefa = listaIds.get(position);
            Intent intent = new Intent(MainActivity.this, MainActivity2.class);
            intent.putExtra("id", idTarefa); // manda o id para a próxima tela
            startActivity(intent);
        });

        lstTarefas.setOnItemLongClickListener((parent, view, position, id) -> {
            int idTarefa = listaIds.get(position);
            dataBaseHelper.excluirTarefa(idTarefa);
            Toast.makeText(this, "Tarefa excluída!", Toast.LENGTH_SHORT).show();
            carregarTarefas();
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarTarefas();
    }

    public void carregarTarefas() {
        Cursor cursor = dataBaseHelper.listarTarefas();
        listaTarefas = new ArrayList<>();
        listaIds = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                int id           = cursor.getInt(0);
                String titulo    = cursor.getString(1);
                String disciplina = cursor.getString(2);
                String data      = cursor.getString(3);
                String prioridade = cursor.getString(4);
                String concluida = cursor.getString(6);

                String linha = titulo + " - " + disciplina + " | " + data + " | " + prioridade + " | " + concluida;
                listaTarefas.add(linha);
                listaIds.add(id);

            } while (cursor.moveToNext());
        }

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaTarefas);
        lstTarefas.setAdapter(adapter);
    }
}

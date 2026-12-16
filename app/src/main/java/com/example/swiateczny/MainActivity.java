package com.example.swiateczny;


import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private final String[] lokalizacje = {
            "Las",
            "Zamarznięte Jezioro",
            "Chata Elfów",
            "Wzgórze Reniferów",
            "Lodowa Jaskinia",
            "Poczta w Rovaniemi",
            "Warsztat Zabawek",
            "Śnieżna Polana",
            "Góra Korvatunturi",
            "Zorza Polarna"
    };

    private TextView tvInfo, tvWynik;
    private Spinner spMiejsce;
    private Button btnSzukaj, btnNowa;

    private final Random random = new Random();
    private final Set<Integer> sprawdzone = new HashSet<>();
    private final Set<Integer> zaspy = new HashSet<>();

    private int mikolajIdx;
    private int proby;
    private int energia;
    private boolean koniec;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvInfo = findViewById(R.id.tvInfo);
        tvWynik = findViewById(R.id.tvWynik);
        spMiejsce = findViewById(R.id.spMiejsce);
        btnSzukaj = findViewById(R.id.btnSzukaj);
        btnNowa = findViewById(R.id.btnNowa);

        String[] opcje = new String[lokalizacje.length];
        for (int i = 0; i < lokalizacje.length; i++) {
            opcje[i] = (i + 1) + ". " + lokalizacje[i];
        }
        spMiejsce.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, opcje));

        btnSzukaj.setOnClickListener(v -> szukaj());
        btnNowa.setOnClickListener(v -> nowaGra());

        nowaGra();
    }

    private void nowaGra() {
        proby = 0;
        energia = 100;
        koniec = false;
        sprawdzone.clear();
        zaspy.clear();

        mikolajIdx = random.nextInt(lokalizacje.length);
        while (zaspy.size() < 2) {
            int z = random.nextInt(lokalizacje.length);
            if (z != mikolajIdx) {
                zaspy.add(z);
            }
        }

        btnSzukaj.setEnabled(true);
        tvWynik.setText("Nowa gra rozpoczęta!");
        odswiezInfo();
    }

    private void szukaj() {
        if (koniec) return;

        int idx = spMiejsce.getSelectedItemPosition();
        if (sprawdzone.contains(idx)) {
            tvWynik.append("\nTo miejsce było już sprawdzane! Wybierz inne.");
            return;
        }

        sprawdzone.add(idx);
        proby++;
        energia -= 20;

        boolean jestZaspa = zaspy.contains(idx);
        if (jestZaspa && idx != mikolajIdx) {
            energia -= 15;
        }
        if (energia < 0) energia = 0;

        StringBuilder msg = new StringBuilder();
        msg.append("\nPróba ").append(proby).append("/5: ").append(lokalizacje[idx]);

        if (idx == mikolajIdx) {
            msg.append("\nSukces! Znalazłeś Mikołaja w ").append(proby).append(". próbie!");
            koniec = true;
            btnSzukaj.setEnabled(false);
        } else {
            msg.append(jestZaspa ? "\nZaspa śnieżna!" : "\nPusto.");

            if (Math.abs(idx - mikolajIdx) <= 2) {
                msg.append("\nSłychać dzwoneczki sań bardzo blisko!");
            } else {
                msg.append("\nWszędzie tylko cisza i śnieg.");
            }

            if (proby >= 5 || energia <= 0) {
                msg.append("\nPorażka! Mikołaj był w: ").append(lokalizacje[mikolajIdx]);
                koniec = true;
                btnSzukaj.setEnabled(false);
            }
        }

        tvWynik.append(msg.toString());
        odswiezInfo();
    }

    private void odswiezInfo() {
        tvInfo.setText("Próby: " + proby + "/5 | Energia: " + energia);
    }
}
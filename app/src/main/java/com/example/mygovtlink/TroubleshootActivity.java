package com.example.mygovtlink;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import java.util.ArrayList;
import java.util.List;

public class TroubleshootActivity extends AppCompatActivity {

    private SearchView searchView;
    private MaterialCardView cardResult;
    private TextView tvSolutionTitle, tvCauses, tvSteps;
    private LinearLayout layoutNoResult;
    private MaterialButton btnComplaintLink;
    private List<TroubleshootItem> knowledgeBase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_troubleshoot);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        searchView = findViewById(R.id.searchView);
        cardResult = findViewById(R.id.cardResult);
        tvSolutionTitle = findViewById(R.id.tvSolutionTitle);
        tvCauses = findViewById(R.id.tvCauses);
        tvSteps = findViewById(R.id.tvSteps);
        layoutNoResult = findViewById(R.id.layoutNoResult);
        btnComplaintLink = findViewById(R.id.btnComplaintLink);

        initKnowledgeBase();

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                performSearch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.isEmpty()) {
                    cardResult.setVisibility(View.GONE);
                    layoutNoResult.setVisibility(View.VISIBLE);
                    btnComplaintLink.setVisibility(View.GONE);
                } else {
                    performSearch(newText);
                }
                return true;
            }
        });

        btnComplaintLink.setOnClickListener(v -> {
            Intent intent = new Intent(TroubleshootActivity.this, ComplaintActivity.class);
            intent.putExtra("emergency_type", searchView.getQuery().toString());
            startActivity(intent);
        });
    }

    private void initKnowledgeBase() {
        knowledgeBase = new ArrayList<>();
        
        knowledgeBase.add(new TroubleshootItem("Fan Not Working", 
            "fan, ceiling, slow, rotate",
            "• MCB switch tripped\n• Capacitor failure\n• Loose wiring in regulator\n• Jammed motor bearings",
            "1. Check the main distribution board for any tripped switches.\n" +
            "2. If the fan hums but doesn't move, try a push. If it starts, the capacitor needs replacement.\n" +
            "3. Ensure the regulator is not in 'Off' position.\n" +
            "4. Avoid using the fan if there is a burning smell."));

        knowledgeBase.add(new TroubleshootItem("No Power / Power Cut", 
            "electricity, power, light, current, cut",
            "• Local grid failure\n• Main MCB trip\n• Outstanding bill payment\n• Phase fault in transformer",
            "1. Check if neighbors also have no power to confirm area cut.\n" +
            "2. Check your home's main MCB or ELCB switch.\n" +
            "3. Verify if any high-load appliance caused a short circuit.\n" +
            "4. If isolated, contact your local electrician first."));

        knowledgeBase.add(new TroubleshootItem("Water Leakage", 
            "water, leak, pipe, burst, tap",
            "• Rusted pipe joints\n• High pressure burst\n• Worn out tap washer\n• External damage by construction",
            "1. Locate and close the main supply valve to stop wastage.\n" +
            "2. Use waterproof tape for temporary small leaks.\n" +
            "3. If leak is in the wall, avoid using electrical switches nearby.\n" +
            "4. Check for cracks in the overhead tank."));

        knowledgeBase.add(new TroubleshootItem("Street Light Issues", 
            "light, street, dark, bulb, pole",
            "• Blown bulb\n• Timer sensor fault\n• Wire cut by birds/trees\n• Short circuit in pole",
            "1. Note the pole number printed on the light post.\n" +
            "2. Check if the entire street is dark or just one pole.\n" +
            "3. If flickering, it indicates a loose connection or dying bulb."));
    }

    private void performSearch(String query) {
        String input = query.toLowerCase().trim();
        TroubleshootItem bestMatch = null;

        for (TroubleshootItem item : knowledgeBase) {
            if (item.title.toLowerCase().contains(input) || item.keywords.contains(input)) {
                bestMatch = item;
                break;
            }
        }

        if (bestMatch != null) {
            tvSolutionTitle.setText(bestMatch.title);
            tvCauses.setText(bestMatch.causes);
            tvSteps.setText(bestMatch.solution);
            cardResult.setVisibility(View.VISIBLE);
            layoutNoResult.setVisibility(View.GONE);
            btnComplaintLink.setVisibility(View.VISIBLE);
        } else {
            cardResult.setVisibility(View.GONE);
            layoutNoResult.setVisibility(View.VISIBLE);
            btnComplaintLink.setVisibility(View.VISIBLE);
        }
    }

    private static class TroubleshootItem {
        String title;
        String keywords;
        String causes;
        String solution;

        TroubleshootItem(String title, String keywords, String causes, String solution) {
            this.title = title;
            this.keywords = keywords;
            this.causes = causes;
            this.solution = solution;
        }
    }
}

package ir.gict.payeshapp.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.TextView;

import ir.gict.payeshapp.adapters.NeighborRecyclerAdapter;
import ir.gict.payeshapp.R;


public class NeighborsActivity extends AppCompatActivity {
    TextView tv;
    NeighborRecyclerAdapter neighborsRecyclerAdapter;
    RecyclerView neighborsRecyclerView ;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_neighbors);

        neighborsRecyclerView = findViewById(R.id.neighborsRecyclerView);

        neighborsRecyclerAdapter = new NeighborRecyclerAdapter(this, R.layout.neighbor_cells_items );
        neighborsRecyclerView.setLayoutManager(new GridLayoutManager(this , 1));
        neighborsRecyclerView.setAdapter(neighborsRecyclerAdapter);
    }
}
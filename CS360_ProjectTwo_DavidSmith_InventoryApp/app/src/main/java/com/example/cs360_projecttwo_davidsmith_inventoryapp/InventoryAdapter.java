package com.example.cs360_projecttwo_davidsmith_inventoryapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.InventoryViewHolder> {

    private List<InventoryItem> inventoryList;

    // Constructor to pass in the data
    public InventoryAdapter(List<InventoryItem> inventoryList) {
        this.inventoryList = inventoryList;
    }

    @NonNull
    @Override
    public InventoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate our custom row layout
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_inventory_row, parent, false);
        return new InventoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InventoryViewHolder holder, int position) {
        // Algorithm to map the specific data object to the UI components
        InventoryItem currentItem = inventoryList.get(position);

        holder.textItemId.setText("ID: " + currentItem.getId());
        holder.textItemName.setText(currentItem.getName());
        holder.textItemQty.setText("Qty: " + currentItem.getQuantity());
    }

    @Override
    public int getItemCount() {
        return inventoryList.size();
    }

    // Inner class to hold the view references
    public static class InventoryViewHolder extends RecyclerView.ViewHolder {
        public TextView textItemId;
        public TextView textItemName;
        public TextView textItemQty;

        public InventoryViewHolder(@NonNull View itemView) {
            super(itemView);
            textItemId = itemView.findViewById(R.id.textItemId);
            textItemName = itemView.findViewById(R.id.textItemName);
            textItemQty = itemView.findViewById(R.id.textItemQty);
        }
    }
}
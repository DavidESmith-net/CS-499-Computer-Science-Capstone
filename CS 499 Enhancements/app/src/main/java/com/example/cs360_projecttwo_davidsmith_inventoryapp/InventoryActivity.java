package com.example.cs360_projecttwo_davidsmith_inventoryapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class InventoryActivity extends AppCompatActivity {

    DatabaseHelper myDb;
    EditText editId, editName, editQty;
    Button btnAdd, btnUpdate, btnDelete;

    // Modern RecyclerView variables
    RecyclerView recyclerView;
    ArrayList<InventoryItem> inventoryList;
    InventoryAdapter customAdapter;

    private static final int SMS_PERMISSION_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        myDb = new DatabaseHelper(this);

        // Map UI Elements
        editId = findViewById(R.id.itemIdInput);
        editName = findViewById(R.id.itemNameInput);
        editQty = findViewById(R.id.itemQtyInput);
        btnAdd = findViewById(R.id.addBtn);
        btnUpdate = findViewById(R.id.updateBtn);
        btnDelete = findViewById(R.id.deleteBtn);

        // Setup RecyclerView
        recyclerView = findViewById(R.id.recyclerViewInventory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        inventoryList = new ArrayList<>();
        customAdapter = new InventoryAdapter(inventoryList);
        recyclerView.setAdapter(customAdapter);

        // Load initial data into the RecyclerView
        loadGridData();

        // CREATE: Add new item
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = editName.getText().toString();
                String qtyStr = editQty.getText().toString();

                if (name.isEmpty() || qtyStr.isEmpty()) {
                    Toast.makeText(InventoryActivity.this, "Please enter Name and Quantity", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean isInserted = myDb.insertItem(name, Integer.parseInt(qtyStr));
                if (isInserted) {
                    Toast.makeText(InventoryActivity.this, "Item Added", Toast.LENGTH_SHORT).show();
                    loadGridData(); // Refresh the list
                } else {
                    Toast.makeText(InventoryActivity.this, "Error Adding Item", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // UPDATE: Change quantity based on ID
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String idStr = editId.getText().toString();
                String qtyStr = editQty.getText().toString();

                if (idStr.isEmpty() || qtyStr.isEmpty()) {
                    Toast.makeText(InventoryActivity.this, "Please enter ID and new Quantity", Toast.LENGTH_SHORT).show();
                    return;
                }

                int newQty = Integer.parseInt(qtyStr);
                boolean isUpdated = myDb.updateItemQuantity(Integer.parseInt(idStr), newQty);

                if (isUpdated) {
                    Toast.makeText(InventoryActivity.this, "Quantity Updated", Toast.LENGTH_SHORT).show();
                    loadGridData(); // Refresh the list

                    // SMS TRIGGER: If stock falls to 5 or lower, check permissions and send alert
                    if (newQty <= 5) {
                        checkPermissionAndSendSms(idStr, newQty);
                    }

                } else {
                    Toast.makeText(InventoryActivity.this, "Error Updating (Check ID)", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // DELETE: Remove item based on ID
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String idStr = editId.getText().toString();

                if (idStr.isEmpty()) {
                    Toast.makeText(InventoryActivity.this, "Please enter ID to delete", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean isDeleted = myDb.deleteItem(Integer.parseInt(idStr));
                if (isDeleted) {
                    Toast.makeText(InventoryActivity.this, "Item Deleted", Toast.LENGTH_SHORT).show();
                    loadGridData(); // Refresh the list
                } else {
                    Toast.makeText(InventoryActivity.this, "Error Deleting (Check ID)", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // READ: Fetch data from DB and update the RecyclerView
    private void loadGridData() {
        inventoryList.clear();
        Cursor res = myDb.getAllItems();

        if (res.getCount() == 0) {
        } else {
            while (res.moveToNext()) {
                // Parse the database cursor into InventoryItem objects
                int id = Integer.parseInt(res.getString(0));
                String name = res.getString(1);
                int qty = Integer.parseInt(res.getString(2));

                inventoryList.add(new InventoryItem(id, name, qty));
            }
        }
        customAdapter.notifyDataSetChanged();
    }

    // ==========================================
    // SMS PERMISSION & SENDING LOGIC
    // ==========================================

    private void checkPermissionAndSendSms(String itemId, int qty) {
        // Check if permission is already granted
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
            sendSmsAlert(itemId, qty);
        } else {
            // Request permission
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.SEND_SMS}, SMS_PERMISSION_CODE);
        }
    }

    private void sendSmsAlert(String itemId, int qty) {
        try {
            SmsManager smsManager = SmsManager.getDefault();
            // 5554 is standard emulator testing number
            String message = "Alert: Item ID " + itemId + " has dropped to a low inventory count of " + qty;
            smsManager.sendTextMessage("5554", null, message, null, null);
            Toast.makeText(this, "Low Inventory SMS Sent!", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Failed to send SMS. Check settings.", Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    // This method fires automatically when the user clicks "Allow" or "Deny" on the popup
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // User granted permission
                Toast.makeText(this, "SMS Permission Granted! Try updating again.", Toast.LENGTH_SHORT).show();
            } else {
                // User denied permission (App continues to function normally per rubric requirements)
                Toast.makeText(this, "SMS Permission Denied. App will continue without alerts.", Toast.LENGTH_LONG).show();
            }
        }
    }
}
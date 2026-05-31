package com.example.gosport.adapter;


import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.gosport.R;
import com.example.gosport.model.FieldModel;
import com.example.gosport.user.FieldDetailActivity;

import java.io.File;
import java.text.DecimalFormat;
import java.util.ArrayList;

public class FieldAdapterUser extends RecyclerView.Adapter<FieldAdapterUser.ViewHolder> {

    private Context context;
    private ArrayList<FieldModel> list;
    private ArrayList<FieldModel> originalList;

    public FieldAdapterUser(Context context, ArrayList<FieldModel> list) {
        this.context = context;
        this.list = list;
        this.originalList = new ArrayList<>(list);
    }

    // ================= VIEW HOLDER =================
    public static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView img;
        TextView name, category, price, status, address;
        ImageButton btnDirection;
        Button btnBook;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            img = itemView.findViewById(R.id.imgField);
            name = itemView.findViewById(R.id.txtFieldName);
            category = itemView.findViewById(R.id.txtCategory);
            price = itemView.findViewById(R.id.txtPrice);
            status = itemView.findViewById(R.id.txtStatus);
            address = itemView.findViewById(R.id.txtAddress);
            btnDirection = itemView.findViewById(R.id.btnDirection);
            btnBook = itemView.findViewById(R.id.btnBook);
        }
    }

    // ================= CREATE VIEW =================
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_field_user, parent, false);
        return new ViewHolder(view);
    }

    // ================= BIND DATA =================
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        FieldModel field = list.get(position);
        DecimalFormat formatter = new DecimalFormat("#,###");

        holder.name.setText(field.getFieldName());
        holder.category.setText("Loại sân: " + field.getCategoryName());
        holder.price.setText("Giá: " + formatter.format(field.getPricePerHour()) + " đ/giờ");
        holder.status.setText("Trạng thái: " + field.getStatus());
        holder.address.setText("Địa chỉ: " + field.getAddress());

        // Load ảnh
        Glide.with(context)
                .load(new File(field.getImageUrl()))
                .placeholder(R.drawable.ic_launcher_background)
                .into(holder.img);

        // ================= CLICK MAP =================
        holder.btnDirection.setOnClickListener(v -> {
            Uri uri = Uri.parse("geo:0,0?q=" + Uri.encode(field.getAddress()));
            context.startActivity(new Intent(Intent.ACTION_VIEW, uri));
        });

        // ================= CLICK BOOK =================
        holder.btnBook.setOnClickListener(v -> openDetail(field));

        // ================= CLICK ITEM =================
        holder.itemView.setOnClickListener(v -> openDetail(field));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    // ================= HELPER =================
    private void openDetail(FieldModel field) {
        Intent intent = new Intent(context, FieldDetailActivity.class);

        intent.putExtra("fieldId", field.getFieldId());
        intent.putExtra("fieldName", field.getFieldName());
        intent.putExtra("categoryName", field.getCategoryName());
        intent.putExtra("address", field.getAddress());
        intent.putExtra("description", field.getDescription());
        intent.putExtra("price", field.getPricePerHour());
        intent.putExtra("status", field.getStatus());
        intent.putExtra("imageUrl", field.getImageUrl());

        context.startActivity(intent);
    }

    // ================= FILTER =================
    public void filterByCategory(int categoryId) {
        list.clear();

        if (categoryId == -1) {
            list.addAll(originalList);
        } else {
            for (FieldModel f : originalList) {
                if (f.getCategoryId() == categoryId) {
                    list.add(f);
                }
            }
        }

        notifyDataSetChanged();
    }

    public void updateData(ArrayList<FieldModel> newList) {
        this.list.clear();
        this.list.addAll(newList);

        this.originalList.clear();
        this.originalList.addAll(newList);

        notifyDataSetChanged();
    }
}

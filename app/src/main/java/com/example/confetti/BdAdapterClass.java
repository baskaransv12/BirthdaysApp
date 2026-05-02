package com.example.confetti;

import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class BdAdapterClass extends RecyclerView.Adapter<BdAdapterClass.ViewHolder> {

    private List<Birthday> bdList;
    private OnDeleteClickListener deleteListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(Birthday birthday, int position);
    }

    public BdAdapterClass(List<Birthday> birthdayList, OnDeleteClickListener listener) {
        this.bdList = birthdayList;
        this.deleteListener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDob;
        ImageButton btnDelete;
        ImageView ivPhoto;

        public ViewHolder(View view) {
            super(view);
            tvName = view.findViewById(R.id.txtName);
            tvDob = view.findViewById(R.id.txtDate);
            btnDelete = view.findViewById(R.id.btnDelete);
            ivPhoto = view.findViewById(R.id.photo);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_birthday, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Birthday birthday = bdList.get(position);
        holder.tvName.setText(birthday.getName());
        holder.tvDob.setText(birthday.getDob());

        if (birthday.getPhoto() != null) {
            Bitmap bitmap = ImageUtils.byteArrayToBitmap(birthday.getPhoto());
            holder.ivPhoto.setImageBitmap(bitmap);
        } else {
            holder.ivPhoto.setImageResource(R.drawable.circle_background);
        }

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDeleteClick(birthday, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bdList.size();
    }
}
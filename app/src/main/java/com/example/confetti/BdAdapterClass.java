package com.example.confetti;

import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BdAdapterClass extends RecyclerView.Adapter<BdAdapterClass.ViewHolder> {

    private List<Birthday> bdList;
    private OnDeleteClickListener deleteListener;
    private OnItemLongClickListener longClickListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(Birthday birthday, int position);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(Birthday birthday, int position);
    }

    public BdAdapterClass(List<Birthday> birthdayList, OnDeleteClickListener deleteListener, OnItemLongClickListener longClickListener) {
        this.bdList = birthdayList;
        this.deleteListener = deleteListener;
        this.longClickListener = longClickListener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDob, tvLapse;
        ImageButton btnDelete;
        ImageView ivPhoto;

        public ViewHolder(View view) {
            super(view);
            tvName = view.findViewById(R.id.txtName);
            tvDob = view.findViewById(R.id.txtDate);
            tvLapse = view.findViewById(R.id.txtLapse);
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

        // Calculate lapse time
        String lapseText = getLapseTime(birthday.getDob());
        holder.tvLapse.setText(lapseText);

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

        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onItemLongClick(birthday, position);
                return true;
            }
            return false;
        });
    }

    private String getLapseTime(String dob) {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        try {
            Date birthDate = sdf.parse(dob);
            if (birthDate == null) return "";

            Calendar today = Calendar.getInstance();
            Calendar nextBirthday = Calendar.getInstance();
            nextBirthday.setTime(birthDate);
            nextBirthday.set(Calendar.YEAR, today.get(Calendar.YEAR));

            // If birthday has already occurred this year, set to next year
            if (nextBirthday.before(today) || nextBirthday.equals(today)) {
                nextBirthday.add(Calendar.YEAR, 1);
            }

            long diff = nextBirthday.getTimeInMillis() - today.getTimeInMillis();
            long days = diff / (24 * 60 * 60 * 1000);

            if (days == 0) return "Birthday Tomorrow!";
            if (days == 365 || days == 366) return "Birthday Today!";
            
            return days + " days to go";
        } catch (ParseException e) {
            e.printStackTrace();
            return "";
        }
    }

    @Override
    public int getItemCount() {
        return bdList.size();
    }
}
/*
 * Projet : FoodCheck
 * Fichier : ProductAdapter.java
 * Description : Adaptateur de la ListView de l'historique (ArrayAdapter personnalise)
 * Responsable(s) :
 * - Youssef [NOM]
 */
package com.example.foodcheck.adapter;

import android.content.Context;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.foodcheck.R;
import com.example.foodcheck.model.Product;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends ArrayAdapter<Product> {

    /** Appele quand l'utilisateur touche l'icone corbeille d'une carte. */
    public interface OnDeleteListener {
        void onDelete(Product product);
    }

    private final OnDeleteListener deleteListener;
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.FRANCE);
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("d MMM HH:mm", Locale.FRANCE);

    public ProductAdapter(@NonNull Context context, @NonNull List<Product> products,
                          @NonNull OnDeleteListener deleteListener) {
        super(context, 0, products);
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_product, parent, false);
        }

        Product p = getItem(position);
        if (p != null) {
            ((TextView) convertView.findViewById(R.id.tv_item_name)).setText(p.getName());
            ((TextView) convertView.findViewById(R.id.tv_item_barcode)).setText(p.getBarcode());
            ((TextView) convertView.findViewById(R.id.tv_item_date)).setText(formatDate(p.getScanDate()));
            convertView.findViewById(R.id.btn_item_delete).setOnClickListener(v -> deleteListener.onDelete(p));
        }
        return convertView;
    }

    private String formatDate(long millis) {
        Date date = new Date(millis);
        if (DateUtils.isToday(millis)) {
            return getContext().getString(R.string.hist_scanned_today, timeFormat.format(date));
        } else if (DateUtils.isToday(millis + DateUtils.DAY_IN_MILLIS)) {
            return getContext().getString(R.string.hist_scanned_yesterday, timeFormat.format(date));
        }
        return getContext().getString(R.string.hist_scanned_on, dateFormat.format(date));
    }
}

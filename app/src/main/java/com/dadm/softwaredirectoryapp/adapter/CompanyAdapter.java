package com.dadm.softwaredirectoryapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

import com.dadm.softwaredirectoryapp.R;
import com.dadm.softwaredirectoryapp.model.Company;

import java.util.List;

public class CompanyAdapter extends RecyclerView.Adapter<CompanyAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Company company);
        void onItemLongClick(Company company);
    }

    private List<Company> companies;
    private OnItemClickListener listener;

    public CompanyAdapter(List<Company> companies, OnItemClickListener listener) {
        this.companies = companies;
        this.listener = listener;
    }

    public void setCompanies(List<Company> list) {
        this.companies = list;
        notifyDataSetChanged();
    }

    @Override
    public CompanyAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_company, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(CompanyAdapter.ViewHolder holder, int position) {
        Company c = companies.get(position);
        holder.tvName.setText(c.getName());
        holder.tvClassification.setText(c.getClassification());
        holder.tvProducts.setText(c.getProducts());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(c);
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onItemLongClick(c);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return companies == null ? 0 : companies.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvClassification, tvProducts;
        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvClassification = itemView.findViewById(R.id.tvClassification);
            tvProducts = itemView.findViewById(R.id.tvProducts);
        }
    }
}

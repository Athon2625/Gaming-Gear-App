package com.example.gaminggear.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gaminggear.R;
import com.example.gaminggear.model.Address;

import java.util.ArrayList;
import java.util.List;

public class AddressAdapter extends RecyclerView.Adapter<AddressAdapter.AddressViewHolder> {

    private Context context;
    private List<Address> addressList;
    private OnAddressListener listener;

    public interface OnAddressListener {
        void onAddressSelect(Address address);
        void onAddressEdit(Address address);
        void onAddressDelete(Address address);
    }

    public AddressAdapter(Context context, OnAddressListener listener) {
        this.context = context;
        this.addressList = new ArrayList<>();
        this.listener = listener;
    }

    public void setAddresses(List<Address> addresses) {
        this.addressList = addresses;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AddressViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_address, parent, false);
        return new AddressViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AddressViewHolder holder, int position) {
        Address address = addressList.get(position);
        holder.bind(address);
    }

    @Override
    public int getItemCount() {
        return addressList.size();
    }

    class AddressViewHolder extends RecyclerView.ViewHolder {
        RadioButton rbDefault;
        TextView tvFullName, tvPhone, tvAddress;
        ImageButton btnEdit, btnDelete;

        public AddressViewHolder(@NonNull View itemView) {
            super(itemView);
            rbDefault = itemView.findViewById(R.id.rbDefault);
            tvFullName = itemView.findViewById(R.id.tvFullName);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }

        public void bind(Address address) {
            tvFullName.setText(address.getFullName());
            tvPhone.setText(address.getPhone());
            tvAddress.setText(address.getFullAddress());
            rbDefault.setChecked(address.isDefault());

            rbDefault.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAddressSelect(address);
                }
            });

            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAddressEdit(address);
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAddressDelete(address);
                }
            });
        }
    }
}

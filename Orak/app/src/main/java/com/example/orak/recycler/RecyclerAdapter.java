package com.example.orak.recycler;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.content.Context;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.orak.R;
import com.example.orak.entities.Partner;

import java.util.List;

public class RecyclerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final Context context;
    private final List<Partner> listRecyclerItem;
    private RecyclerItemListener listener;

    public RecyclerAdapter(Context context, List<Partner> listRecyclerItem, RecyclerItemListener listener){
        this.context = context;
        this.listRecyclerItem = listRecyclerItem;
        this.listener = listener;
    }

    public class ItemViewHolder extends RecyclerView.ViewHolder{

        private TextView name;
        private TextView phone_number;
        private CardView cardView;

        public ItemViewHolder(@NonNull View itemView){
            super(itemView);
            name = (TextView) itemView.findViewById(R.id.name);
            phone_number = (TextView) itemView.findViewById(R.id.phone_number);
            cardView = (CardView) itemView.findViewById(R.id.partner_cardview);
        }

    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View layoutView = LayoutInflater.from(parent.getContext()).inflate(R.layout.partner_item, parent, false);
        return new ItemViewHolder(layoutView);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {

        int viewType = getItemViewType(position);
        ItemViewHolder ivh = (ItemViewHolder) holder;
        Partner partners = listRecyclerItem.get(position);
        ivh.name.setText(partners.getName());
        ivh.phone_number.setText(partners.getPhoneNumber());

        ivh.cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // We cannot use "position" from method arguments here since when data is updated in the view,
                // the value of it might change and there will be data inconsistency. Also the compiler throws
                // an error, stating that immediate use after view binding is permitted but only then and no longer after that.
                int currentPosition = ivh.getBindingAdapterPosition();
                if(currentPosition != RecyclerView.NO_POSITION) {
                    Partner clickedPartner = listRecyclerItem.get(currentPosition);
                    listener.onItemClicked(clickedPartner);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return listRecyclerItem.size();
    }
}

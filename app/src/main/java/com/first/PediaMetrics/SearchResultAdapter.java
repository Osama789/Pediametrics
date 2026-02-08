package com.first.PediaMetrics;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.ads.nativead.MediaView;

import com.google.android.gms.ads.nativead.NativeAdView;



import java.util.List;

public class SearchResultAdapter extends RecyclerView.Adapter<SearchResultAdapter.ViewHolder> {

    private List<SearchResult> searchResults;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(SearchResult result);
    }

    public SearchResultAdapter(List<SearchResult> searchResults, OnItemClickListener listener) {
        this.searchResults = searchResults;
        this.listener = listener;
    }

    @Override
    public int getItemViewType(int position) {
        if (position == 2|| position ==6) {
            return R.layout.native_ad_layout;
        } else {
            return R.layout.item_search_result;
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        if (viewType == R.layout.native_ad_layout) {
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.native_ad_layout, parent, false);
        } else {
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_search_result, parent, false);
        }
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (getItemViewType(position) == R.layout.native_ad_layout) {
            populateNativeAd(holder);
        } else {
            SearchResult result = searchResults.get(position);

            holder.name.setText(result.getName());
            holder.dosage.setText(result.getDosage());
            holder.MediType.setText(result.getMediType());
            holder.MediGr.setText(result.getMediGr());
            holder.Manufr.setText(result.getManufr());

            //eta dekhay default list e
            switch (result.getMediType().toLowerCase()) {
                case "tablet":
                    holder.medicineImage.setImageResource(R.drawable.tablet);
                    break;
                case "syrup":
                    holder.medicineImage.setImageResource(R.drawable.syrup);
                    break;
                case "drop":
                    holder.medicineImage.setImageResource(R.drawable.drop);
                    break;
                case "injection":
                    holder.medicineImage.setImageResource(R.drawable.iiinjection);
                    break;
                case "suppository":
                    holder.medicineImage.setImageResource(R.drawable.suppository);
                    break;
                default:
                    holder.medicineImage.setImageResource(R.drawable.default_medicine);
                    break;
            }

            holder.itemView.setOnClickListener(v -> listener.onItemClick(result));
        }
    }

    private NativeAd cachedNativeAd = null;  // Cache the native ad

    private void populateNativeAd(ViewHolder holder) {
        // Check if the native ad is already cached, and reuse it
        if (cachedNativeAd != null) {
            bindNativeAdToView(cachedNativeAd, holder);  // Bind the cached ad to the view
            return;
        }

        // AdLoader to request the NativeAd
        AdLoader adLoader = new AdLoader.Builder(holder.itemView.getContext(), "ca-app-pub-4291139884087450/3087985342")
                // ager real one: ca-app-pub-4291139884087450/7968762652   /ca-app-pub-3940256099942544/2247696110
                .forNativeAd(nativeAd -> {
                    cachedNativeAd = nativeAd;  // Cache the ad after loading
                    bindNativeAdToView(nativeAd, holder);  // Bind the newly loaded ad to the view
                })
                .build();

        adLoader.loadAd(new AdRequest.Builder().build());  // Load the ad
    }

    // Function to bind the native ad to the ad view in the holder
    private void bindNativeAdToView(NativeAd nativeAd, ViewHolder holder) {
        NativeAdView adView = (NativeAdView) holder.itemView;

        // Set the media view
        MediaView mediaView = adView.findViewById(R.id.native_ad_media);
        adView.setMediaView(mediaView);
        mediaView.setMediaContent(nativeAd.getMediaContent());

        // Set the headline
        TextView headlineView = adView.findViewById(R.id.native_ad_headline);
        headlineView.setText(nativeAd.getHeadline());
        adView.setHeadlineView(headlineView);

        // Set the body
//        TextView bodyView = adView.findViewById(R.id.native_ad_body);
//        if (nativeAd.getBody() == null) {
//            bodyView.setVisibility(View.INVISIBLE);
//        } else {
//            bodyView.setVisibility(View.VISIBLE);
//            bodyView.setText(nativeAd.getBody());
//        }
//        adView.setBodyView(bodyView);

        // Set the call to action
        Button callToActionView = adView.findViewById(R.id.native_ad_call_to_action);
        if (nativeAd.getCallToAction() == null) {
            callToActionView.setVisibility(View.INVISIBLE);
        } else {
            callToActionView.setVisibility(View.VISIBLE);
            callToActionView.setText(nativeAd.getCallToAction());
        }
        adView.setCallToActionView(callToActionView);

        // Finally, set the NativeAd object on the ad view
        adView.setNativeAd(nativeAd);
    }



    @Override
    public int getItemCount() {
        return searchResults.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, dosage, MediType, MediGr, Manufr;
        ImageView medicineImage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            name = itemView.findViewById(R.id.item_name);
            dosage = itemView.findViewById(R.id.item_dosage);
            MediType = itemView.findViewById(R.id.item_type);
            MediGr = itemView.findViewById(R.id.item_ingredients);
            Manufr = itemView.findViewById(R.id.item_manufacturer);
            medicineImage = itemView.findViewById(R.id.medicine_image);

            if (itemView.findViewById(R.id.native_ad_media) != null) {
                // Initialize ad-specific views if they exist
            }
        }
    }
}

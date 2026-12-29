package com.example.store.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.store.R;
import com.example.store.model.Product;
import com.example.store.util.Ui;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.gson.Gson;

/* نافذة تفاصيل المنتج التي تصعد من أسفل الشاشة. */
public class ProductDetailSheet extends BottomSheetDialogFragment {

    private static final String ARG_PRODUCT = "product";

    // نمرر المنتج داخل arguments حتى لا يضيع عند تدوير الشاشة
    public static ProductDetailSheet newInstance(Product product) {
        Bundle args = new Bundle();
        args.putString(ARG_PRODUCT, new Gson().toJson(product));
        ProductDetailSheet sheet = new ProductDetailSheet();
        sheet.setArguments(args);
        return sheet;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.sheet_product_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Product product = new Gson().fromJson(
                requireArguments().getString(ARG_PRODUCT), Product.class);

        ((TextView) view.findViewById(R.id.detailCategory)).setText(product.getCategory());
        ((TextView) view.findViewById(R.id.detailName)).setText(product.getName());
        ((TextView) view.findViewById(R.id.detailDescription)).setText(product.getDescription());
        ((TextView) view.findViewById(R.id.detailPrice)).setText(Ui.price(product.getPrice()));
        Ui.loadProductImage(view.findViewById(R.id.detailImage), product.getImg());

        view.findViewById(R.id.detailAddButton).setOnClickListener(v -> {
            ((ProductsFragment) requireParentFragment()).onAddToCart(product);
            dismiss();
        });
    }
}

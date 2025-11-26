package com.example.gaminggear.features.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.gaminggear.R;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.slider.RangeSlider;
import com.google.android.material.slider.Slider;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import java.text.DecimalFormat;
import java.util.List;

public class ProductFilterBottomSheet extends BottomSheetDialogFragment {

    public interface FilterListener {
        void onApplyFilter(String category, String brand, double minPrice, double maxPrice, double minRating, boolean inStockOnly, String sort);
        void onReset();
    }

    private FilterListener listener;
    private Spinner spinnerCategory, spinnerSort;
    private ChipGroup chipGroupBrands;
    private RangeSlider rangeSliderPrice;
    private TextInputEditText etMinPrice, etMaxPrice;
    private Slider sliderRating;
    private TextView tvRatingValue, tvPriceRange;
    private SwitchMaterial switchInStock;
    private List<String> brands;
    private List<String> categories;
    
    private static final DecimalFormat priceFormat = new DecimalFormat("#,###");

    public ProductFilterBottomSheet(FilterListener listener, List<String> brands, List<String> categories) {
        this.listener = listener;
        this.brands = brands;
        this.categories = categories;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottom_sheet_filter, container, false);
        
        spinnerCategory = view.findViewById(R.id.spinnerCategory);
        spinnerSort = view.findViewById(R.id.spinnerSort);
        chipGroupBrands = view.findViewById(R.id.chipGroupBrands);
        rangeSliderPrice = view.findViewById(R.id.rangeSliderPrice);
        etMinPrice = view.findViewById(R.id.etMinPrice);
        etMaxPrice = view.findViewById(R.id.etMaxPrice);
        sliderRating = view.findViewById(R.id.sliderRating);
        tvRatingValue = view.findViewById(R.id.tvRatingValue);
        tvPriceRange = view.findViewById(R.id.tvPriceRange);
        switchInStock = view.findViewById(R.id.switchInStock);
        
        MaterialButton btnApply = view.findViewById(R.id.btnApply);
        MaterialButton btnReset = view.findViewById(R.id.btnReset);

        setupCategorySpinner();
        setupBrandChips();
        setupPriceRangeSlider();
        setupRatingSlider();
        setupSortSpinner();
        setupButtons(btnApply, btnReset);

        return view;
    }

    private void setupCategorySpinner() {
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        catAdapter.add("All Categories");
        if (categories != null && !categories.isEmpty()) {
            for (String c : categories) {
                if (c != null && !c.isEmpty()) catAdapter.add(c);
            }
        } else {
            catAdapter.add("Mouse");
            catAdapter.add("Keyboard");
            catAdapter.add("Headset");
            catAdapter.add("Monitor");
            catAdapter.add("Controller");
            catAdapter.add("Chair");
            catAdapter.add("Mousepad");
            catAdapter.add("Webcam");
            catAdapter.add("Speaker");
            catAdapter.add("Desk");
        }
        spinnerCategory.setAdapter(catAdapter);
    }

    private void setupBrandChips() {
        chipGroupBrands.removeAllViews();
        
        // Add "All Brands" chip
        Chip allChip = createBrandChip("All Brands");
        allChip.setChecked(true);
        chipGroupBrands.addView(allChip);
        
        if (brands != null && !brands.isEmpty()) {
            for (String brand : brands) {
                if (brand != null && !brand.isEmpty()) {
                    chipGroupBrands.addView(createBrandChip(brand));
                }
            }
        } else {
            // Default brands
            String[] defaultBrands = {"Logitech", "Razer", "SteelSeries", "HyperX", 
                                     "Corsair", "ASUS", "ROG", "Acer", "BenQ"};
            for (String brand : defaultBrands) {
                chipGroupBrands.addView(createBrandChip(brand));
            }
        }
    }
    
    private Chip createBrandChip(String brand) {
        Chip chip = new Chip(requireContext());
        chip.setText(brand);
        chip.setCheckable(true);
        chip.setChipBackgroundColorResource(R.color.gaming_card);
        chip.setTextColor(getResources().getColor(R.color.white, null));
        chip.setCheckedIconTint(getResources().getColorStateList(R.color.neon_cyan, null));
        chip.setChipStrokeColorResource(R.color.gaming_card_elevated);
        chip.setChipStrokeWidth(1f);
        return chip;
    }

    private void setupPriceRangeSlider() {
        rangeSliderPrice.addOnChangeListener((slider, value, fromUser) -> {
            List<Float> values = rangeSliderPrice.getValues();
            if (values.size() >= 2) {
                long min = values.get(0).longValue();
                long max = values.get(1).longValue();
                tvPriceRange.setText(priceFormat.format(min) + "₫ - " + priceFormat.format(max) + "₫");
                
                if (fromUser) {
                    etMinPrice.setText(String.valueOf(min));
                    etMaxPrice.setText(String.valueOf(max));
                }
            }
        });
    }

    private void setupRatingSlider() {
        sliderRating.addOnChangeListener((slider, value, fromUser) -> {
            tvRatingValue.setText(String.format("%.1f+ ⭐", value));
        });
    }

    private void setupSortSpinner() {
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sortAdapter.add("Relevance");
        sortAdapter.add("Price: Low to High");
        sortAdapter.add("Price: High to Low");
        sortAdapter.add("Rating: High to Low");
        sortAdapter.add("Name: A to Z");
        sortAdapter.add("Name: Z to A");
        sortAdapter.add("Newest First");
        spinnerSort.setAdapter(sortAdapter);
    }

    private void setupButtons(MaterialButton btnApply, MaterialButton btnReset) {
        btnApply.setOnClickListener(v -> {
            String category = spinnerCategory.getSelectedItem() != null ? 
                            spinnerCategory.getSelectedItem().toString() : "All Categories";
            
            // Get selected brand from chips
            String brand = "All Brands";
            int selectedChipId = chipGroupBrands.getCheckedChipId();
            if (selectedChipId != View.NO_ID) {
                Chip selectedChip = chipGroupBrands.findViewById(selectedChipId);
                if (selectedChip != null) {
                    brand = selectedChip.getText().toString();
                }
            }
            
            String sort = spinnerSort.getSelectedItem() != null ? 
                        spinnerSort.getSelectedItem().toString() : "Relevance";
            
            // Get price range from slider
            List<Float> priceValues = rangeSliderPrice.getValues();
            double minPrice = priceValues.size() >= 1 ? priceValues.get(0).doubleValue() : 0;
            double maxPrice = priceValues.size() >= 2 ? priceValues.get(1).doubleValue() : Double.MAX_VALUE;
            
            // Override with manual input if provided
            try { 
                String minPriceStr = etMinPrice.getText() != null ? etMinPrice.getText().toString() : "";
                if (!minPriceStr.isEmpty()) minPrice = Double.parseDouble(minPriceStr); 
            } catch (Exception ignored) {}
            try { 
                String maxPriceStr = etMaxPrice.getText() != null ? etMaxPrice.getText().toString() : "";
                if (!maxPriceStr.isEmpty()) maxPrice = Double.parseDouble(maxPriceStr); 
            } catch (Exception ignored) {}
            
            double minRating = sliderRating.getValue();
            boolean inStockOnly = switchInStock.isChecked();
            
            if (listener != null) {
                listener.onApplyFilter(category, brand, minPrice, maxPrice, minRating, inStockOnly, sort);
            }
            dismiss();
        });

        btnReset.setOnClickListener(v -> {
            etMinPrice.setText("");
            etMaxPrice.setText("");
            spinnerCategory.setSelection(0);
            spinnerSort.setSelection(0);
            rangeSliderPrice.setValues(0f, 50000000f);
            sliderRating.setValue(0f);
            switchInStock.setChecked(false);
            
            // Reset brand chips
            chipGroupBrands.clearCheck();
            if (chipGroupBrands.getChildCount() > 0) {
                ((Chip) chipGroupBrands.getChildAt(0)).setChecked(true);
            }
            
            if (listener != null) {
                listener.onReset();
            }
            dismiss();
        });
    }
}

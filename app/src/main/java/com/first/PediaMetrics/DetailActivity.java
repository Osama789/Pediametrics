package com.first.PediaMetrics;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.app.AlertDialog;
import android.content.DialogInterface;

import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {


        private TextView nameTextView, dosagelTextView, MediTypeTextView, MediGrTextView, ManufrTextView, resultTextView, indicationText;
        private ImageView medicineImageView;
        private EditText inputWeight, inputAge;
        private Button calculateButton;
        private String calculatorType, resultType;
        private double constValue;
        private ScrollView indicationScroll;
        private TextView indicationDescription;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_detail);

            // Set up the toolbar
            Toolbar toolbar = findViewById(R.id.detail_toolbar);
            setSupportActionBar(toolbar);

            // Enable back button in the toolbar
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setDisplayShowTitleEnabled(false); // Disable the default title
            }

            // Set the custom title in the TextView
            TextView toolbarTitle = findViewById(R.id.toolbar_title);
            toolbarTitle.setText("Calculation Zone");

            // Get references to views
            nameTextView = findViewById(R.id.detail_name);
            dosagelTextView = findViewById(R.id.detail_dosage);
            MediTypeTextView = findViewById(R.id.detail_MediType);
            MediGrTextView = findViewById(R.id.detail_MediGr);
            ManufrTextView = findViewById(R.id.detail_Manufr);
            medicineImageView = findViewById(R.id.medicine_image);
            indicationDescription = findViewById(R.id.indication_description);
            inputWeight = findViewById(R.id.input_weight);
            Spinner ageUnitSpinner = findViewById(R.id.age_unit_spinner);
            inputAge = findViewById(R.id.input_age);
            calculateButton = findViewById(R.id.calculate_button);
            indicationScroll = findViewById(R.id.indication_scrollview);  // Moved inside onCreate
            indicationText = findViewById(R.id.detail_indication);          // Moved inside onCreate

            TextView medicineNameTextView = findViewById(R.id.medicine_name);
            TextView pediatricDoseTextView = findViewById(R.id.pediatric_dose);

            // Get data from the intent
            Intent intent = getIntent();
            String name = intent.getStringExtra("name");
            String dosage = intent.getStringExtra("dosage");
            String MediType = intent.getStringExtra("MediType");
            String MediGr = intent.getStringExtra("MediGr");
            String Manufr = intent.getStringExtra("Manufr");
            String indication = intent.getStringExtra("indication");

            // Hidden data for calculation
            calculatorType = intent.getStringExtra("calculator_type");
            constValue = intent.getDoubleExtra("const_value", 0.0);
            resultType = intent.getStringExtra("result_type");

            // Set data to views
            nameTextView.setText(name);
            dosagelTextView.setText(dosage);
            MediTypeTextView.setText(MediType);
            MediGrTextView.setText(MediGr);
            ManufrTextView.setText(Manufr);
            indicationDescription.setText(indication);

            // Dynamically set the correct image based on medicine type
            //eta dekhay searched  list e
            if (MediType.equalsIgnoreCase("Tablet")) {
                medicineImageView.setImageResource(R.drawable.tablet);  // Tablet image
            } else if (MediType.equalsIgnoreCase("Syrup")) {
                medicineImageView.setImageResource(R.drawable.syrup);   // Syrup image
            } else if (MediType.equalsIgnoreCase("Suppository")) {
                medicineImageView.setImageResource(R.drawable.suppository);   // Suppository image
            } else if (MediType.equalsIgnoreCase("drop")) {
                medicineImageView.setImageResource(R.drawable.drop);   // Drop image
            } else if (MediType.equalsIgnoreCase("injection")) {
                medicineImageView.setImageResource(R.drawable.iiinjection);   // injection image
            } else {
                medicineImageView.setImageResource(R.drawable.default_medicine);  // Default image if type not recognized
            }

            // Set up calculator functionality
            if ("A".equals(calculatorType)) {
                findViewById(R.id.calculator_a).setVisibility(View.VISIBLE);
                if (MediGr.equalsIgnoreCase("Fexofenadine Hydrochloride")) {
                    showAlertDialog("Warning !!! ", "Not recommended for children younger than 2 years.");
                }

                if (MediGr.equalsIgnoreCase("Paracetamol") && MediType.equalsIgnoreCase("Drop") ) {
                    showAlertDialog("Warning !!! ", "Recommended for children younger than 2 months.");
                }
            } else if ("B".equals(calculatorType)) {
                findViewById(R.id.calculator_b).setVisibility(View.VISIBLE);
            }

            // Set calculate button listener
            calculateButton.setOnClickListener(v -> {
                String weightInput = inputWeight.getText().toString().trim();
                String ageInput = inputAge.getText().toString().trim();


                // Check inputs based on calculatorType
                if ("A".equals(calculatorType)) {
                    if (weightInput.isEmpty()) {
                        showAlertDialog("Input Error", "Please enter a valid weight.");
                    } else {
                        calculateResult(ageUnitSpinner, MediType, MediGr);
                        medicineNameTextView.setVisibility(View.VISIBLE);
                        pediatricDoseTextView.setVisibility(View.VISIBLE);
                    }
                } else if ("B".equals(calculatorType)) {
                    if (ageInput.isEmpty()) {
                        showAlertDialog("Input Error", "Please enter a valid age.");
                    } else {
                        calculateResult(ageUnitSpinner, MediType, MediGr);
                        medicineNameTextView.setVisibility(View.VISIBLE);
                        pediatricDoseTextView.setVisibility(View.VISIBLE);
                    }
                }
            });

            // Toggle visibility when the "Indication" text is clicked
            indicationText.setOnClickListener(new View.OnClickListener() {
                boolean isExpanded = false;

                @Override
                public void onClick(View v) {
                    if (isExpanded) {
                        indicationScroll.setVisibility(View.GONE);
                    } else {
                        indicationScroll.setVisibility(View.VISIBLE);
                    }
                    isExpanded = !isExpanded;
                }
            });



        }


    private void calculateResult(Spinner ageUnitSpinner,String MediType, String MediGr) {
        String weightInput = inputWeight.getText().toString();
        String ageInput = inputAge.getText().toString();

        if (!weightInput.isEmpty() || !ageInput.isEmpty()) {
            double result = 0;

            // Check if calculatorType and resultType are not null
            if (calculatorType != null && resultType != null) {
                String formattedMedicineType = ""; // Initialize the medicine type placeholder
                if (calculatorType.equalsIgnoreCase("A"))
                {
                    // Type A: Weight-based calculation
                    double weight = Double.parseDouble(weightInput);
                    result = weight * constValue;

                }
                else if (calculatorType.equalsIgnoreCase("B"))
                {
                    // Type B: Age-based calculation (convert age input to months first)
                    double ageInMonths = convertAgeToMonths(ageInput, ageUnitSpinner.getSelectedItem().toString());

                    if( MediGr.equalsIgnoreCase("Albendazole"))
                    {

                        if (ageInMonths <= 2*12) {
                            result = 5;
                        } else if (ageInMonths > 2*12) {
                            result = 10;
                        }
                    }
                    else if( MediGr.equalsIgnoreCase("Simethicone"))
                    {

                        if (ageInMonths <= 2*12) {
                            result = 5;
                        } else if (ageInMonths > 2*12) {
                            result = 9;
                        }
                    }
                    else if( MediGr.equalsIgnoreCase("Montelukast Sodium"))
                    {

                        if (ageInMonths <= 6) {
                            result = 4;
                        } else if (ageInMonths > 6 &&  ageInMonths <= (6*12)) {
                            result = 5;
                        } else if (ageInMonths > (6*12)) {
                            result = 10;
                        }
                    }
                    else if( MediGr.equalsIgnoreCase("Zinc Sulfate Monohydrate"))
                    {

                        if (ageInMonths == 6) {
                            result = 2.5;
                        } else if (ageInMonths > 6) {
                            result = 5;
                        }
                    }
                    else if( MediGr.equalsIgnoreCase("Vitamin B complex"))
                    {

                        if (ageInMonths <= 6) {
                            result = 2.5;
                        } else if (ageInMonths > 6 && ageInMonths <= (2*12)) {
                            result = 5;
                        } else if (ageInMonths > (2*12)) {
                            result = 10;
                        }
                    }
                    else if( MediGr.equalsIgnoreCase("Ambroxol Hydrochloride"))
                    {

                        if (ageInMonths <= 6) {
                            result =5;
                        } else if (ageInMonths >6 ) {
                            result = 10;
                        }
                    }

                }
                else {
                    resultTextView.setText("Invalid calculator type.");
                    return;
                }

                // Determine medicine type abbreviation
                switch (MediType.toLowerCase()) {
                    case "syrup":
                        formattedMedicineType = "Syp";
                        break;
                    case "tablet":
                        formattedMedicineType = "Tab";
                        break;
                    case "suppository":
                        formattedMedicineType = "Supp";
                        break;
                    case "drops":
                        formattedMedicineType = "Drops";
                        break;
                    case "injection":
                        formattedMedicineType = "Inj";
                        break;
                    default:
                        formattedMedicineType = MediType; // If unrecognized, display full type
                }

                // Define the route (oral or rectal)
                String route ;
                if(MediType.equalsIgnoreCase("suppository"))
                {
                    route = "per rectal";
                }
                else if(MediType.equalsIgnoreCase("injection"))
                {
                    route = "IV";
                }
                else
                {
                    route = "per oral";
                }

                // Set the result with medicine name, type, and pediatric dose
                String medicineName = String.format(Locale.getDefault(), "%s %s", formattedMedicineType, nameTextView.getText().toString());
                String pediatricDose = String.format(Locale.getDefault(), "%.3f %s %s", result, resultType, route);

                // Update TextViews with the calculated values
                TextView medicineNameTextView = findViewById(R.id.medicine_name);
                TextView pediatricDoseTextView = findViewById(R.id.pediatric_dose);

                medicineNameTextView.setText(medicineName);
                pediatricDoseTextView.setText(pediatricDose);

            } else {
                resultTextView.setText("Calculation error: Missing type or result.");
            }
        } else {
            resultTextView.setText("Please enter a valid value.");
        }
    }
    // Method to convert age input into months based on selected unit (days, months, years)
    private double convertAgeToMonths(String ageInput, String ageUnit) {
        double age = Double.parseDouble(ageInput);  // Parse age as a double to handle fractional values
        double ageInMonths = 0;

        switch (ageUnit) {
            case "Days":
                ageInMonths = age / 30.0;  // Approximate conversion from days to months (fractional values allowed)
                break;
            case "Months":
                ageInMonths = age;  // Already in months
                break;
            case "Years":
                ageInMonths = age * 12.0;  // Convert years to months
                break;
        }

        return ageInMonths;
    }

    // Method to show an alert dialog
    private void showAlertDialog(String title, String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title);
        builder.setMessage(message);
        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();  // Close the dialog when OK is pressed
            }
        });
        builder.show();
    }

    // Inflate menu for home button
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.detail_menu, menu);
        return true;
    }

    // Handle toolbar item clicks
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            // Back button pressed
            onBackPressed();
            return true;
        } else if (id == R.id.action_home) {
            // Home button pressed, go to MainActivity
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);

            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

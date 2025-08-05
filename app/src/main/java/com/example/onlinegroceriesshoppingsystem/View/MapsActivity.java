package com.example.onlinegroceriesshoppingsystem.View;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;

import com.example.onlinegroceriesshoppingsystem.R;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private Button btnPinLocation;
    private ImageButton btnBack;
    private ImageButton btnCurrentLocation;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        btnPinLocation = findViewById(R.id.btnPinLocation);
        btnBack = findViewById(R.id.btnBack);
        btnCurrentLocation = findViewById(R.id.btnCurrentLocation);

        // Initialize the fused location provider client
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Get the map fragment and set the callback
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        btnPinLocation.setOnClickListener(v -> {
            if (mMap != null) {
                LatLng selectedLocation = mMap.getCameraPosition().target;  // Get map center
                String locationAddress = getAddressFromLatLng(selectedLocation.latitude, selectedLocation.longitude);

                if (locationAddress != null && !locationAddress.isEmpty()) {
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("selectedAddress", locationAddress);
                    setResult(RESULT_OK, resultIntent);
                    finish();
                } else {
                    Toast.makeText(MapsActivity.this, "Failed to retrieve address.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnCurrentLocation.setOnClickListener(v -> {
            getCurrentLocation();
        });

        btnBack.setOnClickListener(v -> {
            finish();
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        // Default marker (optional)
        LatLng defaultLocation = new LatLng(3.1390, 101.6869); // Example: Kuala Lumpur
        mMap.addMarker(new MarkerOptions().position(defaultLocation).title("Pick your location"));
        mMap.moveCamera(com.google.android.gms.maps.CameraUpdateFactory.newLatLngZoom(defaultLocation, 15));

        // Enable user interaction
        mMap.setOnMapClickListener(latLng -> {
            mMap.clear();
            mMap.addMarker(new MarkerOptions().position(latLng).title("Pinned Location"));
            //mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15));

            // Get address from the pinned location
            String locationAddress = getAddressFromLatLng(latLng.latitude, latLng.longitude);
            // Show toast with the address of the pinned location
            Toast.makeText(MapsActivity.this, "Pinned Location: " + locationAddress, Toast.LENGTH_LONG).show();
        });

        // Request current location
        getCurrentLocation();
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                mMap.addMarker(new MarkerOptions().position(currentLatLng).title("Current Location"));
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15));

                // Get address from the current location
                getAddressFromLatLng(location.getLatitude(), location.getLongitude());
            } else {
                Toast.makeText(MapsActivity.this, "Unable to get current location.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getAddressFromLatLng(double latitude, double longitude) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                return addresses.get(0).getAddressLine(0);  // Return the address
            } else {
                return "Unable to get address for this location.";
            }
        } catch (IOException e) {
            e.printStackTrace();
            return "Geocoder failed: " + e.getMessage();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getCurrentLocation();
        } else {
            Toast.makeText(this, "Permission denied to access location.", Toast.LENGTH_SHORT).show();
        }
    }

}

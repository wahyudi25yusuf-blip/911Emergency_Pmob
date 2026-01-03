package com.wahyudin209.a911emergency

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.bottomsheet.BottomSheetBehavior
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

// ================== DATA CLASS ==================
data class EmergencyService(
    val name: String,
    val type: String, // hospital, police, fire
    val address: String,
    val lat: Double,
    val lon: Double,
    val phone: String
)

// ================== MAIN ACTIVITY ==================
class MainActivity : AppCompatActivity() {

    private lateinit var map: MapView
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var bottomSheetBehavior: BottomSheetBehavior<CoordinatorLayout>

    private var userLocation: Location? = null

    // ================== DATA LAYANAN DARURAT ==================
    private val emergencyServices = listOf(

        // ================== RUMAH SAKIT ==================
        EmergencyService(
            "RSUP Dr. Sardjito",
            "hospital",
            "Jl. Kesehatan No.1, Sleman",
            -7.7688, 110.3727,
            "0274588456"
        ),
        EmergencyService(
            "RS Bethesda",
            "hospital",
            "Jl. Jend. Sudirman, Yogyakarta",
            -7.7828, 110.3695,
            "0274561234"
        ),
        EmergencyService(
            "RS Panti Rapih",
            "hospital",
            "Jl. Cik Di Tiro No.30",
            -7.7767, 110.3749,
            "0274514345"
        ),
        EmergencyService(
            "RS PKU Muhammadiyah",
            "hospital",
            "Jl. KH Ahmad Dahlan",
            -7.8035, 110.3635,
            "0274371111"
        ),
        EmergencyService(
            "RSUD Kota Yogyakarta",
            "hospital",
            "Jl. Ki Ageng Pemanahan",
            -7.8187, 110.3835,
            "0274387654"
        ),
        EmergencyService(
            "RS JIH (Jogja International Hospital)",
            "hospital",
            "Ring Road Utara",
            -7.7535, 110.4035,
            "02744461000"
        ),
        EmergencyService(
            "RS Hermina Yogya",
            "hospital",
            "Jl. Selokan Mataram",
            -7.7489, 110.3652,
            "02742801234"
        ),

        // ================== POLISI ==================
        EmergencyService(
            "Polresta Yogyakarta",
            "police",
            "Jl. Kemuning, Tegalrejo",
            -7.7895, 110.3700,
            "110"
        ),
        EmergencyService(
            "Polsek Gondokusuman",
            "police",
            "Jl. Faridan M Noto",
            -7.7820, 110.3832,
            "0274555110"
        ),
        EmergencyService(
            "Polsek Umbulharjo",
            "police",
            "Jl. Veteran",
            -7.8015, 110.3920,
            "0274382210"
        ),
        EmergencyService(
            "Polsek Jetis",
            "police",
            "Jl. Tentara Pelajar",
            -7.7835, 110.3565,
            "0274581123"
        ),
        EmergencyService(
            "Polsek Kotagede",
            "police",
            "Jl. Mondorakan",
            -7.8165, 110.3975,
            "0274372211"
        ),
        EmergencyService(
            "Polsek Depok Timur",
            "police",
            "Jl. Laksda Adisucipto",
            -7.7765, 110.4120,
            "0274488322"
        ),

        // ================== DAMKAR ==================
        EmergencyService(
            "Damkar Kota Yogyakarta",
            "fire",
            "Jl. Gambiran, Umbulharjo",
            -7.8093, 110.3945,
            "113"
        ),
        EmergencyService(
            "Damkar Sleman",
            "fire",
            "Jl. Magelang Km.9",
            -7.7168, 110.3555,
            "0274868111"
        ),
        EmergencyService(
            "Damkar Bantul",
            "fire",
            "Jl. Lingkar Timur Bantul",
            -7.8885, 110.3312,
            "0274367113"
        ),
        EmergencyService(
            "Damkar Kulon Progo",
            "fire",
            "Jl. Wates Km.2",
            -7.8575, 110.1605,
            "0274773113"
        ),
        EmergencyService(
            "Damkar Gunungkidul",
            "fire",
            "Jl. Wonosari",
            -7.9665, 110.6035,
            "0274391113"
        )
    )

    // ================== ON CREATE ==================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().userAgentValue = packageName
        setContentView(R.layout.activity_main)

        map = findViewById(R.id.map)
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        val bottomSheetView = findViewById<CoordinatorLayout>(R.id.bottom_sheet_container)
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheetView)
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN

        setupLocation()
        setupSearch()
    }

    // ================== LOKASI USER ==================
    private fun setupLocation() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                userLocation = location

                val center = if (location != null) {
                    GeoPoint(location.latitude, location.longitude)
                } else {
                    GeoPoint(-7.797068, 110.370529)
                }

                map.controller.setZoom(14.0)
                map.controller.setCenter(center)

                addMyLocationOverlay()
                filterServices("")
            }
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                1
            )
        }
    }

    private fun addMyLocationOverlay() {
        val myLocationOverlay = MyLocationNewOverlay(
            GpsMyLocationProvider(this),
            map
        )
        myLocationOverlay.enableMyLocation()
        map.overlays.add(myLocationOverlay)
    }

    // ================== SEARCH ==================
    private fun setupSearch() {
        val etSearch = findViewById<EditText>(R.id.et_search)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                filterServices(s.toString().lowercase())
            }
        })
    }

    // ================== FILTER & MARKER ==================
    private fun filterServices(query: String) {
        map.overlays.clear()
        addMyLocationOverlay()

        val filtered = if (query.isEmpty()) {
            emergencyServices
        } else {
            emergencyServices.filter {
                it.name.lowercase().contains(query) ||
                        it.type.lowercase().contains(query) ||
                        it.address.lowercase().contains(query)
            }
        }

        filtered.forEach { service ->
            val marker = Marker(map)
            marker.position = GeoPoint(service.lat, service.lon)
            marker.title = service.name

            marker.setOnMarkerClickListener { _, _ ->
                showDetail(service)
                true
            }

            map.overlays.add(marker)
        }
        map.invalidate()
    }

    // ================== DETAIL BOTTOM SHEET ==================
    private fun showDetail(service: EmergencyService) {
        findViewById<TextView>(R.id.tv_atm_name).text = service.name
        findViewById<TextView>(R.id.tv_atm_address).text = service.address

        val distanceText = if (userLocation != null) {
            val results = FloatArray(1)
            Location.distanceBetween(
                userLocation!!.latitude,
                userLocation!!.longitude,
                service.lat,
                service.lon,
                results
            )
            String.format("%.1f Km dari lokasi Anda", results[0] / 1000)
        } else {
            "Lokasi Anda belum terdeteksi"
        }

        findViewById<TextView>(R.id.tv_distance).text = distanceText

        // Tombol Arah
        findViewById<Button>(R.id.btn_direction).setOnClickListener {
            val uri = Uri.parse("geo:0,0?q=${service.lat},${service.lon}(${service.name})")
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        }

        // Tombol Telepon
        findViewById<Button>(R.id.btn_call).setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL)
            intent.data = Uri.parse("tel:${service.phone}")
            startActivity(intent)
        }

        bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
    }

    // ================== PERMISSION RESULT ==================
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1 && grantResults.isNotEmpty()
            && grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            setupLocation()
        }
    }

    override fun onResume() {
        super.onResume()
        map.onResume()
    }

    override fun onPause() {
        super.onPause()
        map.onPause()
    }
}
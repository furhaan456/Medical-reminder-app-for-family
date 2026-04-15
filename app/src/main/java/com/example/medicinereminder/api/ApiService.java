package com.example.medicinereminder.api;

import com.example.medicinereminder.Medicine;
import com.example.medicinereminder.models.AuthResponse;
import com.example.medicinereminder.models.LoginRequest;
import com.example.medicinereminder.models.MedicineRequest;
import com.example.medicinereminder.models.MedicineUpdateRequest;
import com.example.medicinereminder.models.SignupRequest;
import com.example.medicinereminder.models.UploadResponse;
import com.example.medicinereminder.models.User;

import java.util.List;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * ApiService.java — Retrofit interface mapping Java methods to backend API endpoints.
 *
 * Auth:
 *   signup()         → POST   /api/auth/signup
 *   login()          → POST   /api/auth/login
 *   getProfile()     → GET    /api/auth/profile
 *
 * Medicines (all JWT-protected via AuthInterceptor in ApiClient):
 *   addMedicine()    → POST   /api/medicines
 *   getMedicines()   → GET    /api/medicines?date=YYYY-MM-DD
 *   updateMedicine() → PUT    /api/medicines/{id}
 *   deleteMedicine() → DELETE /api/medicines/{id}
 *
 * Upload:
 *   uploadFile()     → POST   /api/upload  (multipart/form-data, field "file")
 */
public interface ApiService {

    // ── Auth ──────────────────────────────────────────────────────────────────

    @POST("api/auth/signup")
    Call<AuthResponse> signup(@Body SignupRequest signupRequest);

    @POST("api/auth/login")
    Call<AuthResponse> login(@Body LoginRequest loginRequest);

    @GET("api/auth/profile")
    Call<User> getProfile();

    // ── Medicines ─────────────────────────────────────────────────────────────

    /**
     * Add a new medicine.
     * POST /api/medicines
     * Body: { name, dosage, date, time, repeatDaily, imageUrl? }
     */
    @POST("api/medicines")
    Call<Medicine> addMedicine(@Body MedicineRequest request);

    /**
     * Get medicines for a specific date.
     * GET /api/medicines?date=YYYY-MM-DD
     * Includes repeatDaily=true medicines whose start date <= requested date.
     */
    @GET("api/medicines")
    Call<List<Medicine>> getMedicines(@Query("date") String date);

    /**
     * Update an existing medicine by ID.
     * PUT /api/medicines/{id}
     * Body: { name?, dosage?, time?, repeatDaily?, imageUrl? }
     */
    @PUT("api/medicines/{id}")
    Call<Medicine> updateMedicine(@Path("id") String id, @Body MedicineUpdateRequest request);

    /**
     * Delete a medicine by ID.
     * DELETE /api/medicines/{id}
     */
    @DELETE("api/medicines/{id}")
    Call<Void> deleteMedicine(@Path("id") String id);

    // ── File Upload ───────────────────────────────────────────────────────────

    /**
     * Upload a medicine image or prescription (JPG, PNG, PDF  max 5 MB).
     * POST /api/upload
     * Returns: { url: "/uploads/filename.jpg", filename, size }
     *
     * Workflow:
     *   1. Call uploadFile() to get the URL.
     *   2. Pass that URL as imageUrl in addMedicine() or updateMedicine().
     */
    @Multipart
    @POST("api/upload")
    Call<UploadResponse> uploadFile(@Part MultipartBody.Part file);
}

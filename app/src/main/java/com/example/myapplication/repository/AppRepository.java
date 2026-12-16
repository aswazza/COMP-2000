package com.example.myapplication.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiService;
import com.example.myapplication.db.AppDatabase;
import com.example.myapplication.db.BookingDao;
import com.example.myapplication.db.BookingEntity;
import com.example.myapplication.db.UserDao;
import com.example.myapplication.db.UserEntity;
import com.example.myapplication.model.BookingDto;
import com.example.myapplication.model.LoginRequest;
import com.example.myapplication.model.LoginResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AppRepository {

    private final ApiService apiService;
    private final UserDao userDao;
    private final BookingDao bookingDao;
    private final ExecutorService executorService;
    private final Handler mainHandler;

    public interface RepositoryCallback<T> {
        void onSuccess(T result);
        void onError(String error);
    }

    public AppRepository(Context context) {
        this.apiService = ApiClient.getApiService();
        AppDatabase db = AppDatabase.getInstance(context);
        this.userDao = db.userDao();
        this.bookingDao = db.bookingDao();
        this.executorService = Executors.newFixedThreadPool(4);
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    // -------------------------------------------------------------------------
    // User / Authentication Operations
    // -------------------------------------------------------------------------

    public void loginUser(String name, String surname, String userId, String role, RepositoryCallback<UserEntity> callback) {
        LoginRequest request = new LoginRequest(name, surname, userId, role);

        apiService.login(request).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse loginResponse = response.body();
                    UserEntity user = new UserEntity(
                            loginResponse.getUserId() != null ? loginResponse.getUserId() : userId,
                            loginResponse.getName() != null ? loginResponse.getName() : name,
                            loginResponse.getSurname() != null ? loginResponse.getSurname() : surname,
                            loginResponse.getRole() != null ? loginResponse.getRole() : role
                    );
                    saveUserToLocalDb(user, callback);
                } else {
                    // Fallback to offline local user save if API server is not available
                    UserEntity localUser = new UserEntity(userId, name, surname, role);
                    saveUserToLocalDb(localUser, callback);
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                // Network failed; save user locally for offline access
                UserEntity localUser = new UserEntity(userId, name, surname, role);
                saveUserToLocalDb(localUser, callback);
            }
        });
    }

    private void saveUserToLocalDb(UserEntity user, RepositoryCallback<UserEntity> callback) {
        executorService.execute(() -> {
            userDao.insertUser(user);
            mainHandler.post(() -> callback.onSuccess(user));
        });
    }

    public void getSavedUser(RepositoryCallback<UserEntity> callback) {
        executorService.execute(() -> {
            UserEntity user = userDao.getCurrentUser();
            mainHandler.post(() -> callback.onSuccess(user));
        });
    }

    // -------------------------------------------------------------------------
    // Booking Operations (API + Room Local Cache)
    // -------------------------------------------------------------------------

    public void fetchBookings(String userId, RepositoryCallback<List<BookingEntity>> callback) {
        // Fetch from API and cache in Room DB
        apiService.getBookings(userId).enqueue(new Callback<List<BookingDto>>() {
            @Override
            public void onResponse(Call<List<BookingDto>> call, Response<List<BookingDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<BookingEntity> entities = new ArrayList<>();
                    for (BookingDto dto : response.body()) {
                        entities.add(new BookingEntity(
                                dto.getId(),
                                dto.getRoomName(),
                                dto.getDate(),
                                dto.getTime(),
                                dto.getRoomType(),
                                dto.getStatus()
                        ));
                    }
                    executorService.execute(() -> {
                        bookingDao.insertBookings(entities);
                        List<BookingEntity> cached = bookingDao.getAllBookings();
                        mainHandler.post(() -> callback.onSuccess(cached));
                    });
                } else {
                    loadBookingsFromLocalDb(callback);
                }
            }

            @Override
            public void onFailure(Call<List<BookingDto>> call, Throwable t) {
                loadBookingsFromLocalDb(callback);
            }
        });
    }

    private void loadBookingsFromLocalDb(RepositoryCallback<List<BookingEntity>> callback) {
        executorService.execute(() -> {
            List<BookingEntity> cached = bookingDao.getAllBookings();
            mainHandler.post(() -> callback.onSuccess(cached));
        });
    }

    public void cancelBooking(String bookingId, RepositoryCallback<Boolean> callback) {
        apiService.cancelBooking(bookingId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                executorService.execute(() -> {
                    bookingDao.deleteBookingById(bookingId);
                    mainHandler.post(() -> callback.onSuccess(true));
                });
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                executorService.execute(() -> {
                    bookingDao.deleteBookingById(bookingId);
                    mainHandler.post(() -> callback.onSuccess(true));
                });
            }
        });
    }
}

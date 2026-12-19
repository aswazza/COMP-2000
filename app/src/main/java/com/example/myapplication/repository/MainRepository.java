package com.example.myapplication.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.myapplication.api.AppApiClient;
import com.example.myapplication.api.AppApiService;
import com.example.myapplication.db.AppBookingDao;
import com.example.myapplication.db.AppBookingEntity;
import com.example.myapplication.db.AppRoomDatabase;
import com.example.myapplication.db.AppUserDao;
import com.example.myapplication.db.AppUserEntity;
import com.example.myapplication.db.SessionManager;
import com.example.myapplication.model.AuthResponse;
import com.example.myapplication.model.BookingItem;
import com.example.myapplication.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Response;

public class MainRepository {

    private final AppApiService apiService;
    private final AppUserDao userDao;
    private final AppBookingDao bookingDao;
    private final SessionManager sessionManager;
    private final ExecutorService executorService;
    private final Handler mainHandler;

    public interface Callback<T> {
        void onSuccess(T result);
        void onError(String error);
    }

    public MainRepository(Context context) {
        this.apiService = AppApiClient.getApiService();
        AppRoomDatabase db = AppRoomDatabase.getInstance(context);
        this.userDao = db.userDao();
        this.bookingDao = db.bookingDao();
        this.sessionManager = new SessionManager(context);
        this.executorService = Executors.newFixedThreadPool(4);
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }

    // -------------------------------------------------------------------------
    // User / Authentication Operations
    // -------------------------------------------------------------------------

    public void loginUser(String name, String surname, String userId, String role, Callback<AppUserEntity> callback) {
        User user = new User(name, surname, userId, role);

        apiService.login(user).enqueue(new retrofit2.Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse auth = response.body();
                    String resolvedId = auth.getUserId() != null ? auth.getUserId() : userId;
                    String resolvedName = auth.getName() != null ? auth.getName() : name;
                    String resolvedRole = auth.getRole() != null ? auth.getRole() : role;
                    AppUserEntity userEntity = new AppUserEntity(resolvedId, resolvedName, surname, resolvedRole);
                    saveUserToLocalDbAndSession(userEntity, callback);
                } else {
                    AppUserEntity localUser = new AppUserEntity(userId, name, surname, role);
                    saveUserToLocalDbAndSession(localUser, callback);
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                AppUserEntity localUser = new AppUserEntity(userId, name, surname, role);
                saveUserToLocalDbAndSession(localUser, callback);
            }
        });
    }

    private void saveUserToLocalDbAndSession(AppUserEntity user, Callback<AppUserEntity> callback) {
        executorService.execute(() -> {
            userDao.insertUser(user);
            sessionManager.createLoginSession(user.getUserId(), user.getName() + " " + user.getSurname(), user.getRole());
            mainHandler.post(() -> callback.onSuccess(user));
        });
    }

    public void getSavedUser(Callback<AppUserEntity> callback) {
        executorService.execute(() -> {
            AppUserEntity user = userDao.getCurrentUser();
            mainHandler.post(() -> callback.onSuccess(user));
        });
    }

    // -------------------------------------------------------------------------
    // Booking CRUD Operations (API + Room Local Cache)
    // -------------------------------------------------------------------------

    public void fetchBookings(String userId, Callback<List<AppBookingEntity>> callback) {
        apiService.getBookings(userId).enqueue(new retrofit2.Callback<List<BookingItem>>() {
            @Override
            public void onResponse(Call<List<BookingItem>> call, Response<List<BookingItem>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<AppBookingEntity> entities = new ArrayList<>();
                    for (BookingItem item : response.body()) {
                        entities.add(new AppBookingEntity(
                                item.getId(),
                                item.getRoomName(),
                                item.getDate(),
                                item.getTime(),
                                item.getRoomType(),
                                item.getStatus()
                        ));
                    }
                    executorService.execute(() -> {
                        bookingDao.insertBookings(entities);
                        List<AppBookingEntity> cached = bookingDao.getAllBookings();
                        mainHandler.post(() -> callback.onSuccess(cached));
                    });
                } else {
                    loadBookingsFromLocalDb(callback);
                }
            }

            @Override
            public void onFailure(Call<List<BookingItem>> call, Throwable t) {
                loadBookingsFromLocalDb(callback);
            }
        });
    }

    private void loadBookingsFromLocalDb(Callback<List<AppBookingEntity>> callback) {
        executorService.execute(() -> {
            List<AppBookingEntity> cached = bookingDao.getAllBookings();
            mainHandler.post(() -> callback.onSuccess(cached));
        });
    }

    public void createBooking(String roomName, String date, String time, String roomType, Callback<AppBookingEntity> callback) {
        executorService.execute(() -> {
            int overlaps = bookingDao.countOverlappingBookings(roomName, date, time);
            if (overlaps > 0) {
                mainHandler.post(() -> callback.onError("Overlapping booking exists for " + roomName + " at " + date + " " + time));
                return;
            }

            String bookingId = String.valueOf(System.currentTimeMillis());
            BookingItem item = new BookingItem(bookingId, roomName, date, time, roomType, "Confirmed");

            apiService.createBooking(item).enqueue(new retrofit2.Callback<BookingItem>() {
                @Override
                public void onResponse(Call<BookingItem> call, Response<BookingItem> response) {
                    AppBookingEntity entity = new AppBookingEntity(bookingId, roomName, date, time, roomType, "Confirmed");
                    executorService.execute(() -> {
                        bookingDao.insertBooking(entity);
                        mainHandler.post(() -> callback.onSuccess(entity));
                    });
                }

                @Override
                public void onFailure(Call<BookingItem> call, Throwable t) {
                    AppBookingEntity entity = new AppBookingEntity(bookingId, roomName, date, time, roomType, "Confirmed");
                    executorService.execute(() -> {
                        bookingDao.insertBooking(entity);
                        mainHandler.post(() -> callback.onSuccess(entity));
                    });
                }
            });
        });
    }

    public void updateBookingStatus(String bookingId, String roomName, String date, String time, String roomType, String newStatus, Callback<Boolean> callback) {
        BookingItem item = new BookingItem(bookingId, roomName, date, time, roomType, newStatus);
        apiService.updateBooking(bookingId, item).enqueue(new retrofit2.Callback<BookingItem>() {
            @Override
            public void onResponse(Call<BookingItem> call, Response<BookingItem> response) {
                executorService.execute(() -> {
                    bookingDao.updateBookingStatus(bookingId, newStatus);
                    mainHandler.post(() -> callback.onSuccess(true));
                });
            }

            @Override
            public void onFailure(Call<BookingItem> call, Throwable t) {
                executorService.execute(() -> {
                    bookingDao.updateBookingStatus(bookingId, newStatus);
                    mainHandler.post(() -> callback.onSuccess(true));
                });
            }
        });
    }

    public void cancelBooking(String bookingId, Callback<Boolean> callback) {
        apiService.cancelBooking(bookingId).enqueue(new retrofit2.Callback<Void>() {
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

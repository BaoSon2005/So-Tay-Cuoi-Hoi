package com.example.traditionalwedding.network;

import com.example.traditionalwedding.models.BudgetItem;
import com.example.traditionalwedding.models.Guest;
import com.example.traditionalwedding.models.Task;
import com.example.traditionalwedding.utils.LocalDataStore;

import java.util.ArrayList;
import java.util.List;

public final class ApiModels {

    private ApiModels() {
    }

    public static class SimpleResponse {
        public boolean success;
        public String message;

        public SimpleResponse() {
        }

        public SimpleResponse(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message == null ? "" : message;
        }
    }

    public static class CoupleCodeRequest {
        public String coupleCode;
        public String deviceName;

        public CoupleCodeRequest(String coupleCode, String deviceName) {
            this.coupleCode = coupleCode;
            this.deviceName = deviceName;
        }
    }

    public static class CoupleCodeResponse extends SimpleResponse {
        public String coupleCode;
    }

    public static class CoupleLinkRequest {
        public String ownCode;
        public String partnerCode;

        public CoupleLinkRequest(String ownCode, String partnerCode) {
            this.ownCode = ownCode;
            this.partnerCode = partnerCode;
        }
    }

    public static class CoupleLinkResponse extends SimpleResponse {
        public String partnerName;
        public String sharedWeddingId;
    }

    public static class CoupleDisconnectRequest {
        public String ownCode;
        public String partnerCode;
        public String sharedWeddingId;

        public CoupleDisconnectRequest(String ownCode, String partnerCode, String sharedWeddingId) {
            this.ownCode = ownCode;
            this.partnerCode = partnerCode;
            this.sharedWeddingId = sharedWeddingId;
        }
    }

    public static class WeddingDateSyncRequest {
        public String coupleCode;
        public String sharedWeddingId;
        public String weddingDate;

        public WeddingDateSyncRequest(String coupleCode, String sharedWeddingId, String weddingDate) {
            this.coupleCode = coupleCode;
            this.sharedWeddingId = sharedWeddingId;
            this.weddingDate = weddingDate;
        }
    }

    public static class WeddingDateSyncResponse extends SimpleResponse {
        public String weddingDate;
    }

    public static class ChecklistSyncRequest {
        public String coupleCode;
        public String sharedWeddingId;
        public List<TaskPayload> tasks;

        public ChecklistSyncRequest(String coupleCode, String sharedWeddingId, List<TaskPayload> tasks) {
            this.coupleCode = coupleCode;
            this.sharedWeddingId = sharedWeddingId;
            this.tasks = tasks;
        }
    }

    public static class ChecklistSyncResponse extends SimpleResponse {
        public List<TaskPayload> tasks;
    }

    public static class GuestsSyncRequest {
        public String coupleCode;
        public String sharedWeddingId;
        public List<GuestPayload> guests;

        public GuestsSyncRequest(String coupleCode, String sharedWeddingId, List<GuestPayload> guests) {
            this.coupleCode = coupleCode;
            this.sharedWeddingId = sharedWeddingId;
            this.guests = guests;
        }
    }

    public static class GuestsSyncResponse extends SimpleResponse {
        public List<GuestPayload> guests;
    }

    public static class BudgetSyncRequest {
        public String coupleCode;
        public String sharedWeddingId;
        public List<BudgetPayload> items;

        public BudgetSyncRequest(String coupleCode, String sharedWeddingId, List<BudgetPayload> items) {
            this.coupleCode = coupleCode;
            this.sharedWeddingId = sharedWeddingId;
            this.items = items;
        }
    }

    public static class BudgetSyncResponse extends SimpleResponse {
        public List<BudgetPayload> items;
    }

    public static class TaskPayload {
        public String key;
        public String groupName;
        public String taskName;
        public String detail;
        public boolean completed;

        public TaskPayload() {
        }

        public TaskPayload(Task task) {
            this.key = LocalDataStore.taskKey(task);
            this.groupName = task.getGroupName();
            this.taskName = task.getTaskName();
            this.detail = task.getDetail();
            this.completed = task.isCompleted();
        }
    }

    public static class GuestPayload {
        public String name;
        public String phone;
        public int guestCount;
        public boolean confirmed;

        public GuestPayload() {
        }

        public GuestPayload(Guest guest) {
            this.name = guest.getName();
            this.phone = guest.getPhone();
            this.guestCount = guest.getGuestCount();
            this.confirmed = guest.isConfirmed();
        }

        public Guest toGuest() {
            return new Guest(name, phone, guestCount, confirmed);
        }
    }

    public static class BudgetPayload {
        public String category;
        public String note;
        public double plannedAmount;
        public double spentAmount;
        public String date;
        public String paymentMethod;
        public int iconResId;
        public int color;

        public BudgetPayload() {
        }

        public BudgetPayload(BudgetItem item) {
            this.category = item.getCategory();
            this.note = item.getNote();
            this.plannedAmount = item.getPlannedAmount();
            this.spentAmount = item.getSpentAmount();
            this.date = item.getDate();
            this.paymentMethod = item.getPaymentMethod();
            this.iconResId = item.getIconResId();
            this.color = item.getColor();
        }

        public BudgetItem toBudgetItem() {
            return new BudgetItem(category, note, plannedAmount, spentAmount, date, paymentMethod, iconResId, color);
        }
    }

    public static class WeatherInfo {
        public double temperatureCelsius;
        public String description;
        public String source;
        public boolean offlineMock;

        public WeatherInfo(double temperatureCelsius, String description, String source, boolean offlineMock) {
            this.temperatureCelsius = temperatureCelsius;
            this.description = description;
            this.source = source;
            this.offlineMock = offlineMock;
        }
    }

    public static class OpenWeatherForecastResponse {
        public List<ForecastItem> list = new ArrayList<>();
    }

    public static class ForecastItem {
        public long dt;
        public MainInfo main;
        public List<WeatherState> weather;
    }

    public static class MainInfo {
        public double temp;
    }

    public static class WeatherState {
        public String description;
        public String main;
    }
}

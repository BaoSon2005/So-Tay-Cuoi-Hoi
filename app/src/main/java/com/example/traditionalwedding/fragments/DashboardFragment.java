package com.example.traditionalwedding.fragments;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.traditionalwedding.R;
import com.example.traditionalwedding.activities.MainActivity;
import com.example.traditionalwedding.adapters.TimelineAdapter;
import com.example.traditionalwedding.databinding.FragmentDashboardBinding;
import com.example.traditionalwedding.models.WeddingEvent;
import com.example.traditionalwedding.network.ApiModels;
import com.example.traditionalwedding.network.WeddingRepository;
import com.example.traditionalwedding.utils.Constants;
import com.example.traditionalwedding.utils.CountdownHelper;
import com.example.traditionalwedding.utils.LocalDataStore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class DashboardFragment extends Fragment {

    private static final long TIMER_TICK_MILLIS = 1000L;

    private FragmentDashboardBinding binding;
    private WeddingRepository repository;
    private CountDownTimer countDownTimer;
    private TimelineAdapter timelineAdapter;
    private String weddingDateIso = "";

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = WeddingRepository.getInstance();
        weddingDateIso = LocalDataStore.getWeddingDate(requireContext());
        setupActions();
        setupTimeline();
        renderWeddingDate();
        startCountdown();
        loadWeather();
    }

    private void setupActions() {
        binding.btnSettings.setOnClickListener(v -> {
            if (requireActivity() instanceof MainActivity) {
                ((MainActivity) requireActivity()).openSettings();
            }
        });
        binding.tvWeddingDate.setOnClickListener(v -> showWeddingDatePicker());
    }

    private void setupTimeline() {
        timelineAdapter = new TimelineAdapter(new ArrayList<>());
        binding.rvTimeline.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTimeline.setAdapter(timelineAdapter);
        timelineAdapter.submitList(buildTimelineEvents());
    }

    private void showWeddingDatePicker() {
        Calendar calendar = Calendar.getInstance();
        long selectedMillis = CountdownHelper.getWeddingTimeMillis(weddingDateIso);
        if (selectedMillis > 0L) {
            calendar.setTimeInMillis(selectedMillis);
        }

        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    Calendar picked = Calendar.getInstance();
                    picked.set(Calendar.YEAR, year);
                    picked.set(Calendar.MONTH, month);
                    picked.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    weddingDateIso = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(picked.getTime());
                    LocalDataStore.saveWeddingDate(requireContext(), weddingDateIso);
                    renderWeddingDate();
                    startCountdown();
                    refreshTimeline();
                    loadWeather();
                    syncWeddingDate();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void renderWeddingDate() {
        if (binding == null) {
            return;
        }
        if (weddingDateIso == null || weddingDateIso.isEmpty()) {
            binding.tvWeddingDate.setText(Constants.WEDDING_DATE_LABEL);
            return;
        }
        binding.tvWeddingDate.setText(CountdownHelper.toVietnameseDateLabel(weddingDateIso));
    }

    private void startCountdown() {
        stopCountdown();
        long targetMillis = CountdownHelper.getWeddingTimeMillis(weddingDateIso);
        if (targetMillis <= 0L) {
            renderCountdown(new CountdownHelper.TimeParts(0, 0, 0, false));
            return;
        }

        long remainingMillis = Math.max(0L, targetMillis - System.currentTimeMillis());
        renderCountdown(CountdownHelper.calculateTimeParts(weddingDateIso, System.currentTimeMillis()));
        if (remainingMillis <= 0L) {
            refreshTimeline();
            return;
        }
        countDownTimer = new CountDownTimer(remainingMillis, TIMER_TICK_MILLIS) {
            @Override
            public void onTick(long millisUntilFinished) {
                if (binding != null) {
                    renderCountdown(CountdownHelper.calculateTimeParts(weddingDateIso, System.currentTimeMillis()));
                }
            }

            @Override
            public void onFinish() {
                if (binding != null) {
                    renderCountdown(new CountdownHelper.TimeParts(0, 0, 0, true));
                    refreshTimeline();
                }
            }
        };
        countDownTimer.start();
    }

    private void stopCountdown() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
    }

    private void renderCountdown(CountdownHelper.TimeParts timeParts) {
        binding.tvCountdownDays.setText(String.valueOf(timeParts.days));
        binding.tvCountdownHours.setText(String.valueOf(timeParts.hours));
        binding.tvCountdownMinutes.setText(String.valueOf(timeParts.minutes));
    }

    private void refreshTimeline() {
        if (timelineAdapter != null) {
            timelineAdapter.submitList(buildTimelineEvents());
        }
    }

    private List<WeddingEvent> buildTimelineEvents() {
        List<WeddingEvent> events = new ArrayList<>();
        long weddingMillis = CountdownHelper.getWeddingTimeMillis(weddingDateIso);
        if (weddingMillis <= 0L) {
            events.add(new WeddingEvent("Lễ Dạm Ngõ", "Gặp mặt hai gia đình và thống nhất ngày lành", "Chưa thiết lập", 0L, WeddingEvent.Status.UPCOMING, 0, R.drawable.ic_ring_24));
            events.add(new WeddingEvent("Lễ Ăn Hỏi", "Chuẩn bị tráp sính lễ, lễ đen và đội bê tráp", "Chưa thiết lập", 0L, WeddingEvent.Status.UPCOMING, 0, R.drawable.ic_gift_24));
            events.add(new WeddingEvent("Lễ Rước Dâu", "Chốt xe hoa, đoàn nhà trai và giờ xuất phát", "Chưa thiết lập", 0L, WeddingEvent.Status.UPCOMING, 0, R.drawable.ic_car_24));
            events.add(new WeddingEvent("Lễ Thành Hôn", "Hoàn tất nghi lễ gia tiên và tiệc cưới", "Chưa thiết lập", 0L, WeddingEvent.Status.UPCOMING, 0, R.drawable.ic_food_24));
            return events;
        }

        addEvent(events, "Lễ Dạm Ngõ", "Gặp mặt hai gia đình và thống nhất ngày lành", weddingMillis, -90, R.drawable.ic_ring_24);
        addEvent(events, "Lễ Ăn Hỏi", "Chuẩn bị tráp sính lễ, lễ đen và đội bê tráp", weddingMillis, -30, R.drawable.ic_gift_24);
        addEvent(events, "Lễ Rước Dâu", "Chốt xe hoa, đoàn nhà trai và giờ xuất phát", weddingMillis, 0, R.drawable.ic_car_24);
        addEvent(events, "Lễ Thành Hôn", "Hoàn tất nghi lễ gia tiên và tiệc cưới", weddingMillis, 0, R.drawable.ic_food_24);

        long now = System.currentTimeMillis();
        boolean allFinished = now > events.get(events.size() - 1).getEventTimeMillis();
        int currentIndex = findCurrentEventIndex(events);
        for (int i = 0; i < events.size(); i++) {
            WeddingEvent event = events.get(i);
            WeddingEvent.Status status;
            if (allFinished || (event.getEventTimeMillis() < now && i < currentIndex)) {
                status = WeddingEvent.Status.COMPLETED;
            } else if (i == currentIndex) {
                status = WeddingEvent.Status.CURRENT;
            } else {
                status = WeddingEvent.Status.UPCOMING;
            }
            events.set(i, new WeddingEvent(
                    event.getTitle(),
                    event.getDescription(),
                    event.getDateLabel(),
                    event.getEventTimeMillis(),
                    status,
                    calculateEventProgress(events, i),
                    event.getIconResId()
            ));
        }
        return events;
    }

    private void addEvent(
            List<WeddingEvent> events,
            String title,
            String description,
            long weddingMillis,
            int offsetDays,
            int iconResId
    ) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(weddingMillis);
        calendar.add(Calendar.DAY_OF_YEAR, offsetDays);
        long eventMillis = calendar.getTimeInMillis();
        String dateLabel = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(calendar.getTime());
        events.add(new WeddingEvent(title, description, dateLabel, eventMillis, WeddingEvent.Status.UPCOMING, 0, iconResId));
    }

    private int findCurrentEventIndex(List<WeddingEvent> events) {
        long now = System.currentTimeMillis();
        for (int i = 0; i < events.size(); i++) {
            if (events.get(i).getEventTimeMillis() >= now) {
                return i;
            }
        }
        return events.size() - 1;
    }

    private int calculateEventProgress(List<WeddingEvent> events, int index) {
        if (events.isEmpty() || index < 0 || index >= events.size()) {
            return 0;
        }
        long now = System.currentTimeMillis();
        long currentEventTime = events.get(index).getEventTimeMillis();
        long previousEventTime = index == 0
                ? currentEventTime - (30L * 24L * 60L * 60L * 1000L)
                : events.get(index - 1).getEventTimeMillis();
        if (now <= previousEventTime) {
            return 0;
        }
        if (now >= currentEventTime) {
            return 100;
        }
        long span = Math.max(1L, currentEventTime - previousEventTime);
        return Math.min(100, Math.max(0, Math.round(((now - previousEventTime) * 100f) / span)));
    }

    private void loadWeather() {
        if (binding == null) {
            return;
        }
        if (weddingDateIso == null || weddingDateIso.isEmpty()) {
            binding.tvWeatherTemp.setText("--°C");
            binding.tvWeatherStatus.setText("Chọn ngày cưới để xem dự báo");
            binding.tvWeatherSource.setText("Dữ liệu thời tiết sẵn sàng");
            return;
        }

        binding.tvWeatherStatus.setText("Đang tải thời tiết ngày cưới...");
        repository.fetchWeddingWeather(weddingDateIso, new WeddingRepository.RepositoryCallback<ApiModels.WeatherInfo>() {
            @Override
            public void onSuccess(ApiModels.WeatherInfo data) {
                if (!isFragmentReady()) {
                    return;
                }
                binding.tvWeatherTemp.setText(Math.round(data.temperatureCelsius) + "°C");
                binding.tvWeatherStatus.setText(data.description);
                binding.tvWeatherSource.setText(data.source);
            }

            @Override
            public void onError(String message) {
                if (!isFragmentReady()) {
                    return;
                }
                binding.tvWeatherTemp.setText("--°C");
                binding.tvWeatherStatus.setText("Chưa tải được thời tiết. " + message);
                binding.tvWeatherSource.setText("OpenWeatherMap");
            }
        });
    }

    private void syncWeddingDate() {
        repository.syncWeddingDate(requireContext(), weddingDateIso, new WeddingRepository.RepositoryCallback<ApiModels.SimpleResponse>() {
            @Override
            public void onSuccess(ApiModels.SimpleResponse data) {
                if (isFragmentReady() && !data.getMessage().isEmpty()) {
                    Toast.makeText(requireContext(), data.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String message) {
                if (isFragmentReady()) {
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private boolean isFragmentReady() {
        return isAdded() && binding != null;
    }

    @Override
    public void onDestroyView() {
        stopCountdown();
        if (binding != null) {
            binding.rvTimeline.setAdapter(null);
        }
        timelineAdapter = null;
        binding = null;
        super.onDestroyView();
    }
}

package com.example.traditionalwedding.fragments;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.traditionalwedding.R;
import com.example.traditionalwedding.adapters.TimelineAdapter;
import com.example.traditionalwedding.databinding.FragmentDashboardBinding;
import com.example.traditionalwedding.models.WeddingEvent;
import com.example.traditionalwedding.utils.Constants;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class DashboardFragment extends Fragment {

    private static final long ONE_MINUTE = 60_000L;
    private static final long ONE_HOUR = 60L * ONE_MINUTE;
    private static final long ONE_DAY = 24L * ONE_HOUR;

    private FragmentDashboardBinding binding;
    private CountDownTimer countDownTimer;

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
        binding.tvWeddingDate.setText(Constants.WEDDING_DATE_LABEL);
        setupTimeline();
        startCountdown();
    }

    private void setupTimeline() {
        List<EventSeed> seedEvents = new ArrayList<>();
        seedEvents.add(new EventSeed(
                "Lễ Dạm Ngõ",
                "Hai gia đình gặp mặt, thống nhất ngày giờ",
                "01 Tháng 05, 2026",
                createDate(2026, Calendar.MAY, 1, 9, 0),
                R.drawable.ic_ring_24
        ));
        seedEvents.add(new EventSeed(
                "Lễ Ăn Hỏi",
                "Chuẩn bị tráp sính lễ và đội bê tráp",
                "20 Tháng 06, 2026",
                createDate(2026, Calendar.JUNE, 20, 9, 30),
                R.drawable.ic_gift_24
        ));
        seedEvents.add(new EventSeed(
                "Lễ Rước Dâu",
                "Xe rước dâu, đội hình nhà trai xuất phát",
                "20 Tháng 11, 2026",
                createDate(2026, Calendar.NOVEMBER, 20, 7, 0),
                R.drawable.ic_car_24
        ));
        seedEvents.add(new EventSeed(
                "Tiệc Cưới",
                "Đón khách và khai tiệc tại nhà hàng",
                "20 Tháng 11, 2026",
                createDate(2026, Calendar.NOVEMBER, 20, 18, 0),
                R.drawable.ic_food_24
        ));

        List<WeddingEvent> events = buildTimeline(seedEvents, Calendar.getInstance().getTimeInMillis());
        TimelineAdapter adapter = new TimelineAdapter(events);
        binding.rvTimeline.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTimeline.setAdapter(adapter);
    }

    private List<WeddingEvent> buildTimeline(List<EventSeed> seeds, long nowMillis) {
        List<WeddingEvent> events = new ArrayList<>();
        boolean currentAssigned = false;
        long previousEventMillis = nowMillis;

        for (EventSeed seed : seeds) {
            WeddingEvent.Status status;
            int progress = 0;
            long eventMillis = seed.calendar.getTimeInMillis();

            if (eventMillis < nowMillis) {
                status = WeddingEvent.Status.COMPLETED;
                progress = 100;
                previousEventMillis = eventMillis;
            } else if (!currentAssigned) {
                status = WeddingEvent.Status.CURRENT;
                progress = calculateProgress(previousEventMillis, eventMillis, nowMillis);
                currentAssigned = true;
            } else {
                status = WeddingEvent.Status.UPCOMING;
            }

            events.add(new WeddingEvent(
                    seed.title,
                    seed.description,
                    seed.dateLabel,
                    eventMillis,
                    status,
                    progress,
                    seed.iconResId
            ));
        }

        return events;
    }

    private int calculateProgress(long startMillis, long endMillis, long nowMillis) {
        if (endMillis <= startMillis) {
            return 0;
        }
        if (nowMillis <= startMillis) {
            return 0;
        }
        if (nowMillis >= endMillis) {
            return 100;
        }
        return Math.round(((nowMillis - startMillis) * 100f) / (endMillis - startMillis));
    }

    private void startCountdown() {
        Calendar weddingDate = createDate(2026, Calendar.NOVEMBER, 20, 18, 0);
        long millisUntilWedding = Math.max(0L, weddingDate.getTimeInMillis() - System.currentTimeMillis());

        updateCountdown(millisUntilWedding);
        countDownTimer = new CountDownTimer(millisUntilWedding, ONE_MINUTE) {
            @Override
            public void onTick(long millisUntilFinished) {
                if (binding != null) {
                    updateCountdown(millisUntilFinished);
                }
            }

            @Override
            public void onFinish() {
                if (binding != null) {
                    updateCountdown(0L);
                }
            }
        };
        countDownTimer.start();
    }

    private void updateCountdown(long millis) {
        long days = millis / ONE_DAY;
        long hours = (millis % ONE_DAY) / ONE_HOUR;
        long minutes = (millis % ONE_HOUR) / ONE_MINUTE;

        binding.tvCountdownDays.setText(String.valueOf(days));
        binding.tvCountdownHours.setText(String.valueOf(hours));
        binding.tvCountdownMinutes.setText(String.valueOf(minutes));
    }

    private Calendar createDate(int year, int month, int day, int hour, int minute) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, year);
        calendar.set(Calendar.MONTH, month);
        calendar.set(Calendar.DAY_OF_MONTH, day);
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar;
    }

    @Override
    public void onDestroyView() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
        binding.rvTimeline.setAdapter(null);
        binding = null;
        super.onDestroyView();
    }

    private static class EventSeed {
        final String title;
        final String description;
        final String dateLabel;
        final Calendar calendar;
        final int iconResId;

        EventSeed(String title, String description, String dateLabel, Calendar calendar, int iconResId) {
            this.title = title;
            this.description = description;
            this.dateLabel = dateLabel;
            this.calendar = calendar;
            this.iconResId = iconResId;
        }
    }
}

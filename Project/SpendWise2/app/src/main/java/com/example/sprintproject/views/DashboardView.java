package com.example.sprintproject.views;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Switch;
import android.widget.DatePicker;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.charts.BarChartRenderer;
import com.example.sprintproject.charts.ChartFactory;
import com.example.sprintproject.charts.LineChartRenderer;
import com.example.sprintproject.charts.PieChartRenderer;
import com.example.sprintproject.objects.Budget;
import com.example.sprintproject.viewmodels.DashboardViewModel;
import com.example.sprintproject.views.ProfileActivity;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;

import com.example.sprintproject.viewmodels.ReminderViewModel;
import com.example.sprintproject.utils.InAppNotificationManager;
import com.example.sprintproject.utils.NotificationData;

import java.text.NumberFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

public class DashboardView extends Fragment {
    private final Budget.Category[] barOrder = new Budget.Category[] {
            Budget.Category.TRANSPORTATION,
            Budget.Category.FOOD,
            Budget.Category.ENTERTAINMENT,
            Budget.Category.UTILITIES,
            Budget.Category.OTHER
    };
    private DashboardViewModel viewModel;
    private Calendar currentDate;
    private ImageButton calendarBtn;
    private Switch themeToggle;
    // guard to ignore programmatic changes to the theme toggle
    private boolean suppressThemeToggleEvents = false;
    private com.example.sprintproject.viewmodels.ThemeViewModel themeViewModel;
    private TextView totalBudgetText;
    private TextView[] categorySpentTexts;
    private TextView[] categoryRemainingTexts;
    private PieChart pieChart;
    private LineChart lineChart;
    private BarChart barChart;
    // chart renderers (factory-produced)
    private PieChartRenderer pieRenderer;
    private LineChartRenderer lineRenderer;
    private BarChartRenderer barRenderer;
    private Map<Budget.Category, Double> latestSpentMap = new java.util.HashMap<>();
    private Map<Budget.Category, Double> latestRemainingMap = new java.util.HashMap<>();

    public DashboardView() {
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dashboard_fragment, container, false);
        return view;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);
        themeViewModel = new ViewModelProvider(requireActivity())
                .get(com.example.sprintproject.viewmodels.ThemeViewModel.class);
        currentDate = Calendar.getInstance();
        calendarBtn = view.findViewById(R.id.dateSelector);
        themeToggle = view.findViewById(R.id.themeToggle);
        // Defer applying saved state and attaching the listener until
        // view state restoration completes (see onViewStateRestored).
        calendarBtn.setOnClickListener(v -> showDatePicker());

        totalBudgetText = view.findViewById(R.id.totalBudgetText);
        pieChart = view.findViewById(R.id.pieChart);
        lineChart = view.findViewById(R.id.lineChart);

        barChart = view.findViewById(R.id.barChart);
        // create renderers via factory
        pieRenderer = ChartFactory.getPieRenderer();
        lineRenderer = ChartFactory.getLineRenderer();
        barRenderer = ChartFactory.getBarRenderer();

        // initial render (empty)
        barRenderer.render(barChart, latestSpentMap, latestRemainingMap, barOrder);

        initializeCategoryViews(view);

        viewModel.getTotalBudget().observe(getViewLifecycleOwner(),
                this::updateTotalBudget);

        viewModel.getSpentByCategory().observe(getViewLifecycleOwner(), map -> {
            latestSpentMap = (map == null) ? new java.util.HashMap<>() : map;
            updateSpentByCategory(latestSpentMap); // your existing labels
            barRenderer.render(barChart, latestSpentMap, latestRemainingMap, barOrder);
        });

        viewModel.getRemainingByCategory().observe(getViewLifecycleOwner(), map -> {
            latestRemainingMap = (map == null) ? new java.util.HashMap<>() : map;
            updateRemainingByCategory(latestRemainingMap); // your existing labels
            barRenderer.render(barChart, latestSpentMap, latestRemainingMap, barOrder);
        });

        viewModel.getPieData()
                .observe(getViewLifecycleOwner(), map -> pieRenderer.render(pieChart, map));
        viewModel.getSpendingByDay()
                .observe(getViewLifecycleOwner(), dayMap -> lineRenderer.render(lineChart, dayMap));

        viewModel.loadDashboardData();

        Button logOutButton = view.findViewById(R.id.logOutButton);
        Button profileButton = view.findViewById(R.id.profileButton);

        viewModel.getMissedExpenseReminder().observe(getViewLifecycleOwner(), reminder -> {
            if (reminder == null) {
                return;
            }
            showMissedExpenseNotification(reminder);
        });

        viewModel.getLogoutEvent().observe(getViewLifecycleOwner(), loggedOut -> {
            if (Boolean.TRUE.equals(loggedOut)) {
                // reset local theme preference on logout so next user starts with default
                try {
                    themeViewModel.resetLocalPreference();
                } catch (Exception ignored) {
                }

                Intent intent = new Intent(requireActivity(), LoginView.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                requireActivity().finish();
            }
        });

        logOutButton.setOnClickListener(v -> viewModel.logout());

        profileButton.setOnClickListener(v -> {
            Intent intent = new Intent(requireActivity(), ProfileActivity.class);
            startActivity(intent);
        });
    }

    @Override
    public void onViewStateRestored(Bundle savedInstanceState) {
        super.onViewStateRestored(savedInstanceState);
        // Prevent the listener from reacting to the programmatic setChecked
        suppressThemeToggleEvents = true;
        applySavedThemeToToggle();
        suppressThemeToggleEvents = false;

        // Attach listener after state restoration so only user interactions trigger it
        themeToggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (suppressThemeToggleEvents) {
                return;
            }
            // isChecked true -> Light mode selected
            int desiredMode = isChecked
                    ? androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO
                    : androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES;
            int currentMode = androidx.appcompat.app.AppCompatDelegate.getDefaultNightMode();
            // only change mode if different to avoid unnecessary recreates
            if (currentMode != desiredMode) {
                try {
                    androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(desiredMode);
                } catch (Exception ignored) {
                }
            }
            // persist via ThemeViewModel (local + remote if logged-in)
            String uid = null;
            try {
                com.google.firebase.auth.FirebaseUser user = com.google.firebase.auth.FirebaseAuth.getInstance()
                        .getCurrentUser();
                if (user != null)
                    uid = user.getUid();
            } catch (Exception ignored) {
            }
            try {
                if (themeViewModel != null) {
                    themeViewModel.saveTheme(uid, isChecked);
                } else {
                    saveThemePreference(isChecked);
                }
            } catch (Exception ignored) {
                saveThemePreference(isChecked);
            }
        });
    }

    private void saveThemePreference(boolean lightSelected) {
        // persist locally for now
        try {
            android.content.Context ctx = requireContext().getApplicationContext();
            android.content.SharedPreferences prefs = ctx.getSharedPreferences("spendwise_prefs", ctx.MODE_PRIVATE);
            prefs.edit().putBoolean("pref_light_theme", lightSelected).apply();
        } catch (Exception ignored) {
        }
    }

    private void applySavedThemeToToggle() {
        try {
            android.content.Context ctx = requireContext().getApplicationContext();
            android.content.SharedPreferences prefs = ctx.getSharedPreferences("spendwise_prefs", ctx.MODE_PRIVATE);
            // default to light mode for first-time users
            boolean light = prefs.getBoolean("pref_light_theme", true);
            // if light true -> toggle checked; do NOT call setDefaultNightMode here
            // to avoid triggering recreation loops — theme is applied in ScreensView.
            themeToggle.setChecked(light);
        } catch (Exception ignored) {
        }
    }

    private void initializeCategoryViews(View view) {

        categorySpentTexts = new TextView[] {
                view.findViewById(R.id.foodSpentText),
                view.findViewById(R.id.transportationSpentText),
                view.findViewById(R.id.entertainmentSpentText),
                view.findViewById(R.id.utilitiesSpentText),
                view.findViewById(R.id.otherSpentText)
        };

        categoryRemainingTexts = new TextView[] {
                view.findViewById(R.id.foodRemainingText),
                view.findViewById(R.id.transportationRemainingText),
                view.findViewById(R.id.entertainmentRemainingText),
                view.findViewById(R.id.utilitiesRemainingText),
                view.findViewById(R.id.otherRemainingText)
        };
    }

    private void updateTotalBudget(Double total) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
        totalBudgetText.setText(format.format(total));
    }

    private void updateSpentByCategory(Map<Budget.Category, Double> spentMap) {
        Budget.Category[] categories = Budget.Category.values();
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);

        for (int i = 0; i < categories.length; i++) {
            Double spent = spentMap.get(categories[i]);
            if (spent != null && categorySpentTexts[i] != null) {
                String spentText = format.format(spent);
                categorySpentTexts[i].setText(spentText);

                if (spent > 0) {
                    categorySpentTexts[i].setTextColor(
                            getResources().getColor(R.color.colorExpense));
                }
            }
        }
    }

    private void updateRemainingByCategory(Map<Budget.Category, Double> remainingMap) {
        Budget.Category[] categories = Budget.Category.values();
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);

        for (int i = 0; i < categories.length; i++) {
            Double remaining = remainingMap.get(categories[i]);
            if (remaining != null && categoryRemainingTexts[i] != null) {
                String remainingText = format.format(remaining);
                categoryRemainingTexts[i].setText(remainingText);

                if (remaining < 0) {
                    categoryRemainingTexts[i].setTextColor(
                            getResources().getColor(R.color.colorNegative));
                } else {
                    categoryRemainingTexts[i].setTextColor(
                            getResources().getColor(R.color.colorPositive));
                }
            }
        }
    }

    private void showDatePicker() {
        int year = currentDate.get(Calendar.YEAR);
        int month = currentDate.get(Calendar.MONTH);
        int day = currentDate.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int selectedYear,
                            int selectedMonth, int selectedDay) {
                        currentDate.set(Calendar.YEAR, selectedYear);
                        currentDate.set(Calendar.MONTH, selectedMonth);
                        currentDate.set(Calendar.DAY_OF_MONTH, selectedDay);

                        Date selectedDate = currentDate.getTime();
                        viewModel.setDate(selectedDate);
                    }
                },
                year,
                month,
                day);

        datePickerDialog.show();
    }

    private void showMissedExpenseNotification(ReminderViewModel reminder) {
        NotificationData data = new NotificationData(
                reminder.getId(),
                reminder.getTitle(),
                reminder.getMessage(),
                NotificationData.Type.MISSED_EXPENSE,
                reminder.hasAction() ? reminder.getActionLabel() : null,
                reminder.hasAction()
                        ? (context, notificationData) -> {
                            // TODO: Replace ExpenseLogActivity.class with your actual logging screen
                            Intent intent = new Intent(context, ExpenseLogView.class);
                            context.startActivity(intent);
                        }
                        : null);

        InAppNotificationManager
                .getInstance()
                .enqueue(requireContext(), data);
    }

}
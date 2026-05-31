package com.example.studyflow.ui.calendar;

import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.example.studyflow.data.model.Deadline;
import com.example.studyflow.databinding.SheetStatisticsBinding;
import java.util.*;

public class StatisticsSheet extends BottomSheetDialogFragment {
    private SheetStatisticsBinding binding;
    private List<Deadline> deadlines;

    public static StatisticsSheet newInstance(List<Deadline> deadlines) {
        StatisticsSheet sheet = new StatisticsSheet();
        sheet.deadlines = deadlines;
        return sheet;
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = SheetStatisticsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.toggleGroupRange.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                updateStatistics(checkedId);
            }
        });

        // Default to week
        updateStatistics(binding.btnWeek.getId());
    }

    private void updateStatistics(int checkedId) {
        if (deadlines == null) return;

        Calendar cal = Calendar.getInstance();
        
        // Reset to start of period
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        if (checkedId == binding.btnWeek.getId()) {
            cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        } else if (checkedId == binding.btnMonth.getId()) {
            cal.set(Calendar.DAY_OF_MONTH, 1);
        } else if (checkedId == binding.btnYear.getId()) {
            cal.set(Calendar.DAY_OF_YEAR, 1);
        }
        
        Date startDate = cal.getTime();

        int total = 0;
        int done = 0;
        int todo = 0;

        for (Deadline d : deadlines) {
            if (d.getDueDate() == null) continue;
            Date due = d.getDueDate().toDate();
            
            if (!due.before(startDate)) {
                total++;
                if ("DONE".equals(d.getStatus())) {
                    done++;
                } else {
                    todo++;
                }
            }
        }

        binding.tvTotalCount.setText(String.valueOf(total));
        binding.tvDoneCount.setText(String.valueOf(done));
        binding.tvTodoCount.setText(String.valueOf(todo));

        int rate = total > 0 ? (done * 100 / total) : 0;
        binding.tvCompletionRate.setText("Tỷ lệ hoàn thành: " + rate + "%");
        
        // Update Chart
        binding.pieChart.setData(done, total);
        binding.tvChartCenter.setText(rate + "%");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

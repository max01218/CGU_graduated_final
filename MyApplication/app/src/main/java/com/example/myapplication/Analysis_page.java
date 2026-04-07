package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.DefaultAxisValueFormatter;
import com.github.mikephil.charting.formatter.IAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import com.github.mikephil.charting.listener.OnChartGestureListener;
import com.github.mikephil.charting.listener.OnChartValueSelectedListener;

import java.util.ArrayList;
import java.util.Map;

public class Analysis_page extends AppCompatActivity {

    private LineChart lineChart;

    Button return_button;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analysis_page);

        lineChart = findViewById(R.id.lineChart);
        return_button = findViewById(R.id.return_button);

        lineChart.setDragEnabled(true);
        lineChart.setScaleEnabled(false);

        ArrayList<Entry> yValues = new ArrayList<>();

        yValues.add(new Entry(0, 10f));
        yValues.add(new Entry(1, 30f));
        yValues.add(new Entry(2, 50f));
        yValues.add(new Entry(3, 45f));
        yValues.add(new Entry(4, 65f));
        yValues.add(new Entry(5, 55f));
        yValues.add(new Entry(6, 60f));

        LineDataSet set1 = new LineDataSet(yValues, "Data Set1");
        set1.setFillAlpha(110);

        Description description = new Description();
        description.setText("");
        lineChart.setDescription(description);

        set1.setColor(Color.parseColor("#EC7272"));
        set1.setLineWidth(3f);
        set1.setValueTextSize(0f);

        ArrayList<ILineDataSet> dataSets = new ArrayList<>();
        dataSets.add(set1);

        LineData data = new LineData(dataSets);
        lineChart.setData(data);

        String[] values = {"8/20", "8/24", "8/27", "9/1", "9/4", "9/9", "9/12"};
        XAxis xAxis = lineChart.getXAxis();
//        xAxis.setValueFormatter(new MyXAxisValueFormatter(values));
//        xAxis.setGranularity(1);
        xAxis.setPosition(XAxis.XAxisPosition.BOTH_SIDED);


        return_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(Analysis_page.this, Main_page.class));
            }
        });
    }

    public class MyXAxisValueFormatter extends ValueFormatter implements IAxisValueFormatter{
        private String[] mValues;
        public MyXAxisValueFormatter(String[] values){
            this.mValues = values;
        }

        @Override
        public String getFormattedValue(float value, AxisBase axis) {
            return mValues[(int)value];
        }
    }
}
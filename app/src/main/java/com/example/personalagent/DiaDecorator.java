package com.example.personalagent;

import android.graphics.drawable.ColorDrawable;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;

import com.prolificinteractive.materialcalendarview.*;

import java.util.HashSet;

public class DiaDecorator implements DayViewDecorator {

    private HashSet<CalendarDay> dias;
    private int color;

    public DiaDecorator(HashSet<CalendarDay> dias, int color) {
        this.dias = dias;
        this.color = color;
    }

    @Override
    public boolean shouldDecorate(CalendarDay day) {
        return dias.contains(day);
    }

    @Override
    public void decorate(DayViewFacade view) {
        view.setBackgroundDrawable(new ColorDrawable(color));
        view.addSpan(new ForegroundColorSpan(0xFFFFFFFF)); // texto blanco
    }
}
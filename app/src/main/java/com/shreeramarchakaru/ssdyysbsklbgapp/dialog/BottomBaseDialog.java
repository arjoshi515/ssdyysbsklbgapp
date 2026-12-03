package com.shreeramarchakaru.ssdyysbsklbgapp.dialog;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class BottomBaseDialog extends BottomSheetDialogFragment {

    @Override
    public void show(@NonNull FragmentManager manager, String tag) {

        try {

            FragmentTransaction ft = manager.beginTransaction();

            ft.add(this, tag);

            ft.commitAllowingStateLoss();

        } catch (Exception e) {

            LogUtils.INSTANCE.logException(e);

        }

    }


    public void dialogSettings() {

        try {

            if (getDialog() != null) {

                Window window = getDialog().getWindow();

                if (window != null) {

                    window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

                }

                getDialog().setCanceledOnTouchOutside(true);

                getDialog().setCancelable(true);

                getDialog().setOnKeyListener((dialog, keyCode, event) -> keyCode == 4);

            }

        } catch (Exception e) {

            LogUtils.INSTANCE.logException(e);

        }

    }

    public String getString(String key, Bundle bundle) {

        if (bundle == null)
            return "";

        String s = bundle.getString(key);

        return (s == null) ? "" : s;

    }

    public int getInt(String key, Bundle bundle, int defaultValue) {

        if (bundle == null)
            return 0;

        return bundle.getInt(key, defaultValue);

    }

    public boolean getBoolean(String key, Bundle bundle, boolean defaultValue) {

        if (bundle == null)
            return defaultValue;

        return bundle.getBoolean(key, defaultValue);

    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        //No call for super(). Bug on API Level > 11.
    }

    public void closeDialog() {

        try {

            this.dismissAllowingStateLoss();

        } catch (Exception e) {

            LogUtils.INSTANCE.logException(e);

        }

    }

    public String getCurrentDate() {
        Calendar cal = Calendar.getInstance(Locale.ENGLISH);
        SimpleDateFormat format1 = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);
        return format1.format(cal.getTime());
    }

}

package com.shreeramarchakaru.gysrayarmattapp.dialog;

import android.content.DialogInterface;
import android.content.DialogInterface.OnKeyListener;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.shreeramarchakaru.gysrayarmattapp.R;
import com.shreeramarchakaru.gysrayarmattapp.databinding.PopupAppupdateBinding;
import com.shreeramarchakaru.gysrayarmattapp.utils.LogUtils;

import org.json.JSONObject;

public class AppUpdateDialog extends DialogFragment {

    private PopupAppupdateBinding rBinding;
    private IUpdateCallback mCallback;
    public static boolean networkPopupDisplayed;

    public static AppUpdateDialog newInstance(Bundle bundle) {
        AppUpdateDialog messageDialog = new AppUpdateDialog();
        messageDialog.setArguments(bundle);
        return messageDialog;
    }

    public void setIUpdateCallback(IUpdateCallback aCallback) {
        mCallback = aCallback;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        networkPopupDisplayed = true;
        rBinding = PopupAppupdateBinding.inflate(inflater, container, false);

        // Remove title bar and make window background transparent for rounded corners
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().requestFeature(Window.FEATURE_NO_TITLE);
            getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        if (getDialog() != null) {
            getDialog().setCanceledOnTouchOutside(false);
            getDialog().setCancelable(false);

            // Block hardware back button press
            getDialog().setOnKeyListener(new OnKeyListener() {
                @Override
                public boolean onKey(DialogInterface dialog, int keyCode, KeyEvent event) {
                    return keyCode == KeyEvent.KEYCODE_BACK;
                }
            });
        }

        final Bundle mArgs = getArguments();
        final String showskip = (mArgs != null) ? mArgs.getString("showskip") : "false";

        // Action Click Listeners
        rBinding.tvUpdateOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                processUserAction(showskip, view.getId());
            }
        });

        rBinding.ivClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                processUserAction(showskip, view.getId());
            }
        });

        rBinding.tvUpdateCancel.setVisibility(
                "true".equalsIgnoreCase(showskip) ? View.VISIBLE : View.GONE);

        rBinding.tvUpdateCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                processUserAction(showskip, view.getId());
            }
        });

        // Parse JSON content safely
        if (mArgs != null && mArgs.containsKey("jsonObject")) {
            try {
                JSONObject jsonObject = new JSONObject(mArgs.getString("jsonObject"));

                String title = jsonObject.optString("title", "").trim();
                if (!title.isEmpty()) {
                    rBinding.tvTitle.setText(title);
                }

                String description = jsonObject.optString("description", "").trim();
                if (!description.isEmpty()) {
                    rBinding.tvMessage.setText(description);
                }

                String skipButtonText = jsonObject.optString("skipbuttontext", "").trim();
                if (!skipButtonText.isEmpty()) {
                    rBinding.tvUpdateCancel.setText(skipButtonText);
                }

                String buttonText = jsonObject.optString("buttontext", "").trim();
                if (!buttonText.isEmpty()) {
                    rBinding.tvUpdateOk.setText(buttonText);
                }

            } catch (Exception e) {
                LogUtils.INSTANCE.logException(e);
            }
        }

        return rBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Dynamically set dialog width to 85% of screen width so it renders properly across all devices
        if (getDialog() != null && getDialog().getWindow() != null) {
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.85);
            getDialog().getWindow().setLayout(width, WindowManager.LayoutParams.WRAP_CONTENT);
        }
    }

    private void processUserAction(String mandatory, int id) {
        try {
            dismiss();
            if (mCallback != null) {
                mCallback.onUserAction(mandatory, id);
            }
        } catch (Exception e) {
            LogUtils.INSTANCE.logException(e);
        }
    }

    public interface IUpdateCallback {
        void onUserAction(String mandatory, int id);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        networkPopupDisplayed = false;
        rBinding = null;
    }
}
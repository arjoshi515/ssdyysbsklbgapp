package com.shreeramarchakaru.ssdyysbsklbgapp.dialog;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.FitCenter;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.shreeramarchakaru.ssdyysbsklbgapp.BaseActivity;
import com.shreeramarchakaru.ssdyysbsklbgapp.DeeplinkHandler;
import com.shreeramarchakaru.ssdyysbsklbgapp.R;
import com.shreeramarchakaru.ssdyysbsklbgapp.data.popup.PopupBannerStore;
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Home popup banner. Outside tap does not dismiss.
 * Close button is shown when {@code closeBtn} is true; tapping it dismisses
 * and marks the {@code banner_id} consumed so it does not appear again.
 * Banner image click proceeds (typically STARTJAPA).
 */
public class HomeBannerDialog extends DialogFragment {

    private BaseActivity mActivity;

    private AppCompatImageView ivBanner;

    public static HomeBannerDialog newInstance() {

        return new HomeBannerDialog();

    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);

        mActivity = (BaseActivity) context;

    }

    @Override
    public void show(@NonNull FragmentManager appHomeBannerManager, String tag) {

        try {

            FragmentTransaction appHomeBannerFt = appHomeBannerManager.beginTransaction();

            appHomeBannerFt.add(this, tag);

            appHomeBannerFt.commitAllowingStateLoss();

        } catch (Exception e) {

            LogUtils.INSTANCE.logException(e);

        }

    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        Bundle bundle = getArguments() != null ? getArguments() : new Bundle();

        String imageUrl = bundle.getString("imageUrl");
        String data = bundle.getString("data");
        boolean closeBtn = bundle.getBoolean("closeBtn", false);
        if (!closeBtn) {
            String rawClose = bundle.getString("closeBtn");
            closeBtn = "T".equalsIgnoreCase(rawClose)
                    || "true".equalsIgnoreCase(rawClose)
                    || "1".equals(rawClose);
        }
        final String updatedAt = bundle.getString("updatedAt", "");

        View homeBannerView = inflater.inflate(R.layout.popoup_home_banner, container, false);

        if (getDialog() != null) {

            Window homeBannerWindow = getDialog().getWindow();

            if (homeBannerWindow != null) {

                homeBannerWindow.requestFeature(Window.FEATURE_NO_TITLE);

                homeBannerWindow.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

                homeBannerWindow.getAttributes().windowAnimations = R.style.DialogAnimation;

            }

            getDialog().setCanceledOnTouchOutside(false);

            getDialog().setCancelable(false);

            getDialog().setOnKeyListener((dialog, keyCode, event) -> keyCode == 4);

        }

        View ivClose = homeBannerView.findViewById(R.id.ivClose);
        if (closeBtn) {
            ivClose.setVisibility(View.VISIBLE);
            ivClose.setOnClickListener(v -> {
                markBannerConsumed(data, bundle.getString("banner_id"));
                HomeBannerDialog.this.dismissAllowingStateLoss();
            });
        } else {
            ivClose.setVisibility(View.GONE);
        }

        ivBanner = homeBannerView.findViewById(R.id.ivBanner);
        ivBanner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    JSONObject object = new JSONObject(data != null ? data : "{}");
                    LogUtils.INSTANCE.logE("Banner", "Popup Banner " + object);
                    String link = object.optString("linkurl");
                    if (TextUtils.isEmpty(link)) {
                        link = object.optString("deeplinkurl");
                        if (!TextUtils.isEmpty(link)) {
                            object.put("linkurl", link);
                        }
                    }
                    if (!object.has("from_banner")) {
                        object.put("from_banner", true);
                    }
                    if (!TextUtils.isEmpty(object.optString("linkurl"))) {
                        DeeplinkHandler.INSTANCE.handle(mActivity, object);
                    }
                    HomeBannerDialog.this.dismissAllowingStateLoss();
                } catch (JSONException e) {
                    LogUtils.INSTANCE.logException(e);
                }
            }
        });
        // Consume outside / dimmed area taps — do not dismiss
        homeBannerView.findViewById(R.id.flPopupRoot).setOnClickListener(v -> { /* no-op */ });
        homeBannerView.findViewById(R.id.cardBanner).setOnClickListener(v -> { /* consume */ });
        RequestOptions requestOptions = new RequestOptions();
        requestOptions = requestOptions.transforms(new FitCenter(), new RoundedCorners(12));

        if (imageUrl != null && !imageUrl.isEmpty())
            try {
                Glide.with(mActivity).load(imageUrl).apply(requestOptions).into(ivBanner);
            } catch (Exception e) {
                LogUtils.INSTANCE.logException(e);
            }

        return homeBannerView;

    }

    @Override
    public void onResume() {

        super.onResume();

        if (getDialog() != null && getDialog().getWindow() != null && getView() != null) {
            getDialog().getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
            getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

            android.util.DisplayMetrics metrics = getResources().getDisplayMetrics();
            View card = getView().findViewById(R.id.cardBanner);
            if (card != null && card.getLayoutParams() instanceof android.widget.FrameLayout.LayoutParams) {
                android.widget.FrameLayout.LayoutParams lp =
                        (android.widget.FrameLayout.LayoutParams) card.getLayoutParams();
                lp.width = (int) (metrics.widthPixels * 0.70f);
                lp.height = (int) (metrics.heightPixels * 0.60f);
                lp.gravity = android.view.Gravity.BOTTOM | android.view.Gravity.END;
                card.setLayoutParams(lp);
            }
        }

    }

    private void markBannerConsumed(String dataJson, String extraBannerId) {
        try {
            String bannerId = extraBannerId;
            if (TextUtils.isEmpty(bannerId) && !TextUtils.isEmpty(dataJson)) {
                JSONObject object = new JSONObject(dataJson);
                bannerId = object.optString("banner_id");
                if (TextUtils.isEmpty(bannerId)) {
                    bannerId = object.optString("imageurl");
                }
            }
            if (!TextUtils.isEmpty(bannerId) && getContext() != null) {
                PopupBannerStore.markConsumed(requireContext(), bannerId);
            }
        } catch (JSONException e) {
            LogUtils.INSTANCE.logException(e);
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
    }
}

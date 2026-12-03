package com.shreeramarchakaru.ssdyysbsklbgapp.common;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.shreeramarchakaru.ssdyysbsklbgapp.DeepLinking;
import com.shreeramarchakaru.ssdyysbsklbgapp.R;
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils;

import org.json.JSONObject;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Locale;

/**
 * Renders push notifications and feeds the Push Notification Inbox screen
 * (tapping a notification routes through DeepLinking -> DeeplinkHandler using
 * linktype 1-5, same as any other menu/feed item).
 */
public class NotificationRenderer {

    private final Context mContext;

    private NotificationManagerCompat mNotificationManager;

    private static final String MESSAGE = "message";

    public NotificationRenderer(Context aContext) {
        mContext = aContext;
    }

    public void render(JSONObject aRemoteMessage) {
        try {
            LogUtils.INSTANCE.logE("Remote message is--", aRemoteMessage.toString());
            showNotification(aRemoteMessage);
        } catch (Exception e) {
            LogUtils.INSTANCE.logException(e);
        }
    }

    private void showNotification(JSONObject jsonObject) {

        try {

            mNotificationManager = NotificationManagerCompat.from(mContext);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

                String fetchArtUrl = null;

                if (jsonObject.optString("type").equalsIgnoreCase("image")) {
                    fetchArtUrl = jsonObject.optString("imagepath");
                }

                NotificationManager notificationManager = (NotificationManager)
                        mContext.getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);

                NotificationChannel notificationChannel = new NotificationChannel("Notification",
                        "First Notification", NotificationManager.IMPORTANCE_HIGH);
                notificationChannel.setName("Notification Channel");
                notificationChannel.enableLights(true);
                notificationChannel.setLightColor(Color.RED);
                notificationChannel.setShowBadge(true);
                notificationChannel.enableVibration(true);
                notificationChannel.setVibrationPattern(new long[]{100, 200, 300, 400, 500, 400, 300, 200, 400});
                notificationChannel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
                notificationManager.createNotificationChannel(notificationChannel);

                Notification.Builder notification = new Notification.Builder(mContext, notificationChannel.getId());
                notification.setChannelId(notificationChannel.getId());
                notification.setSmallIcon(R.mipmap.ic_launcher);
                notification.setColor(ContextCompat.getColor(mContext, R.color.red));
                notification.setContentText(jsonObject.optString(MESSAGE));
                notification.setContentTitle(jsonObject.optString("title"));
                notification.setAutoCancel(true);

                Notification.BigTextStyle bigPictureStyle = new Notification.BigTextStyle();
                bigPictureStyle.bigText(jsonObject.optString(MESSAGE));
                notification.setStyle(bigPictureStyle);

                updateBadgeCount(jsonObject, notification);

                notification.setContentIntent(createContentIntent(jsonObject));

                if (fetchArtUrl != null) {
                    fetchBitmapFromGlide(fetchArtUrl, jsonObject.optString(MESSAGE), notification,
                            notificationId(jsonObject));
                    return;
                }

                notificationManager.notify(notificationId(jsonObject), notification.build());

                return;
            }

            Notification notification = createNotification(jsonObject);

            if (notification != null) {
                notification.flags = Notification.FLAG_AUTO_CANCEL;
                if (ActivityCompat.checkSelfPermission(mContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    // TODO: Consider calling
                    //    ActivityCompat#requestPermissions
                    // here to request the missing permissions, and then overriding
                    //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                    //                                          int[] grantResults)
                    // to handle the case where the user grants the permission. See the documentation
                    // for ActivityCompat#requestPermissions for more details.
                    return;
                }
                mNotificationManager.notify(notificationId(jsonObject), notification);
            }

        } catch (Exception e) {
            LogUtils.INSTANCE.logException(e);
        }
    }

    private Notification createNotification(JSONObject jsonObject) {

        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(mContext, "Notification");

        try {

            String fetchArtUrl = null;

            if (jsonObject.optString("type").equalsIgnoreCase("image")) {
                fetchArtUrl = jsonObject.optString("imagepath");
            }

            NotificationCompat.BigTextStyle bigTextStyle = new NotificationCompat.BigTextStyle();
            bigTextStyle.bigText(jsonObject.optString(MESSAGE));

            notificationBuilder
                    .setStyle(bigTextStyle)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setColor(ContextCompat.getColor(mContext, R.color.red))
                    .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                    .setUsesChronometer(false)
                    .setContentIntent(createContentIntent(jsonObject))
                    .setContentTitle(jsonObject.optString("title"))
                    .setContentText(jsonObject.optString(MESSAGE));

            if (fetchArtUrl != null) {
                fetchBitmapFromGlide(fetchArtUrl, jsonObject.optString(MESSAGE), notificationBuilder,
                        notificationId(jsonObject));
                return null;
            }

            return notificationBuilder.build();
        } catch (Exception e) {
            LogUtils.INSTANCE.logException(e);
        }
        return notificationBuilder.build();
    }

    private void updateBadgeCount(JSONObject jsonObject, Notification.Builder notification) {
        if (jsonObject.has("badge")) {
            try {
                String badge = jsonObject.optString("badge").trim();
                if (badge.length() > 0) {
                    notification.setNumber(Integer.parseInt(badge));
                }
            } catch (Exception e) {
                LogUtils.INSTANCE.logException(e);
            }
        }
    }

    private int getCustomSystemTime() {
        DateFormat dateFormat = new SimpleDateFormat("ddHHmmss", Locale.ENGLISH);
        java.util.Date date = new java.util.Date();
        return Integer.parseInt(dateFormat.format(date));
    }

    /** Stable tray id so the same notifyid updates one notification instead of stacking. */
    private int notificationId(JSONObject jsonObject) {
        String id = jsonObject.optString("notifyid");
        if (id == null || id.trim().isEmpty()) {
            id = jsonObject.optString("id");
        }
        if (id == null || id.trim().isEmpty()) {
            return getCustomSystemTime();
        }
        return id.hashCode();
    }

    private PendingIntent createContentIntent(JSONObject jsonObject) {

        Intent openUI = new Intent(mContext, DeepLinking.class);
        openUI.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        openUI.putExtra("data", jsonObject.toString());
        openUI.putExtra("pushdata", jsonObject.toString());

        int requestCode = notificationId(jsonObject);
        return PendingIntent.getActivity(mContext, requestCode, openUI,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private void fetchBitmapFromGlide(final String bitmapUrl, String message,
                                       final NotificationCompat.Builder builder, final int notifyId) {
        try {
            Glide.with(mContext)
                    .asBitmap()
                    .load(bitmapUrl)
                    .into(new CustomTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                            postCompatNotification(builder, notifyId);
                        }

                        @Override
                        public void onLoadFailed(@Nullable Drawable errorDrawable) {
                            postCompatNotification(builder, notifyId);
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                        }
                    });
        } catch (Exception e) {
            LogUtils.INSTANCE.logException(e);
            postCompatNotification(builder, notifyId);
        }
    }

    private void fetchBitmapFromGlide(final String bitmapUrl, String message,
                                       final Notification.Builder builder, final int notifyId) {
        try {
            Glide.with(mContext)
                    .asBitmap()
                    .load(bitmapUrl)
                    .into(new CustomTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                            Notification.BigPictureStyle bigPictureStyle = new Notification.BigPictureStyle();
                            bigPictureStyle.bigPicture(resource);
                            bigPictureStyle.setSummaryText(message);
                            builder.setStyle(bigPictureStyle);
                            postPlatformNotification(builder, notifyId);
                        }

                        @Override
                        public void onLoadFailed(@Nullable Drawable errorDrawable) {
                            postPlatformNotification(builder, notifyId);
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                        }
                    });
        } catch (Exception e) {
            LogUtils.INSTANCE.logException(e);
            postPlatformNotification(builder, notifyId);
        }
    }

    private void postCompatNotification(NotificationCompat.Builder builder, int notifyId) {
        try {
            Notification notification = builder.build();
            notification.flags = Notification.FLAG_AUTO_CANCEL;
            if (ActivityCompat.checkSelfPermission(mContext, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                return;
            }
            mNotificationManager.notify(notifyId, notification);
        } catch (Exception e) {
            LogUtils.INSTANCE.logException(e);
        }
    }

    private void postPlatformNotification(Notification.Builder builder, int notifyId) {
        try {
            Notification notification = builder.build();
            notification.flags = Notification.FLAG_AUTO_CANCEL;
            if (ActivityCompat.checkSelfPermission(mContext, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                return;
            }
            NotificationManager notificationManager = (NotificationManager)
                    mContext.getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);
            if (notificationManager != null) {
                notificationManager.notify(notifyId, notification);
            }
        } catch (Exception e) {
            LogUtils.INSTANCE.logException(e);
        }
    }
}

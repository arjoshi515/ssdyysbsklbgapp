package com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.R;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.BR;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.view.View;
@SuppressWarnings("unchecked")
public class ItemJapaBindingImpl extends ItemJapaBinding  {

    @Nullable
    private static final androidx.databinding.ViewDataBinding.IncludedLayouts sIncludes;
    @Nullable
    private static final android.util.SparseIntArray sViewsWithIds;
    static {
        sIncludes = null;
        sViewsWithIds = new android.util.SparseIntArray();
        sViewsWithIds.put(R.id.tvJapaTracked, 7);
        sViewsWithIds.put(R.id.llActionHint, 8);
    }
    // views
    @NonNull
    private final com.google.android.material.card.MaterialCardView mboundView0;
    // variables
    // values
    // listeners
    // Inverse Binding Event Handlers

    public ItemJapaBindingImpl(@Nullable androidx.databinding.DataBindingComponent bindingComponent, @NonNull View root) {
        this(bindingComponent, root, mapBindings(bindingComponent, root, 9, sIncludes, sViewsWithIds));
    }
    private ItemJapaBindingImpl(androidx.databinding.DataBindingComponent bindingComponent, View root, Object[] bindings) {
        super(bindingComponent, root, 0
            , (android.widget.LinearLayout) bindings[8]
            , (com.google.android.material.progressindicator.LinearProgressIndicator) bindings[5]
            , (android.widget.TextView) bindings[6]
            , (android.widget.TextView) bindings[1]
            , (android.widget.TextView) bindings[7]
            , (android.widget.TextView) bindings[4]
            , (android.widget.TextView) bindings[2]
            , (android.widget.TextView) bindings[3]
            );
        this.mboundView0 = (com.google.android.material.card.MaterialCardView) bindings[0];
        this.mboundView0.setTag(null);
        this.progressBar.setTag(null);
        this.tvContinueHint.setTag(null);
        this.tvJapaName.setTag(null);
        this.tvMantra.setTag(null);
        this.tvProgress.setTag(null);
        this.tvStatus.setTag(null);
        setRootTag(root);
        // listeners
        invalidateAll();
    }

    @Override
    public void invalidateAll() {
        synchronized(this) {
                mDirtyFlags = 0x2L;
        }
        requestRebind();
    }

    @Override
    public boolean hasPendingBindings() {
        synchronized(this) {
            if (mDirtyFlags != 0) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean setVariable(int variableId, @Nullable Object variable)  {
        boolean variableSet = true;
        if (BR.japa == variableId) {
            setJapa((com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem) variable);
        }
        else {
            variableSet = false;
        }
            return variableSet;
    }

    public void setJapa(@Nullable com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem Japa) {
        this.mJapa = Japa;
        synchronized(this) {
            mDirtyFlags |= 0x1L;
        }
        notifyPropertyChanged(BR.japa);
        super.requestRebind();
    }

    @Override
    protected boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
        }
        return false;
    }

    @Override
    protected void executeBindings() {
        long dirtyFlags = 0;
        synchronized(this) {
            dirtyFlags = mDirtyFlags;
            mDirtyFlags = 0;
        }
        com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem japa = mJapa;
        java.lang.String japaIsStartedTvStatusAndroidStringStatusInProgressTvStatusAndroidStringStatusNotStarted = null;
        int japaCurrentCount = 0;
        java.lang.String japaIsCompletedTvStatusAndroidStringCompletedJapaIsStartedTvStatusAndroidStringStatusInProgressTvStatusAndroidStringStatusNotStarted = null;
        java.lang.String japaName = null;
        int japaIsCompletedTvStatusAndroidColorWhiteTvStatusAndroidColorPrimaryAccent = 0;
        java.lang.String japaIsStartedJapaIsCompletedBooleanFalseTvContinueHintAndroidStringHintTapToContinueJapaIsCompletedTvContinueHintAndroidStringHintCompletedTvContinueHintAndroidStringHintTapToStart = null;
        boolean japaIsStarted = false;
        java.lang.String japaMantra = null;
        java.lang.String japaIsCompletedTvContinueHintAndroidStringHintCompletedTvContinueHintAndroidStringHintTapToStart = null;
        boolean japaIsCompleted = false;
        boolean JapaIsCompleted1 = false;
        boolean japaIsStartedJapaIsCompletedBooleanFalse = false;
        java.lang.String tvProgressAndroidStringLabelProgressFractionJapaCurrentCountJapaTargetCount = null;
        int japaTargetCount = 0;
        android.graphics.drawable.Drawable japaIsCompletedTvStatusAndroidDrawableBgCompletedTvStatusAndroidDrawableBgBadgePrimary = null;

        if ((dirtyFlags & 0x3L) != 0) {



                if (japa != null) {
                    // read japa.currentCount
                    japaCurrentCount = japa.getCurrentCount();
                    // read japa.name
                    japaName = japa.getName();
                    // read japa.isStarted
                    japaIsStarted = japa.isStarted();
                    // read japa.mantra
                    japaMantra = japa.getMantra();
                    // read japa.isCompleted
                    JapaIsCompleted1 = japa.isCompleted();
                    // read japa.targetCount
                    japaTargetCount = japa.getTargetCount();
                }
            if((dirtyFlags & 0x10L) != 0) {
                if(japaIsStarted) {
                        dirtyFlags |= 0x8L;
                }
                else {
                        dirtyFlags |= 0x4L;
                }
            }
            if((dirtyFlags & 0x3L) != 0) {
                if(japaIsStarted) {
                        dirtyFlags |= 0x2000L;
                }
                else {
                        dirtyFlags |= 0x1000L;
                }
            }
            if((dirtyFlags & 0x3L) != 0) {
                if(JapaIsCompleted1) {
                        dirtyFlags |= 0x20L;
                        dirtyFlags |= 0x80L;
                        dirtyFlags |= 0x8000L;
                }
                else {
                        dirtyFlags |= 0x10L;
                        dirtyFlags |= 0x40L;
                        dirtyFlags |= 0x4000L;
                }
            }
            if((dirtyFlags & 0x100L) != 0) {
                if(JapaIsCompleted1) {
                        dirtyFlags |= 0x800L;
                }
                else {
                        dirtyFlags |= 0x400L;
                }
            }


                // read japa.isCompleted ? @android:color/white : @android:color/primary_accent
                japaIsCompletedTvStatusAndroidColorWhiteTvStatusAndroidColorPrimaryAccent = ((JapaIsCompleted1) ? (getColorFromResource(tvStatus, R.color.white)) : (getColorFromResource(tvStatus, R.color.primary_accent)));
                // read japa.isCompleted ? @android:drawable/bg_completed : @android:drawable/bg_badge_primary
                japaIsCompletedTvStatusAndroidDrawableBgCompletedTvStatusAndroidDrawableBgBadgePrimary = ((JapaIsCompleted1) ? (androidx.appcompat.content.res.AppCompatResources.getDrawable(tvStatus.getContext(), R.drawable.bg_completed)) : (androidx.appcompat.content.res.AppCompatResources.getDrawable(tvStatus.getContext(), R.drawable.bg_badge_primary)));
                // read @android:string/label_progress_fraction
                tvProgressAndroidStringLabelProgressFractionJapaCurrentCountJapaTargetCount = tvProgress.getResources().getString(R.string.label_progress_fraction, japaCurrentCount, japaTargetCount);
        }
        // batch finished

        if ((dirtyFlags & 0x10L) != 0) {

                // read japa.isStarted ? @android:string/status_in_progress : @android:string/status_not_started
                japaIsStartedTvStatusAndroidStringStatusInProgressTvStatusAndroidStringStatusNotStarted = ((japaIsStarted) ? (tvStatus.getResources().getString(R.string.status_in_progress)) : (tvStatus.getResources().getString(R.string.status_not_started)));
        }
        if ((dirtyFlags & 0x2000L) != 0) {

                // read !japa.isCompleted
                japaIsCompleted = !JapaIsCompleted1;
        }

        if ((dirtyFlags & 0x3L) != 0) {

                // read japa.isCompleted ? @android:string/completed : japa.isStarted ? @android:string/status_in_progress : @android:string/status_not_started
                japaIsCompletedTvStatusAndroidStringCompletedJapaIsStartedTvStatusAndroidStringStatusInProgressTvStatusAndroidStringStatusNotStarted = ((JapaIsCompleted1) ? (tvStatus.getResources().getString(R.string.completed)) : (japaIsStartedTvStatusAndroidStringStatusInProgressTvStatusAndroidStringStatusNotStarted));
                // read japa.isStarted ? !japa.isCompleted : false
                japaIsStartedJapaIsCompletedBooleanFalse = ((japaIsStarted) ? (japaIsCompleted) : (false));
            if((dirtyFlags & 0x3L) != 0) {
                if(japaIsStartedJapaIsCompletedBooleanFalse) {
                        dirtyFlags |= 0x200L;
                }
                else {
                        dirtyFlags |= 0x100L;
                }
            }
        }
        // batch finished

        if ((dirtyFlags & 0x100L) != 0) {

                // read japa.isCompleted ? @android:string/hint_completed : @android:string/hint_tap_to_start
                japaIsCompletedTvContinueHintAndroidStringHintCompletedTvContinueHintAndroidStringHintTapToStart = ((JapaIsCompleted1) ? (tvContinueHint.getResources().getString(R.string.hint_completed)) : (tvContinueHint.getResources().getString(R.string.hint_tap_to_start)));
        }

        if ((dirtyFlags & 0x3L) != 0) {

                // read japa.isStarted ? !japa.isCompleted : false ? @android:string/hint_tap_to_continue : japa.isCompleted ? @android:string/hint_completed : @android:string/hint_tap_to_start
                japaIsStartedJapaIsCompletedBooleanFalseTvContinueHintAndroidStringHintTapToContinueJapaIsCompletedTvContinueHintAndroidStringHintCompletedTvContinueHintAndroidStringHintTapToStart = ((japaIsStartedJapaIsCompletedBooleanFalse) ? (tvContinueHint.getResources().getString(R.string.hint_tap_to_continue)) : (japaIsCompletedTvContinueHintAndroidStringHintCompletedTvContinueHintAndroidStringHintTapToStart));
        }
        // batch finished
        if ((dirtyFlags & 0x3L) != 0) {
            // api target 1

            this.progressBar.setMax(japaTargetCount);
            this.progressBar.setProgress(japaCurrentCount);
            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.tvContinueHint, japaIsStartedJapaIsCompletedBooleanFalseTvContinueHintAndroidStringHintTapToContinueJapaIsCompletedTvContinueHintAndroidStringHintCompletedTvContinueHintAndroidStringHintTapToStart);
            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.tvJapaName, japaName);
            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.tvMantra, japaMantra);
            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.tvProgress, tvProgressAndroidStringLabelProgressFractionJapaCurrentCountJapaTargetCount);
            androidx.databinding.adapters.ViewBindingAdapter.setBackground(this.tvStatus, japaIsCompletedTvStatusAndroidDrawableBgCompletedTvStatusAndroidDrawableBgBadgePrimary);
            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.tvStatus, japaIsCompletedTvStatusAndroidStringCompletedJapaIsStartedTvStatusAndroidStringStatusInProgressTvStatusAndroidStringStatusNotStarted);
            this.tvStatus.setTextColor(japaIsCompletedTvStatusAndroidColorWhiteTvStatusAndroidColorPrimaryAccent);
        }
    }
    // Listener Stub Implementations
    // callback impls
    // dirty flag
    private  long mDirtyFlags = 0xffffffffffffffffL;
    /* flag mapping
        flag 0 (0x1L): japa
        flag 1 (0x2L): null
        flag 2 (0x3L): japa.isStarted ? @android:string/status_in_progress : @android:string/status_not_started
        flag 3 (0x4L): japa.isStarted ? @android:string/status_in_progress : @android:string/status_not_started
        flag 4 (0x5L): japa.isCompleted ? @android:string/completed : japa.isStarted ? @android:string/status_in_progress : @android:string/status_not_started
        flag 5 (0x6L): japa.isCompleted ? @android:string/completed : japa.isStarted ? @android:string/status_in_progress : @android:string/status_not_started
        flag 6 (0x7L): japa.isCompleted ? @android:color/white : @android:color/primary_accent
        flag 7 (0x8L): japa.isCompleted ? @android:color/white : @android:color/primary_accent
        flag 8 (0x9L): japa.isStarted ? !japa.isCompleted : false ? @android:string/hint_tap_to_continue : japa.isCompleted ? @android:string/hint_completed : @android:string/hint_tap_to_start
        flag 9 (0xaL): japa.isStarted ? !japa.isCompleted : false ? @android:string/hint_tap_to_continue : japa.isCompleted ? @android:string/hint_completed : @android:string/hint_tap_to_start
        flag 10 (0xbL): japa.isCompleted ? @android:string/hint_completed : @android:string/hint_tap_to_start
        flag 11 (0xcL): japa.isCompleted ? @android:string/hint_completed : @android:string/hint_tap_to_start
        flag 12 (0xdL): japa.isStarted ? !japa.isCompleted : false
        flag 13 (0xeL): japa.isStarted ? !japa.isCompleted : false
        flag 14 (0xfL): japa.isCompleted ? @android:drawable/bg_completed : @android:drawable/bg_badge_primary
        flag 15 (0x10L): japa.isCompleted ? @android:drawable/bg_completed : @android:drawable/bg_badge_primary
    flag mapping end*/
    //end
}
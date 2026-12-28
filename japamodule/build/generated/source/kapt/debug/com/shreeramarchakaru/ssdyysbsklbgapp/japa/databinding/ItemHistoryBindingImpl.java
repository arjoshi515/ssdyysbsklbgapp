package com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.R;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.BR;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.view.View;
@SuppressWarnings("unchecked")
public class ItemHistoryBindingImpl extends ItemHistoryBinding  {

    @Nullable
    private static final androidx.databinding.ViewDataBinding.IncludedLayouts sIncludes;
    @Nullable
    private static final android.util.SparseIntArray sViewsWithIds;
    static {
        sIncludes = null;
        sViewsWithIds = new android.util.SparseIntArray();
        sViewsWithIds.put(R.id.llAddRemarks, 4);
        sViewsWithIds.put(R.id.tvClickToAddRemarks, 5);
        sViewsWithIds.put(R.id.tvJapaTracked, 6);
    }
    // views
    @NonNull
    private final com.google.android.material.card.MaterialCardView mboundView0;
    // variables
    // values
    // listeners
    // Inverse Binding Event Handlers

    public ItemHistoryBindingImpl(@Nullable androidx.databinding.DataBindingComponent bindingComponent, @NonNull View root) {
        this(bindingComponent, root, mapBindings(bindingComponent, root, 7, sIncludes, sViewsWithIds));
    }
    private ItemHistoryBindingImpl(androidx.databinding.DataBindingComponent bindingComponent, View root, Object[] bindings) {
        super(bindingComponent, root, 0
            , (android.widget.LinearLayout) bindings[4]
            , (android.widget.TextView) bindings[5]
            , (android.widget.TextView) bindings[1]
            , (android.widget.TextView) bindings[6]
            , (android.widget.TextView) bindings[3]
            , (android.widget.TextView) bindings[2]
            );
        this.mboundView0 = (com.google.android.material.card.MaterialCardView) bindings[0];
        this.mboundView0.setTag(null);
        this.tvJapaName.setTag(null);
        this.tvStatus.setTag(null);
        this.tvTotalCount.setTag(null);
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
        java.lang.String japaIsCompletedTvStatusAndroidStringCompletedTvStatusAndroidStringStatusInProgress = null;
        int japaCurrentCount = 0;
        java.lang.String japaName = null;
        boolean japaIsCompleted = false;
        int japaIsCompletedTvStatusAndroidColorWhiteTvStatusAndroidColorPrimaryAccent = 0;
        java.lang.String tvTotalCountAndroidStringLabelCountFormatJapaCurrentCount = null;
        android.graphics.drawable.Drawable japaIsCompletedTvStatusAndroidDrawableBgCompletedTvStatusAndroidDrawableBgBadgePrimary = null;

        if ((dirtyFlags & 0x3L) != 0) {



                if (japa != null) {
                    // read japa.currentCount
                    japaCurrentCount = japa.getCurrentCount();
                    // read japa.name
                    japaName = japa.getName();
                    // read japa.isCompleted
                    japaIsCompleted = japa.isCompleted();
                }
            if((dirtyFlags & 0x3L) != 0) {
                if(japaIsCompleted) {
                        dirtyFlags |= 0x8L;
                        dirtyFlags |= 0x20L;
                        dirtyFlags |= 0x80L;
                }
                else {
                        dirtyFlags |= 0x4L;
                        dirtyFlags |= 0x10L;
                        dirtyFlags |= 0x40L;
                }
            }


                // read @android:string/label_count_format
                tvTotalCountAndroidStringLabelCountFormatJapaCurrentCount = tvTotalCount.getResources().getString(R.string.label_count_format, japaCurrentCount);
                // read japa.isCompleted ? @android:string/completed : @android:string/status_in_progress
                japaIsCompletedTvStatusAndroidStringCompletedTvStatusAndroidStringStatusInProgress = ((japaIsCompleted) ? (tvStatus.getResources().getString(R.string.completed)) : (tvStatus.getResources().getString(R.string.status_in_progress)));
                // read japa.isCompleted ? @android:color/white : @android:color/primary_accent
                japaIsCompletedTvStatusAndroidColorWhiteTvStatusAndroidColorPrimaryAccent = ((japaIsCompleted) ? (getColorFromResource(tvStatus, R.color.white)) : (getColorFromResource(tvStatus, R.color.primary_accent)));
                // read japa.isCompleted ? @android:drawable/bg_completed : @android:drawable/bg_badge_primary
                japaIsCompletedTvStatusAndroidDrawableBgCompletedTvStatusAndroidDrawableBgBadgePrimary = ((japaIsCompleted) ? (androidx.appcompat.content.res.AppCompatResources.getDrawable(tvStatus.getContext(), R.drawable.bg_completed)) : (androidx.appcompat.content.res.AppCompatResources.getDrawable(tvStatus.getContext(), R.drawable.bg_badge_primary)));
        }
        // batch finished
        if ((dirtyFlags & 0x3L) != 0) {
            // api target 1

            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.tvJapaName, japaName);
            androidx.databinding.adapters.ViewBindingAdapter.setBackground(this.tvStatus, japaIsCompletedTvStatusAndroidDrawableBgCompletedTvStatusAndroidDrawableBgBadgePrimary);
            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.tvStatus, japaIsCompletedTvStatusAndroidStringCompletedTvStatusAndroidStringStatusInProgress);
            this.tvStatus.setTextColor(japaIsCompletedTvStatusAndroidColorWhiteTvStatusAndroidColorPrimaryAccent);
            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.tvTotalCount, tvTotalCountAndroidStringLabelCountFormatJapaCurrentCount);
        }
    }
    // Listener Stub Implementations
    // callback impls
    // dirty flag
    private  long mDirtyFlags = 0xffffffffffffffffL;
    /* flag mapping
        flag 0 (0x1L): japa
        flag 1 (0x2L): null
        flag 2 (0x3L): japa.isCompleted ? @android:string/completed : @android:string/status_in_progress
        flag 3 (0x4L): japa.isCompleted ? @android:string/completed : @android:string/status_in_progress
        flag 4 (0x5L): japa.isCompleted ? @android:color/white : @android:color/primary_accent
        flag 5 (0x6L): japa.isCompleted ? @android:color/white : @android:color/primary_accent
        flag 6 (0x7L): japa.isCompleted ? @android:drawable/bg_completed : @android:drawable/bg_badge_primary
        flag 7 (0x8L): japa.isCompleted ? @android:drawable/bg_completed : @android:drawable/bg_badge_primary
    flag mapping end*/
    //end
}
package com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.R;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.BR;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.view.View;
@SuppressWarnings("unchecked")
public class FragmentJapaBindingImpl extends FragmentJapaBinding  {

    @Nullable
    private static final androidx.databinding.ViewDataBinding.IncludedLayouts sIncludes;
    @Nullable
    private static final android.util.SparseIntArray sViewsWithIds;
    static {
        sIncludes = null;
        sViewsWithIds = new android.util.SparseIntArray();
        sViewsWithIds.put(R.id.ivIncrementSettings, 11);
        sViewsWithIds.put(R.id.cardMantra, 12);
        sViewsWithIds.put(R.id.llCountDisplay, 13);
        sViewsWithIds.put(R.id.cardJapaContainer, 14);
        sViewsWithIds.put(R.id.btnDecrease, 15);
        sViewsWithIds.put(R.id.btnIncrease, 16);
        sViewsWithIds.put(R.id.llQuickCounts, 17);
        sViewsWithIds.put(R.id.btn108, 18);
        sViewsWithIds.put(R.id.btn1008, 19);
    }
    // views
    @NonNull
    private final android.widget.ScrollView mboundView0;
    // variables
    // values
    // listeners
    // Inverse Binding Event Handlers

    public FragmentJapaBindingImpl(@Nullable androidx.databinding.DataBindingComponent bindingComponent, @NonNull View root) {
        this(bindingComponent, root, mapBindings(bindingComponent, root, 20, sIncludes, sViewsWithIds));
    }
    private FragmentJapaBindingImpl(androidx.databinding.DataBindingComponent bindingComponent, View root, Object[] bindings) {
        super(bindingComponent, root, 4
            , (com.google.android.material.button.MaterialButton) bindings[19]
            , (com.google.android.material.button.MaterialButton) bindings[18]
            , (com.google.android.material.button.MaterialButton) bindings[10]
            , (com.google.android.material.button.MaterialButton) bindings[15]
            , (com.google.android.material.button.MaterialButton) bindings[16]
            , (com.google.android.material.card.MaterialCardView) bindings[14]
            , (com.google.android.material.card.MaterialCardView) bindings[12]
            , (android.widget.ImageView) bindings[11]
            , (android.widget.ImageView) bindings[7]
            , (android.widget.LinearLayout) bindings[9]
            , (android.widget.LinearLayout) bindings[13]
            , (android.widget.LinearLayout) bindings[17]
            , (com.google.android.material.progressindicator.LinearProgressIndicator) bindings[6]
            , (android.widget.TextView) bindings[4]
            , (android.widget.TextView) bindings[1]
            , (android.widget.TextView) bindings[2]
            , (android.widget.TextView) bindings[3]
            , (android.widget.TextView) bindings[8]
            , (android.widget.TextView) bindings[5]
            );
        this.btnComplete.setTag(null);
        this.ivJapaImage.setTag(null);
        this.llCountControls.setTag(null);
        this.mboundView0 = (android.widget.ScrollView) bindings[0];
        this.mboundView0.setTag(null);
        this.progressBarJapa.setTag(null);
        this.tvCurrentCount.setTag(null);
        this.tvJapaName.setTag(null);
        this.tvJapaStatus.setTag(null);
        this.tvMantra.setTag(null);
        this.tvTapInstruction.setTag(null);
        this.tvTargetCount.setTag(null);
        setRootTag(root);
        // listeners
        invalidateAll();
    }

    @Override
    public void invalidateAll() {
        synchronized(this) {
                mDirtyFlags = 0x20L;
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
        if (BR.viewModel == variableId) {
            setViewModel((com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.japa.JapaViewModel) variable);
        }
        else {
            variableSet = false;
        }
            return variableSet;
    }

    public void setViewModel(@Nullable com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.japa.JapaViewModel ViewModel) {
        this.mViewModel = ViewModel;
        synchronized(this) {
            mDirtyFlags |= 0x10L;
        }
        notifyPropertyChanged(BR.viewModel);
        super.requestRebind();
    }

    @Override
    protected boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
            case 0 :
                return onChangeViewModelCurrentCount((androidx.lifecycle.LiveData<java.lang.Integer>) object, fieldId);
            case 1 :
                return onChangeViewModelJapa((androidx.lifecycle.LiveData<com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem>) object, fieldId);
            case 2 :
                return onChangeViewModelJapaIncrement((androidx.lifecycle.LiveData<java.lang.Integer>) object, fieldId);
            case 3 :
                return onChangeViewModelIsJapaCompleted((androidx.lifecycle.LiveData<java.lang.Boolean>) object, fieldId);
        }
        return false;
    }
    private boolean onChangeViewModelCurrentCount(androidx.lifecycle.LiveData<java.lang.Integer> ViewModelCurrentCount, int fieldId) {
        if (fieldId == BR._all) {
            synchronized(this) {
                    mDirtyFlags |= 0x1L;
            }
            return true;
        }
        return false;
    }
    private boolean onChangeViewModelJapa(androidx.lifecycle.LiveData<com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem> ViewModelJapa, int fieldId) {
        if (fieldId == BR._all) {
            synchronized(this) {
                    mDirtyFlags |= 0x2L;
            }
            return true;
        }
        return false;
    }
    private boolean onChangeViewModelJapaIncrement(androidx.lifecycle.LiveData<java.lang.Integer> ViewModelJapaIncrement, int fieldId) {
        if (fieldId == BR._all) {
            synchronized(this) {
                    mDirtyFlags |= 0x4L;
            }
            return true;
        }
        return false;
    }
    private boolean onChangeViewModelIsJapaCompleted(androidx.lifecycle.LiveData<java.lang.Boolean> ViewModelIsJapaCompleted, int fieldId) {
        if (fieldId == BR._all) {
            synchronized(this) {
                    mDirtyFlags |= 0x8L;
            }
            return true;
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
        androidx.lifecycle.LiveData<java.lang.Integer> viewModelCurrentCount = null;
        java.lang.String viewModelIsJapaCompletedTvTapInstructionAndroidStringMsgJapaCompletedTvTapInstructionAndroidStringLabelTapIncrementFormatViewModelJapaIncrement = null;
        java.lang.String viewModelJapaMantra = null;
        com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem viewModelJapaGetValue = null;
        java.lang.Integer viewModelCurrentCountGetValue = null;
        int androidxDatabindingViewDataBindingSafeUnboxViewModelCurrentCountGetValue = 0;
        java.lang.String tvTargetCountAndroidStringLabelSlashTargetFormatViewModelJapaTargetCount = null;
        androidx.lifecycle.LiveData<com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem> viewModelJapa = null;
        int viewModelIsJapaCompletedViewGONEViewVISIBLE = 0;
        java.lang.Integer viewModelJapaIncrementGetValue = null;
        java.lang.String viewModelJapaName = null;
        boolean viewModelIsJapaCompleted = false;
        java.lang.String tvTapInstructionAndroidStringLabelTapIncrementFormatViewModelJapaIncrement = null;
        float viewModelIsJapaCompletedFloat05fFloat10f = 0f;
        java.lang.String viewModelIsJapaCompletedTvJapaStatusAndroidStringCompletedTvJapaStatusAndroidStringStatusInProgress = null;
        java.lang.String stringValueOfViewModelCurrentCount = null;
        java.lang.String viewModelIsJapaCompletedBtnCompleteAndroidStringActionViewHistoryBtnCompleteAndroidStringActionCompleteJapa = null;
        java.lang.Boolean viewModelIsJapaCompletedGetValue = null;
        boolean androidxDatabindingViewDataBindingSafeUnboxViewModelIsJapaCompletedGetValue = false;
        com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.japa.JapaViewModel viewModel = mViewModel;
        int viewModelJapaTargetCount = 0;
        androidx.lifecycle.LiveData<java.lang.Integer> viewModelJapaIncrement = null;
        boolean androidxDatabindingViewDataBindingSafeUnboxViewModelIsJapaCompleted = false;
        android.graphics.drawable.Drawable viewModelIsJapaCompletedTvJapaStatusAndroidDrawableBgCompletedTvJapaStatusAndroidDrawableBgInProgress = null;
        androidx.lifecycle.LiveData<java.lang.Boolean> ViewModelIsJapaCompleted1 = null;

        if ((dirtyFlags & 0x3fL) != 0) {


            if ((dirtyFlags & 0x31L) != 0) {

                    if (viewModel != null) {
                        // read viewModel.currentCount
                        viewModelCurrentCount = viewModel.getCurrentCount();
                    }
                    updateLiveDataRegistration(0, viewModelCurrentCount);


                    if (viewModelCurrentCount != null) {
                        // read viewModel.currentCount.getValue()
                        viewModelCurrentCountGetValue = viewModelCurrentCount.getValue();
                    }


                    // read androidx.databinding.ViewDataBinding.safeUnbox(viewModel.currentCount.getValue())
                    androidxDatabindingViewDataBindingSafeUnboxViewModelCurrentCountGetValue = androidx.databinding.ViewDataBinding.safeUnbox(viewModelCurrentCountGetValue);


                    // read String.valueOf(androidx.databinding.ViewDataBinding.safeUnbox(viewModel.currentCount.getValue()))
                    stringValueOfViewModelCurrentCount = java.lang.String.valueOf(androidxDatabindingViewDataBindingSafeUnboxViewModelCurrentCountGetValue);
            }
            if ((dirtyFlags & 0x32L) != 0) {

                    if (viewModel != null) {
                        // read viewModel.japa
                        viewModelJapa = viewModel.getJapa();
                    }
                    updateLiveDataRegistration(1, viewModelJapa);


                    if (viewModelJapa != null) {
                        // read viewModel.japa.getValue()
                        viewModelJapaGetValue = viewModelJapa.getValue();
                    }


                    if (viewModelJapaGetValue != null) {
                        // read viewModel.japa.getValue().mantra
                        viewModelJapaMantra = viewModelJapaGetValue.getMantra();
                        // read viewModel.japa.getValue().name
                        viewModelJapaName = viewModelJapaGetValue.getName();
                        // read viewModel.japa.getValue().targetCount
                        viewModelJapaTargetCount = viewModelJapaGetValue.getTargetCount();
                    }


                    // read @android:string/label_slash_target_format
                    tvTargetCountAndroidStringLabelSlashTargetFormatViewModelJapaTargetCount = tvTargetCount.getResources().getString(R.string.label_slash_target_format, viewModelJapaTargetCount);
            }
            if ((dirtyFlags & 0x3cL) != 0) {

                    if (viewModel != null) {
                        // read viewModel.isJapaCompleted
                        ViewModelIsJapaCompleted1 = viewModel.isJapaCompleted();
                    }
                    updateLiveDataRegistration(3, ViewModelIsJapaCompleted1);


                    if (ViewModelIsJapaCompleted1 != null) {
                        // read viewModel.isJapaCompleted.getValue()
                        viewModelIsJapaCompletedGetValue = ViewModelIsJapaCompleted1.getValue();
                    }


                    // read androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isJapaCompleted.getValue())
                    androidxDatabindingViewDataBindingSafeUnboxViewModelIsJapaCompletedGetValue = androidx.databinding.ViewDataBinding.safeUnbox(viewModelIsJapaCompletedGetValue);
                if((dirtyFlags & 0x3cL) != 0) {
                    if(androidxDatabindingViewDataBindingSafeUnboxViewModelIsJapaCompletedGetValue) {
                            dirtyFlags |= 0x80L;
                    }
                    else {
                            dirtyFlags |= 0x40L;
                    }
                }
                if((dirtyFlags & 0x38L) != 0) {
                    if(androidxDatabindingViewDataBindingSafeUnboxViewModelIsJapaCompletedGetValue) {
                            dirtyFlags |= 0x200L;
                            dirtyFlags |= 0x800L;
                            dirtyFlags |= 0x2000L;
                            dirtyFlags |= 0x8000L;
                            dirtyFlags |= 0x20000L;
                    }
                    else {
                            dirtyFlags |= 0x100L;
                            dirtyFlags |= 0x400L;
                            dirtyFlags |= 0x1000L;
                            dirtyFlags |= 0x4000L;
                            dirtyFlags |= 0x10000L;
                    }
                }

                if ((dirtyFlags & 0x38L) != 0) {

                        // read androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isJapaCompleted.getValue()) ? View.GONE : View.VISIBLE
                        viewModelIsJapaCompletedViewGONEViewVISIBLE = ((androidxDatabindingViewDataBindingSafeUnboxViewModelIsJapaCompletedGetValue) ? (android.view.View.GONE) : (android.view.View.VISIBLE));
                        // read !androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isJapaCompleted.getValue())
                        viewModelIsJapaCompleted = !androidxDatabindingViewDataBindingSafeUnboxViewModelIsJapaCompletedGetValue;
                        // read androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isJapaCompleted.getValue()) ? 0.5f : 1.0f
                        viewModelIsJapaCompletedFloat05fFloat10f = ((androidxDatabindingViewDataBindingSafeUnboxViewModelIsJapaCompletedGetValue) ? (0.5f) : (1.0f));
                        // read androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isJapaCompleted.getValue()) ? @android:string/completed : @android:string/status_in_progress
                        viewModelIsJapaCompletedTvJapaStatusAndroidStringCompletedTvJapaStatusAndroidStringStatusInProgress = ((androidxDatabindingViewDataBindingSafeUnboxViewModelIsJapaCompletedGetValue) ? (tvJapaStatus.getResources().getString(R.string.completed)) : (tvJapaStatus.getResources().getString(R.string.status_in_progress)));
                        // read androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isJapaCompleted.getValue()) ? @android:string/action_view_history : @android:string/action_complete_japa
                        viewModelIsJapaCompletedBtnCompleteAndroidStringActionViewHistoryBtnCompleteAndroidStringActionCompleteJapa = ((androidxDatabindingViewDataBindingSafeUnboxViewModelIsJapaCompletedGetValue) ? (btnComplete.getResources().getString(R.string.action_view_history)) : (btnComplete.getResources().getString(R.string.action_complete_japa)));
                        // read androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isJapaCompleted.getValue()) ? @android:drawable/bg_completed : @android:drawable/bg_in_progress
                        viewModelIsJapaCompletedTvJapaStatusAndroidDrawableBgCompletedTvJapaStatusAndroidDrawableBgInProgress = ((androidxDatabindingViewDataBindingSafeUnboxViewModelIsJapaCompletedGetValue) ? (androidx.appcompat.content.res.AppCompatResources.getDrawable(tvJapaStatus.getContext(), R.drawable.bg_completed)) : (androidx.appcompat.content.res.AppCompatResources.getDrawable(tvJapaStatus.getContext(), R.drawable.bg_in_progress)));


                        // read androidx.databinding.ViewDataBinding.safeUnbox(!androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isJapaCompleted.getValue()))
                        androidxDatabindingViewDataBindingSafeUnboxViewModelIsJapaCompleted = androidx.databinding.ViewDataBinding.safeUnbox(viewModelIsJapaCompleted);
                }
            }
        }
        // batch finished

        if ((dirtyFlags & 0x40L) != 0) {

                if (viewModel != null) {
                    // read viewModel.japaIncrement
                    viewModelJapaIncrement = viewModel.getJapaIncrement();
                }
                updateLiveDataRegistration(2, viewModelJapaIncrement);


                if (viewModelJapaIncrement != null) {
                    // read viewModel.japaIncrement.getValue()
                    viewModelJapaIncrementGetValue = viewModelJapaIncrement.getValue();
                }


                // read @android:string/label_tap_increment_format
                tvTapInstructionAndroidStringLabelTapIncrementFormatViewModelJapaIncrement = tvTapInstruction.getResources().getString(R.string.label_tap_increment_format, viewModelJapaIncrementGetValue);
        }

        if ((dirtyFlags & 0x3cL) != 0) {

                // read androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isJapaCompleted.getValue()) ? @android:string/msg_japa_completed : @android:string/label_tap_increment_format
                viewModelIsJapaCompletedTvTapInstructionAndroidStringMsgJapaCompletedTvTapInstructionAndroidStringLabelTapIncrementFormatViewModelJapaIncrement = ((androidxDatabindingViewDataBindingSafeUnboxViewModelIsJapaCompletedGetValue) ? (tvTapInstruction.getResources().getString(R.string.msg_japa_completed)) : (tvTapInstructionAndroidStringLabelTapIncrementFormatViewModelJapaIncrement));
        }
        // batch finished
        if ((dirtyFlags & 0x38L) != 0) {
            // api target 1

            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.btnComplete, viewModelIsJapaCompletedBtnCompleteAndroidStringActionViewHistoryBtnCompleteAndroidStringActionCompleteJapa);
            this.ivJapaImage.setClickable(androidxDatabindingViewDataBindingSafeUnboxViewModelIsJapaCompleted);
            this.ivJapaImage.setFocusable(androidxDatabindingViewDataBindingSafeUnboxViewModelIsJapaCompleted);
            this.llCountControls.setVisibility(viewModelIsJapaCompletedViewGONEViewVISIBLE);
            androidx.databinding.adapters.ViewBindingAdapter.setBackground(this.tvJapaStatus, viewModelIsJapaCompletedTvJapaStatusAndroidDrawableBgCompletedTvJapaStatusAndroidDrawableBgInProgress);
            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.tvJapaStatus, viewModelIsJapaCompletedTvJapaStatusAndroidStringCompletedTvJapaStatusAndroidStringStatusInProgress);
            // api target 11
            if(getBuildSdkInt() >= 11) {

                this.ivJapaImage.setAlpha(viewModelIsJapaCompletedFloat05fFloat10f);
            }
        }
        if ((dirtyFlags & 0x32L) != 0) {
            // api target 1

            this.progressBarJapa.setMax(viewModelJapaTargetCount);
            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.tvJapaName, viewModelJapaName);
            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.tvMantra, viewModelJapaMantra);
            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.tvTargetCount, tvTargetCountAndroidStringLabelSlashTargetFormatViewModelJapaTargetCount);
        }
        if ((dirtyFlags & 0x31L) != 0) {
            // api target 1

            this.progressBarJapa.setProgress(androidxDatabindingViewDataBindingSafeUnboxViewModelCurrentCountGetValue);
            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.tvCurrentCount, stringValueOfViewModelCurrentCount);
        }
        if ((dirtyFlags & 0x3cL) != 0) {
            // api target 1

            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.tvTapInstruction, viewModelIsJapaCompletedTvTapInstructionAndroidStringMsgJapaCompletedTvTapInstructionAndroidStringLabelTapIncrementFormatViewModelJapaIncrement);
        }
    }
    // Listener Stub Implementations
    // callback impls
    // dirty flag
    private  long mDirtyFlags = 0xffffffffffffffffL;
    /* flag mapping
        flag 0 (0x1L): viewModel.currentCount
        flag 1 (0x2L): viewModel.japa
        flag 2 (0x3L): viewModel.japaIncrement
        flag 3 (0x4L): viewModel.isJapaCompleted
        flag 4 (0x5L): viewModel
        flag 5 (0x6L): null
        flag 6 (0x7L): androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isJapaCompleted.getValue()) ? @android:string/msg_japa_completed : @android:string/label_tap_increment_format
        flag 7 (0x8L): androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isJapaCompleted.getValue()) ? @android:string/msg_japa_completed : @android:string/label_tap_increment_format
        flag 8 (0x9L): androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isJapaCompleted.getValue()) ? View.GONE : View.VISIBLE
        flag 9 (0xaL): androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isJapaCompleted.getValue()) ? View.GONE : View.VISIBLE
        flag 10 (0xbL): androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isJapaCompleted.getValue()) ? 0.5f : 1.0f
        flag 11 (0xcL): androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isJapaCompleted.getValue()) ? 0.5f : 1.0f
        flag 12 (0xdL): androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isJapaCompleted.getValue()) ? @android:string/completed : @android:string/status_in_progress
        flag 13 (0xeL): androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isJapaCompleted.getValue()) ? @android:string/completed : @android:string/status_in_progress
        flag 14 (0xfL): androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isJapaCompleted.getValue()) ? @android:string/action_view_history : @android:string/action_complete_japa
        flag 15 (0x10L): androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isJapaCompleted.getValue()) ? @android:string/action_view_history : @android:string/action_complete_japa
        flag 16 (0x11L): androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isJapaCompleted.getValue()) ? @android:drawable/bg_completed : @android:drawable/bg_in_progress
        flag 17 (0x12L): androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isJapaCompleted.getValue()) ? @android:drawable/bg_completed : @android:drawable/bg_in_progress
    flag mapping end*/
    //end
}
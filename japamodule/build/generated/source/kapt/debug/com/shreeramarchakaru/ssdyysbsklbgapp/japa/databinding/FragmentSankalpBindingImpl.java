package com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.R;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.BR;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.view.View;
@SuppressWarnings("unchecked")
public class FragmentSankalpBindingImpl extends FragmentSankalpBinding  {

    @Nullable
    private static final androidx.databinding.ViewDataBinding.IncludedLayouts sIncludes;
    @Nullable
    private static final android.util.SparseIntArray sViewsWithIds;
    static {
        sIncludes = null;
        sViewsWithIds = new android.util.SparseIntArray();
        sViewsWithIds.put(R.id.tvSankalpTitle, 5);
        sViewsWithIds.put(R.id.cardJapaInfo, 6);
        sViewsWithIds.put(R.id.cardSankalp, 7);
        sViewsWithIds.put(R.id.btnSankalpDone, 8);
    }
    // views
    @NonNull
    private final android.widget.ScrollView mboundView0;
    // variables
    // values
    // listeners
    // Inverse Binding Event Handlers

    public FragmentSankalpBindingImpl(@Nullable androidx.databinding.DataBindingComponent bindingComponent, @NonNull View root) {
        this(bindingComponent, root, mapBindings(bindingComponent, root, 9, sIncludes, sViewsWithIds));
    }
    private FragmentSankalpBindingImpl(androidx.databinding.DataBindingComponent bindingComponent, View root, Object[] bindings) {
        super(bindingComponent, root, 2
            , (com.google.android.material.button.MaterialButton) bindings[8]
            , (com.google.android.material.card.MaterialCardView) bindings[6]
            , (com.google.android.material.card.MaterialCardView) bindings[7]
            , (android.widget.TextView) bindings[1]
            , (android.widget.TextView) bindings[2]
            , (android.widget.TextView) bindings[4]
            , (android.widget.TextView) bindings[5]
            , (android.widget.TextView) bindings[3]
            );
        this.mboundView0 = (android.widget.ScrollView) bindings[0];
        this.mboundView0.setTag(null);
        this.tvJapaName.setTag(null);
        this.tvMantra.setTag(null);
        this.tvSankalpText.setTag(null);
        this.tvTargetCount.setTag(null);
        setRootTag(root);
        // listeners
        invalidateAll();
    }

    @Override
    public void invalidateAll() {
        synchronized(this) {
                mDirtyFlags = 0x8L;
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
            setViewModel((com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.sankalp.SankalpViewModel) variable);
        }
        else {
            variableSet = false;
        }
            return variableSet;
    }

    public void setViewModel(@Nullable com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.sankalp.SankalpViewModel ViewModel) {
        this.mViewModel = ViewModel;
        synchronized(this) {
            mDirtyFlags |= 0x4L;
        }
        notifyPropertyChanged(BR.viewModel);
        super.requestRebind();
    }

    @Override
    protected boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
            case 0 :
                return onChangeViewModelJapa((androidx.lifecycle.LiveData<com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem>) object, fieldId);
            case 1 :
                return onChangeViewModelSankalpText((androidx.lifecycle.LiveData<java.lang.String>) object, fieldId);
        }
        return false;
    }
    private boolean onChangeViewModelJapa(androidx.lifecycle.LiveData<com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem> ViewModelJapa, int fieldId) {
        if (fieldId == BR._all) {
            synchronized(this) {
                    mDirtyFlags |= 0x1L;
            }
            return true;
        }
        return false;
    }
    private boolean onChangeViewModelSankalpText(androidx.lifecycle.LiveData<java.lang.String> ViewModelSankalpText, int fieldId) {
        if (fieldId == BR._all) {
            synchronized(this) {
                    mDirtyFlags |= 0x2L;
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
        java.lang.String viewModelSankalpTextGetValue = null;
        java.lang.String viewModelJapaMantra = null;
        androidx.lifecycle.LiveData<com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem> viewModelJapa = null;
        androidx.lifecycle.LiveData<java.lang.String> viewModelSankalpText = null;
        java.lang.String tvTargetCountAndroidStringLabelTargetCountFormatViewModelJapaTargetCount = null;
        com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem viewModelJapaGetValue = null;
        com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.sankalp.SankalpViewModel viewModel = mViewModel;
        int viewModelJapaTargetCount = 0;
        java.lang.String viewModelJapaName = null;

        if ((dirtyFlags & 0xfL) != 0) {


            if ((dirtyFlags & 0xdL) != 0) {

                    if (viewModel != null) {
                        // read viewModel.japa
                        viewModelJapa = viewModel.getJapa();
                    }
                    updateLiveDataRegistration(0, viewModelJapa);


                    if (viewModelJapa != null) {
                        // read viewModel.japa.getValue()
                        viewModelJapaGetValue = viewModelJapa.getValue();
                    }


                    if (viewModelJapaGetValue != null) {
                        // read viewModel.japa.getValue().mantra
                        viewModelJapaMantra = viewModelJapaGetValue.getMantra();
                        // read viewModel.japa.getValue().targetCount
                        viewModelJapaTargetCount = viewModelJapaGetValue.getTargetCount();
                        // read viewModel.japa.getValue().name
                        viewModelJapaName = viewModelJapaGetValue.getName();
                    }


                    // read @android:string/label_target_count_format
                    tvTargetCountAndroidStringLabelTargetCountFormatViewModelJapaTargetCount = tvTargetCount.getResources().getString(R.string.label_target_count_format, viewModelJapaTargetCount);
            }
            if ((dirtyFlags & 0xeL) != 0) {

                    if (viewModel != null) {
                        // read viewModel.sankalpText
                        viewModelSankalpText = viewModel.getSankalpText();
                    }
                    updateLiveDataRegistration(1, viewModelSankalpText);


                    if (viewModelSankalpText != null) {
                        // read viewModel.sankalpText.getValue()
                        viewModelSankalpTextGetValue = viewModelSankalpText.getValue();
                    }
            }
        }
        // batch finished
        if ((dirtyFlags & 0xdL) != 0) {
            // api target 1

            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.tvJapaName, viewModelJapaName);
            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.tvMantra, viewModelJapaMantra);
            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.tvTargetCount, tvTargetCountAndroidStringLabelTargetCountFormatViewModelJapaTargetCount);
        }
        if ((dirtyFlags & 0xeL) != 0) {
            // api target 1

            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.tvSankalpText, viewModelSankalpTextGetValue);
        }
    }
    // Listener Stub Implementations
    // callback impls
    // dirty flag
    private  long mDirtyFlags = 0xffffffffffffffffL;
    /* flag mapping
        flag 0 (0x1L): viewModel.japa
        flag 1 (0x2L): viewModel.sankalpText
        flag 2 (0x3L): viewModel
        flag 3 (0x4L): null
    flag mapping end*/
    //end
}
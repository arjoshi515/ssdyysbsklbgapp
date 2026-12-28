package com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.R;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.BR;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.view.View;
@SuppressWarnings("unchecked")
public class FragmentHistoryBindingImpl extends FragmentHistoryBinding  {

    @Nullable
    private static final androidx.databinding.ViewDataBinding.IncludedLayouts sIncludes;
    @Nullable
    private static final android.util.SparseIntArray sViewsWithIds;
    static {
        sIncludes = null;
        sViewsWithIds = new android.util.SparseIntArray();
        sViewsWithIds.put(R.id.cardHeader, 4);
        sViewsWithIds.put(R.id.tvHistoryTitle, 5);
        sViewsWithIds.put(R.id.tvSubtitle, 6);
        sViewsWithIds.put(R.id.svFilterSection, 7);
        sViewsWithIds.put(R.id.chipGroupFilter, 8);
        sViewsWithIds.put(R.id.btnFilterAll, 9);
        sViewsWithIds.put(R.id.btnFilterCompleted, 10);
        sViewsWithIds.put(R.id.btnFilterInProgress, 11);
        sViewsWithIds.put(R.id.fabFilter, 12);
        sViewsWithIds.put(R.id.swipeRefreshLayout, 13);
        sViewsWithIds.put(R.id.rvHistory, 14);
        sViewsWithIds.put(R.id.btnStartJapa, 15);
    }
    // views
    @NonNull
    private final androidx.constraintlayout.widget.ConstraintLayout mboundView0;
    // variables
    // values
    // listeners
    // Inverse Binding Event Handlers

    public FragmentHistoryBindingImpl(@Nullable androidx.databinding.DataBindingComponent bindingComponent, @NonNull View root) {
        this(bindingComponent, root, mapBindings(bindingComponent, root, 16, sIncludes, sViewsWithIds));
    }
    private FragmentHistoryBindingImpl(androidx.databinding.DataBindingComponent bindingComponent, View root, Object[] bindings) {
        super(bindingComponent, root, 3
            , (com.google.android.material.chip.Chip) bindings[9]
            , (com.google.android.material.chip.Chip) bindings[10]
            , (com.google.android.material.chip.Chip) bindings[11]
            , (com.google.android.material.button.MaterialButton) bindings[15]
            , (com.google.android.material.card.MaterialCardView) bindings[4]
            , (com.google.android.material.chip.ChipGroup) bindings[8]
            , (com.google.android.material.floatingactionbutton.FloatingActionButton) bindings[12]
            , (android.widget.LinearLayout) bindings[2]
            , (com.google.android.material.progressindicator.CircularProgressIndicator) bindings[3]
            , (androidx.recyclerview.widget.RecyclerView) bindings[14]
            , (android.widget.HorizontalScrollView) bindings[7]
            , (androidx.swiperefreshlayout.widget.SwipeRefreshLayout) bindings[13]
            , (android.widget.TextView) bindings[5]
            , (android.widget.TextView) bindings[6]
            , (android.widget.TextView) bindings[1]
            );
        this.llEmptyState.setTag(null);
        this.mboundView0 = (androidx.constraintlayout.widget.ConstraintLayout) bindings[0];
        this.mboundView0.setTag(null);
        this.progressBar.setTag(null);
        this.tvTotalJapas.setTag(null);
        setRootTag(root);
        // listeners
        invalidateAll();
    }

    @Override
    public void invalidateAll() {
        synchronized(this) {
                mDirtyFlags = 0x10L;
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
            setViewModel((com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.history.HistoryViewModel) variable);
        }
        else {
            variableSet = false;
        }
            return variableSet;
    }

    public void setViewModel(@Nullable com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.history.HistoryViewModel ViewModel) {
        this.mViewModel = ViewModel;
        synchronized(this) {
            mDirtyFlags |= 0x8L;
        }
        notifyPropertyChanged(BR.viewModel);
        super.requestRebind();
    }

    @Override
    protected boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
            case 0 :
                return onChangeViewModelIsHistoryEmpty((androidx.lifecycle.LiveData<java.lang.Boolean>) object, fieldId);
            case 1 :
                return onChangeViewModelTotalJapas((androidx.lifecycle.LiveData<java.lang.Integer>) object, fieldId);
            case 2 :
                return onChangeViewModelIsLoading((androidx.lifecycle.LiveData<java.lang.Boolean>) object, fieldId);
        }
        return false;
    }
    private boolean onChangeViewModelIsHistoryEmpty(androidx.lifecycle.LiveData<java.lang.Boolean> ViewModelIsHistoryEmpty, int fieldId) {
        if (fieldId == BR._all) {
            synchronized(this) {
                    mDirtyFlags |= 0x1L;
            }
            return true;
        }
        return false;
    }
    private boolean onChangeViewModelTotalJapas(androidx.lifecycle.LiveData<java.lang.Integer> ViewModelTotalJapas, int fieldId) {
        if (fieldId == BR._all) {
            synchronized(this) {
                    mDirtyFlags |= 0x2L;
            }
            return true;
        }
        return false;
    }
    private boolean onChangeViewModelIsLoading(androidx.lifecycle.LiveData<java.lang.Boolean> ViewModelIsLoading, int fieldId) {
        if (fieldId == BR._all) {
            synchronized(this) {
                    mDirtyFlags |= 0x4L;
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
        androidx.lifecycle.LiveData<java.lang.Boolean> viewModelIsHistoryEmpty = null;
        boolean androidxDatabindingViewDataBindingSafeUnboxViewModelIsLoadingGetValue = false;
        java.lang.Boolean viewModelIsHistoryEmptyGetValue = null;
        java.lang.String tvTotalJapasAndroidStringLabelTotalCountFormatViewModelTotalJapas = null;
        int viewModelIsHistoryEmptyViewVISIBLEViewGONE = 0;
        androidx.lifecycle.LiveData<java.lang.Integer> viewModelTotalJapas = null;
        int viewModelIsLoadingViewVISIBLEViewGONE = 0;
        java.lang.Boolean viewModelIsLoadingGetValue = null;
        java.lang.Integer viewModelTotalJapasGetValue = null;
        androidx.lifecycle.LiveData<java.lang.Boolean> viewModelIsLoading = null;
        com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.history.HistoryViewModel viewModel = mViewModel;
        boolean androidxDatabindingViewDataBindingSafeUnboxViewModelIsHistoryEmptyGetValue = false;

        if ((dirtyFlags & 0x1fL) != 0) {


            if ((dirtyFlags & 0x19L) != 0) {

                    if (viewModel != null) {
                        // read viewModel.isHistoryEmpty
                        viewModelIsHistoryEmpty = viewModel.isHistoryEmpty();
                    }
                    updateLiveDataRegistration(0, viewModelIsHistoryEmpty);


                    if (viewModelIsHistoryEmpty != null) {
                        // read viewModel.isHistoryEmpty.getValue()
                        viewModelIsHistoryEmptyGetValue = viewModelIsHistoryEmpty.getValue();
                    }


                    // read androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isHistoryEmpty.getValue())
                    androidxDatabindingViewDataBindingSafeUnboxViewModelIsHistoryEmptyGetValue = androidx.databinding.ViewDataBinding.safeUnbox(viewModelIsHistoryEmptyGetValue);
                if((dirtyFlags & 0x19L) != 0) {
                    if(androidxDatabindingViewDataBindingSafeUnboxViewModelIsHistoryEmptyGetValue) {
                            dirtyFlags |= 0x40L;
                    }
                    else {
                            dirtyFlags |= 0x20L;
                    }
                }


                    // read androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isHistoryEmpty.getValue()) ? View.VISIBLE : View.GONE
                    viewModelIsHistoryEmptyViewVISIBLEViewGONE = ((androidxDatabindingViewDataBindingSafeUnboxViewModelIsHistoryEmptyGetValue) ? (android.view.View.VISIBLE) : (android.view.View.GONE));
            }
            if ((dirtyFlags & 0x1aL) != 0) {

                    if (viewModel != null) {
                        // read viewModel.totalJapas
                        viewModelTotalJapas = viewModel.getTotalJapas();
                    }
                    updateLiveDataRegistration(1, viewModelTotalJapas);


                    if (viewModelTotalJapas != null) {
                        // read viewModel.totalJapas.getValue()
                        viewModelTotalJapasGetValue = viewModelTotalJapas.getValue();
                    }


                    // read @android:string/label_total_count_format
                    tvTotalJapasAndroidStringLabelTotalCountFormatViewModelTotalJapas = tvTotalJapas.getResources().getString(R.string.label_total_count_format, viewModelTotalJapasGetValue);
            }
            if ((dirtyFlags & 0x1cL) != 0) {

                    if (viewModel != null) {
                        // read viewModel.isLoading
                        viewModelIsLoading = viewModel.isLoading();
                    }
                    updateLiveDataRegistration(2, viewModelIsLoading);


                    if (viewModelIsLoading != null) {
                        // read viewModel.isLoading.getValue()
                        viewModelIsLoadingGetValue = viewModelIsLoading.getValue();
                    }


                    // read androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isLoading.getValue())
                    androidxDatabindingViewDataBindingSafeUnboxViewModelIsLoadingGetValue = androidx.databinding.ViewDataBinding.safeUnbox(viewModelIsLoadingGetValue);
                if((dirtyFlags & 0x1cL) != 0) {
                    if(androidxDatabindingViewDataBindingSafeUnboxViewModelIsLoadingGetValue) {
                            dirtyFlags |= 0x100L;
                    }
                    else {
                            dirtyFlags |= 0x80L;
                    }
                }


                    // read androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isLoading.getValue()) ? View.VISIBLE : View.GONE
                    viewModelIsLoadingViewVISIBLEViewGONE = ((androidxDatabindingViewDataBindingSafeUnboxViewModelIsLoadingGetValue) ? (android.view.View.VISIBLE) : (android.view.View.GONE));
            }
        }
        // batch finished
        if ((dirtyFlags & 0x19L) != 0) {
            // api target 1

            this.llEmptyState.setVisibility(viewModelIsHistoryEmptyViewVISIBLEViewGONE);
        }
        if ((dirtyFlags & 0x1cL) != 0) {
            // api target 1

            this.progressBar.setVisibility(viewModelIsLoadingViewVISIBLEViewGONE);
        }
        if ((dirtyFlags & 0x1aL) != 0) {
            // api target 1

            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.tvTotalJapas, tvTotalJapasAndroidStringLabelTotalCountFormatViewModelTotalJapas);
        }
    }
    // Listener Stub Implementations
    // callback impls
    // dirty flag
    private  long mDirtyFlags = 0xffffffffffffffffL;
    /* flag mapping
        flag 0 (0x1L): viewModel.isHistoryEmpty
        flag 1 (0x2L): viewModel.totalJapas
        flag 2 (0x3L): viewModel.isLoading
        flag 3 (0x4L): viewModel
        flag 4 (0x5L): null
        flag 5 (0x6L): androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isHistoryEmpty.getValue()) ? View.VISIBLE : View.GONE
        flag 6 (0x7L): androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isHistoryEmpty.getValue()) ? View.VISIBLE : View.GONE
        flag 7 (0x8L): androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isLoading.getValue()) ? View.VISIBLE : View.GONE
        flag 8 (0x9L): androidx.databinding.ViewDataBinding.safeUnbox(viewModel.isLoading.getValue()) ? View.VISIBLE : View.GONE
    flag mapping end*/
    //end
}